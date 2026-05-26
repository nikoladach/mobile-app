package com.foodis.recipies.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

// date math and formatting for the meal planner.
// dates are stored as midnight-utc epoch millis. this sidesteps timezone issues:
// two devices in different timezones picking "march 9" both get the same long value.
// also matches what MaterialDatePicker returns internally so roundtrips are exact.
// all methods are static — this class is never instantiated.
public final class DateUtil {

    // reuse the same utc timezone instead of recreating it on every call
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    private DateUtil() {
    }

    // ----- construction -----

    // midnight-utc millis for whatever calendar day the user is in right now (their local timezone).
    // default when opening the planner — shows "today" not some arbitrary date.
    public static long todayUtcMillis() {
        Calendar local = Calendar.getInstance();
        int year = local.get(Calendar.YEAR);
        int month = local.get(Calendar.MONTH);
        int day = local.get(Calendar.DAY_OF_MONTH);
        Calendar utc = Calendar.getInstance(UTC);
        utc.clear();
        utc.set(year, month, day, 0, 0, 0);
        return utc.getTimeInMillis();
    }

    // normalise any timestamp to midnight utc of the date it falls on.
    // run every picker result through this to guarentee all stored values are aligned to midnight.
    public static long atMidnightUtc(long millis) {
        Calendar utc = Calendar.getInstance(UTC);
        utc.setTimeInMillis(millis);
        utc.set(Calendar.HOUR_OF_DAY, 0);
        utc.set(Calendar.MINUTE, 0);
        utc.set(Calendar.SECOND, 0);
        utc.set(Calendar.MILLISECOND, 0);
        return utc.getTimeInMillis();
    }

    // add or subtract a number of days — used by the prev/next day arrows in the planner
    public static long plusDays(long millis, int days) {
        Calendar utc = Calendar.getInstance(UTC);
        utc.setTimeInMillis(millis);
        utc.add(Calendar.DAY_OF_MONTH, days);
        return utc.getTimeInMillis();
    }

    // ----- formatting -----

    // "monday" — just the day name. locale-aware so it shows in the user's language.
    public static String formatDayName(long millis) {
        return formatWithUtc(millis, "EEEE");
    }

    // "march 9, 2026" — supporting line under the day name in the planner header
    public static String formatLongDate(long millis) {
        return formatWithUtc(millis, "MMMM d, yyyy");
    }

    // "mon, mar 9" — compact form for toolbar titles and empty state messages
    public static String formatShortDate(long millis) {
        return formatWithUtc(millis, "EEE, MMM d");
    }

    // format with the given pattern always interpreting value as utc so the displayed
    // date matches what was originally picked regardless of device timezone
    private static String formatWithUtc(long millis, String pattern) {
        SimpleDateFormat fmt = new SimpleDateFormat(pattern, Locale.getDefault());
        fmt.setTimeZone(UTC);
        return fmt.format(new Date(millis));
    }
}
