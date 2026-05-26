package com.foodis.recipies.data.api;

import com.foodis.recipies.utils.Constants;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Dns;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Builds and holds the single {@link MealApiService} the whole app uses.
 *
 * Retrofit + OkHttp aren't free to set up — Retrofit parses the interface
 * via reflection, OkHttp creates connection pools, Gson reflects over the
 * DTO classes. Doing all of that once and reusing the result is much
 * cheaper than rebuilding it per request.
 *
 * The class is {@code final} with a private constructor — it's pure
 * statics, never instantiated.
 *
 * Three things are notable about the build:
 *
 *   1. {@link HttpLoggingInterceptor} — prints each request's method/URL
 *      and the response code to logcat. Invaluable for debugging in
 *      Android Studio; we use {@code BASIC} level so we don't dump full
 *      response bodies into the log.
 *
 *   2. {@code IPV4_FIRST_DNS} — see the comment on that field. Without
 *      it, requests can hang for ~20 seconds when running on the Android
 *      emulator.
 *
 *   3. {@code GsonConverterFactory} — wires Gson up to Retrofit, so any
 *      method returning {@code Call<Foo>} gets the response body parsed
 *      into a Foo automatically.
 */
public final class RetrofitClient {

    private static volatile MealApiService apiService;

    private RetrofitClient() {
    }

    /**
     * Custom DNS resolver: always try IPv4 addresses before IPv6.
     *
     * The Android emulator's user-mode network can't route IPv6, so if
     * {@code themealdb.com} resolves to both an IPv4 and an IPv6 address
     * and OkHttp tries the IPv6 one first, the connection hangs until it
     * times out (~20 seconds). Sorting IPv4 to the front of the list
     * sidesteps the issue entirely.
     *
     * On a physical device with real IPv6 connectivity, this still works
     * — IPv4 just gets preferred.
     */
    private static final Dns IPV4_FIRST_DNS = new Dns() {
        @Override
        public List<InetAddress> lookup(String hostname) throws UnknownHostException {
            List<InetAddress> all = Dns.SYSTEM.lookup(hostname);
            List<InetAddress> ipv4 = new ArrayList<>();
            List<InetAddress> ipv6 = new ArrayList<>();
            for (InetAddress address : all) {
                if (address instanceof Inet4Address) {
                    ipv4.add(address);
                } else {
                    ipv6.add(address);
                }
            }
            // IPv4 first, then everything else as a fallback.
            ipv4.addAll(ipv6);
            return ipv4.isEmpty() ? all : ipv4;
        }
    };

    /**
     * Returns the shared {@link MealApiService}. Lazy + double-checked so
     * the heavy build only happens on first use.
     */
    public static MealApiService getApiService() {
        if (apiService == null) {
            synchronized (RetrofitClient.class) {
                if (apiService == null) {
                    apiService = build();
                }
            }
        }
        return apiService;
    }

    /** Wire up OkHttp + Retrofit and return the API interface. */
    private static MealApiService build() {
        // BASIC logs just the request line + response line — enough to debug,
        // not so much that the response bodies fill up logcat.
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BASIC);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .dns(IPV4_FIRST_DNS)
                // 20s is generous — most TheMealDB calls finish in <1s.
                // Picking a bounded timeout means a stuck network shows
                // as ERROR within a reasonable time rather than hanging
                // the spinner indefinitely.
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Constants.BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        // Retrofit builds the actual implementation of MealApiService at runtime.
        return retrofit.create(MealApiService.class);
    }
}
