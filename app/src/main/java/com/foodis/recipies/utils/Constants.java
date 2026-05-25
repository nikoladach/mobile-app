package com.foodis.recipies.utils;

public final class Constants {

    private Constants() {
    }

    /** TheMealDB v1 base URL. Trailing slash required by Retrofit. */
    public static final String BASE_URL = "https://www.themealdb.com/api/json/v1/1/";

    /** Public recipe page fallback used when a meal has no strSource. */
    public static final String MEAL_PAGE_URL = "https://www.themealdb.com/meal/";

    public static final String ARG_MEAL_ID = "arg_meal_id";
    public static final String ARG_CATEGORY = "arg_category";
    public static final String ARG_QUERY = "arg_query";
    public static final String ARG_TITLE = "arg_title";
}
