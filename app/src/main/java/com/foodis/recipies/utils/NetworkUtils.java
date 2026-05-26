package com.foodis.recipies.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

// one question: does this device have internet right now?
// every viewmodel calls this before firing a request to avoid wasting battery
// on a call we already know will fail.
// NET_CAPABILITY_INTERNET means actually connected to the internet, not just
// connected to a wi-fi access point with no internet behind it.
public final class NetworkUtils {

    // static only utility — never instantiated
    private NetworkUtils() {
    }

    // true if device has a validated internet connection
    public static boolean isOnline(Context context) {
        // use application context so we don't accidentally leak an activity
        ConnectivityManager cm =
                (ConnectivityManager) context.getApplicationContext()
                        .getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            // extremely unlikely but safer to treat as offline than crash
            return false;
        }
        Network network = cm.getActiveNetwork();
        if (network == null) {
            // no network at all — airplane mode, no sim and no wifi, etc.
            return false;
        }
        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
        // capabilities can be null briefly during a network switch
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
