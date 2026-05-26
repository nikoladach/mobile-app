package com.foodis.recipies.utils;

import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

// one job: open settings so the user can fix their connection.
// tries the dedicated wi-fi settings screen first, falls back to the main settings
// app on devices that don't expose ACTION_WIFI_SETTINGS (some custom oems, tablets).
// FLAG_ACTIVITY_NEW_TASK is required because we're launching from a non-activity context.
public final class SettingsUtils {

    // static only utility — never instantiated
    private SettingsUtils() {
    }

    // open wifi settings, or fall back to top-level settings if wifi screen isn't available
    public static void openWifiSettings(Context context) {
        Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (android.content.ActivityNotFoundException e) {
            // ACTION_WIFI_SETTINGS missing on this device — open main settings instead
            context.startActivity(new Intent(Settings.ACTION_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
    }
}
