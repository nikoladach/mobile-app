package com.foodis.recipies.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Centralised date math + formatting for the meal planner.
 *
 * The planner stores each meal as a {@code long dateMillis} — epoch
 * millis at midnight UTC of the planned calendar date. This sidesteps
 * timezone headaches: two devices in different timezones picking
 * "March 9, 2026" get the exact same {@code long}, and we can format
 * it back with a UTC formatter to display the same calendar date the
 * user originally picked.
 *
 * It also matches what {@link com.google.android.material.datepicker.MaterialDatePicker}
 * uses internally — its {@code getSelection()} already returns
 * midnight-UTC millis — so picker round-trips are exact.
 *
 * All public methods are static; the class is never instantiated.
 */
public final class DateUtil {

    /** Singleton UTC timezone — avoids re-creating it on every call. */
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    private DateUtil() {
    }

    // ------------------------------------------------------------------ //
    // Construction                                                        //
    // ------------------------------------------------------------------ //

    /**
     * Today's date, expressed as midnight-UTC millis of the calendar
     * date the user is in RIGHT NOW (according to their device's local
     * timezone). This is the natural default for "open the planner to
     * today".
     */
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

    /**
     * Normalises any {@code long} timestamp to midnight UTC of the
     * date it falls on (interpreted in UTC).
     *
     * Use this on every value coming back from MaterialDatePicker
     * (already-midnight, but a defensive normalisation costs nothing)
     * and on anything else we suspect might be off-by-a-few-hours.
     */
    public static long atMidnightUtc(long millis) {
        Calendar utc = Calendar.getInstance(UTC);
        utc.setTimeInMillis(millis);
        utc.set(Calendar.HOUR_OF_DAY, 0);
        utc.set(Calendar.MINUTE, 0);
        utc.set(Calendar.SECOND, 0);
        utc.set(Calendar.MILLISECOND, 0);
        return utc.getTimeInMillis();
    }

    /**
     * Adds (or subtracts, if negative) a whole number of days. Used by
     * the planner's prev / next day arrows.
     */
    public static long plusDays(long millis, int days) {
        Calendar utc = Calendar.getInstance(UTC);
        utc.setTimeInMillis(millis);
        utc.add(Calendar.DAY_OF_MONTH, days);
        return utc.getTimeInMillis();
    }

    // ------------------------------------------------------------------ //
    // Formatting                                                          //
    // ------------------------------------------------------------------ //

    /**
     * "Monday" — just the day of the week. Used as the prominent line
     * in the planner header. Locale-aware so French users see "lundi",
     * etc.
     */
    public static String formatDayName(long millis) {
        return formatWithUtc(millis, "EEEE");
    }

    /**
     * "March 9, 2026" — the supporting line under the day name in the
     * planner header, and the toolbar subtitle in the add-meal flow.
     */
    public static String formatLongDate(long millis) {
        return formatWithUtc(millis, "MMMM d, yyyy");
    }

    /**
     * "Mon, Mar 9" — compact form used in the planner's empty-day
     * message and as the add-meal toolbar title. Short enough to fit
     * on narrow screens.
     */
    public static String formatShortDate(long millis) {
        return formatWithUtc(millis, "EEE, MMM d");
    }

    /**
     * Internal helper: format the given millis with the given pattern,
     * always interpreting the value as UTC so the displayed date
     * matches what was originally picked.
     */
    private static String formatWithUtc(long millis, String pattern) {
        SimpleDateFormat fmt = new SimpleDateFormat(pattern, Locale.getDefault());
        fmt.setTimeZone(UTC);
        return fmt.format(new Date(millis));
    }
}
