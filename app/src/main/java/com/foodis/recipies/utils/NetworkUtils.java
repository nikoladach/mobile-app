package com.foodis.recipies.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

/**
 * Single-purpose helper for one question: "does this device have internet
 * right now?". Every ViewModel calls this BEFORE firing an API request, so
 * we can short-circuit to the OFFLINE UiState and avoid wasting battery
 * (and time) on a request we know will fail.
 *
 * Using the modern ConnectivityManager API:
 *   - getActiveNetwork() returns the network the system would route
 *     traffic over right now (or null if there's nothing usable).
 *   - getNetworkCapabilities() asks what that network can do.
 *   - NET_CAPABILITY_INTERNET means "this network is connected to the
 *     wider internet", which is what we actually care about — not just
 *     "we're connected to a Wi-Fi access point with no real internet
 *     behind it".
 */
public final class NetworkUtils {

    private NetworkUtils() {
        // Static-only utility — never instantiated.
    }

    /** True iff the device currently has a validated internet connection. */
    public static boolean isOnline(Context context) {
        // Use getApplicationContext() so we don't accidentally leak an Activity.
        ConnectivityManager cm =
                (ConnectivityManager) context.getApplicationContext()
                        .getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            // Extremely unlikely (some bare-bones test environments), but
            // safer to treat as "offline" than to crash.
            return false;
        }
        Network network = cm.getActiveNetwork();
        if (network == null) {
            // No network at all (airplane mode, no SIM + no Wi-Fi, etc.).
            return false;
        }
        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
        // capabilities == null can happen briefly during a network switch.
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
