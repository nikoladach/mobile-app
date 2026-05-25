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

/** Singleton holder for the Retrofit-backed {@link MealApiService}. */
public final class RetrofitClient {

    private static volatile MealApiService apiService;

    private RetrofitClient() {
    }

    /**
     * Resolves host names but returns IPv4 addresses first. The Android emulator's
     * user-mode network does not route IPv6, so without this an IPv6-only attempt
     * hangs until it times out. Falls back to whatever the system returns if no
     * IPv4 address is available.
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
            ipv4.addAll(ipv6);
            return ipv4.isEmpty() ? all : ipv4;
        }
    };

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

    private static MealApiService build() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BASIC);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .dns(IPV4_FIRST_DNS)
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Constants.BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return retrofit.create(MealApiService.class);
    }
}
