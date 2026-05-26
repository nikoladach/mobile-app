package com.foodis.recipies.utils;

// central place for magic strings that would otherwise be scattered across the codebase.
// two types: network urls and fragment argument bundle keys.
// using constants for bundle keys means a typo causes a compile error instead of
// silently breaking screen navigation at runtime.
public final class Constants {

    // no instances — just a namespace for static fields
    private Constants() {
    }

    // trailing slash is required by retrofit — without it url joining breaks
    public static final String BASE_URL = "https://www.themealdb.com/api/json/v1/1/";

    // fallback url for share when recipe has no strSource. append the meal id to get the page.
    public static final String MEAL_PAGE_URL = "https://www.themealdb.com/meal/";

    // ----- bundle keys for fragment.setArguments() / requireArguments() -----

    // meal id passed from list screens into DetailFragment
    public static final String ARG_MEAL_ID = "arg_meal_id";

    // category name or search query passed into MealsFragment
    public static final String ARG_CATEGORY = "arg_category";

    // which mode MealsFragment should run in — CATEGORY or SEARCH
    public static final String ARG_MODE = "arg_mode";

    // toolbar title for the meals screen
    public static final String ARG_TITLE = "arg_title";

    // midnight-utc millis of the planned date, carried through the add-meal flow
    // so the eventual save knows which date the meal belongs to
    public static final String ARG_DATE_MILLIS = "arg_date_millis";
}
