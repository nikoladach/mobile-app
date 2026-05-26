package com.foodis.recipies.utils;

import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

/**
 * SettingsUtils owns one job: when the user taps "Open Settings" on the
 * OFFLINE state, send them somewhere they can fix the problem.
 *
 * We first try the dedicated Wi-Fi settings screen
 * ({@code Settings.ACTION_WIFI_SETTINGS}) because that's where users go
 * the vast majority of the time to fix "no internet". On the rare device
 * that doesn't expose that exact action (custom OEMs, some tablets), we
 * fall back to the top-level Settings app.
 *
 * FLAG_ACTIVITY_NEW_TASK is needed because we're launching an external
 * Activity from a Context that isn't an Activity — the system would
 * otherwise refuse and throw an exception.
 */
public final class SettingsUtils {

    private SettingsUtils() {
        // Static-only utility — never instantiated.
    }

    /** Opens Wi-Fi settings, or the main Settings screen if Wi-Fi isn't reachable. */
    public static void openWifiSettings(Context context) {
        Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (android.content.ActivityNotFoundException e) {
            // ACTION_WIFI_SETTINGS missing on this device — open the top-level
            // Settings screen instead so the user can navigate from there.
            context.startActivity(new Intent(Settings.ACTION_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
    }
}
