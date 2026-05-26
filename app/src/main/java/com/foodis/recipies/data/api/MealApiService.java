package com.foodis.recipies.data.api;

import com.foodis.recipies.data.model.CategoriesResponse;
import com.foodis.recipies.data.model.MealDetailsResponse;
import com.foodis.recipies.data.model.MealsResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Retrofit interface describing every TheMealDB endpoint we use.
 *
 * The brilliance of Retrofit is that this file looks like a list of
 * function signatures — but at runtime, Retrofit builds an actual
 * implementation behind it. Each annotation tells Retrofit what HTTP
 * request to send:
 *
 *   - {@code @GET("...")} — the HTTP verb and the relative path
 *     (joined to the {@code BASE_URL} we configured in RetrofitClient).
 *   - {@code @Query("c")} — appended to the URL as {@code ?c=...}.
 *
 * The return type {@code Call<T>} is Retrofit's lazy wrapper: nothing
 * happens until you call {@code .enqueue(callback)} (async) or
 * {@code .execute()} (synchronous — which we never do, because it would
 * block the main thread).
 *
 * The "v1 test key" used in {@code BASE_URL} is {@code "1"}, which
 * TheMealDB publishes for educational use.
 */
public interface MealApiService {

    /** GET /categories.php — full list of meal categories. */
    @GET("categories.php")
    Call<CategoriesResponse> getCategories();

    /** GET /filter.php?c={category} — meals belonging to a category. */
    @GET("filter.php")
    Call<MealsResponse> getMealsByCategory(@Query("c") String category);

    /** GET /search.php?s={query} — meals whose name matches the query. */
    @GET("search.php")
    Call<MealsResponse> searchMeals(@Query("s") String query);

    /** GET /lookup.php?i={mealId} — full details for one meal. */
    @GET("lookup.php")
    Call<MealDetailsResponse> getMealDetails(@Query("i") String mealId);
}
