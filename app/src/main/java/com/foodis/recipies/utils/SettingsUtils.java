package com.foodis.recipies.utils;

import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

public final class SettingsUtils {

    private SettingsUtils() {
    }

    /** Opens the system Wi-Fi settings so the user can reconnect. */
    public static void openWifiSettings(Context context) {
        Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (android.content.ActivityNotFoundException e) {
            context.startActivity(new Intent(Settings.ACTION_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
    }
}
