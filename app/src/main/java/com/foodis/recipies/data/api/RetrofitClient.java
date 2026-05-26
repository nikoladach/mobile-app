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

// builds and caches the single MealApiService the whole app uses.
// retrofit + okhttp are expensive to set up so we do it once on first use.
// three things worth knowing: logging interceptor for debugging, ipv4-first dns
// workaround for the emulator, and gson wired up to parse json automatically.
public final class RetrofitClient {

    private static volatile MealApiService apiService;

    private RetrofitClient() {
    }

    // android emulator can't route ipv6 traffic so if okhttp tries the ipv6 address
    // first the request hangs for ~20 seconds before timing out.
    // this puts ipv4 addresses at the front of the list so they get tried first.
    // still works fine on real devices — ipv4 just preferred.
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
            // ipv4 first, then fall back to ipv6 if nothing else works
            ipv4.addAll(ipv6);
            return ipv4.isEmpty() ? all : ipv4;
        }
    };

    // lazy init with double-checked locking — builds only on first call,
    // safe if two threads hit this at the exact same time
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

    // wire up okhttp with logging + our dns fix, then wrap it in retrofit
    private static MealApiService build() {
        // basic level logs just the url and status code, not the full response body
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BASIC);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .dns(IPV4_FIRST_DNS)
                // 20s is more than enough for themealdb — a stuck request shows as
                // an error within a reasonable time instead of spinning forever
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Constants.BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        // retrofit generates the actual MealApiService implementation at runtime
        return retrofit.create(MealApiService.class);
    }
}
