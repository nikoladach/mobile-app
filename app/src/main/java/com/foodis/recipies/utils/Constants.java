package com.foodis.recipies.utils;

/**
 * One central place for the "magic strings" that would otherwise be
 * sprinkled across the codebase. Two kinds of constants live here:
 *
 *   - Network constants (the TheMealDB base URL and recipe-page URL).
 *   - Fragment argument keys (the strings used as Bundle keys when one
 *     screen passes data to the next).
 *
 * Why pull them out at all? If we typed {@code "arg_meal_id"} directly
 * into both the sender and the receiver, a typo on either side would
 * silently break the screen. Referencing a constant means the compiler
 * catches typos for us.
 */
public final class Constants {

    private Constants() {
        // No instances — this class is just a namespace for static fields.
    }

    /**
     * The TheMealDB v1 API base URL. The trailing slash is REQUIRED by
     * Retrofit — without it, Retrofit would join the base URL and the
     * relative endpoint incorrectly.
     */
    public static final String BASE_URL = "https://www.themealdb.com/api/json/v1/1/";

    /**
     * Fallback URL pattern used by the Share feature when a recipe has no
     * {@code strSource} from the API. Append the meal id to point at
     * something that at least looks like a recipe page.
     */
    public static final String MEAL_PAGE_URL = "https://www.themealdb.com/meal/";

    // ----- Bundle keys for Fragment.setArguments() / requireArguments() ----- //

    /** Meal id passed from a list screen into DetailFragment. */
    public static final String ARG_MEAL_ID = "arg_meal_id";

    /** Category name OR search query passed into MealsFragment. */
    public static final String ARG_CATEGORY = "arg_category";

    /** Which mode MealsFragment should run in (CATEGORY vs SEARCH). */
    public static final String ARG_MODE = "arg_mode";

    /** Title shown in the MealsFragment toolbar. */
    public static final String ARG_TITLE = "arg_title";

    /**
     * Midnight-UTC millis of a planned calendar date. Passed from the
     * Planner through the add-meal flow so the eventual save knows
     * which date the meal belongs to.
     */
    public static final String ARG_DATE_MILLIS = "arg_date_millis";
}
