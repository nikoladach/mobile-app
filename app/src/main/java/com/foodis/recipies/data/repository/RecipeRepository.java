package com.foodis.recipies.data.repository;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.foodis.recipies.data.api.MealApiService;
import com.foodis.recipies.data.api.RetrofitClient;
import com.foodis.recipies.data.db.AppDatabase;
import com.foodis.recipies.data.db.FavoriteRecipeDao;
import com.foodis.recipies.data.db.FavoriteRecipeEntity;
import com.foodis.recipies.data.db.PlannedMealDao;
import com.foodis.recipies.data.db.PlannedMealEntity;
import com.foodis.recipies.data.model.CategoriesResponse;
import com.foodis.recipies.data.model.CategoryDto;
import com.foodis.recipies.data.model.MealDetailsDto;
import com.foodis.recipies.data.model.MealDetailsResponse;
import com.foodis.recipies.data.model.MealDto;
import com.foodis.recipies.data.model.MealsResponse;
import com.foodis.recipies.utils.AppExecutors;

import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * The "single source of truth" for everything data-related. Every
 * ViewModel asks the Repository for data and never talks to Retrofit or
 * Room directly.
 *
 * Why have this layer at all when the methods mostly just forward?
 *   - Future-proofing: if we ever cache API results in Room, the change
 *     happens here — the ViewModels don't notice.
 *   - Isolation: this is the ONLY class that imports both Retrofit and
 *     Room. The rest of the codebase stays library-agnostic.
 *   - Consistency: Retrofit callbacks happen on the main thread; Room
 *     writes need a background thread. The Repository owns the
 *     decision about which to use, so the ViewModels can't get it wrong.
 *
 * Threading recap (see EXPLANATION.md §6 for the full version):
 *   - API calls use Retrofit's async {@code .enqueue(...)}. OkHttp runs
 *     the request on a worker thread; Retrofit hops back to the main
 *     thread before firing our callback.
 *   - Room writes (insert / delete) are submitted to the
 *     {@link AppExecutors#diskIO()} ExecutorService.
 *   - Room reads return either a {@link LiveData} (Room handles
 *     threading) or a synchronous int that we manually wrap in
 *     {@code diskIO().execute(...)}.
 */
public class RecipeRepository {

    private final MealApiService api;
    private final FavoriteRecipeDao favoriteDao;
    private final PlannedMealDao plannedMealDao;
    private final AppExecutors executors;

    public RecipeRepository(Context context) {
        // All four are singletons under the hood — cheap to grab.
        this.api = RetrofitClient.getApiService();
        AppDatabase db = AppDatabase.getInstance(context);
        this.favoriteDao = db.favoriteRecipeDao();
        this.plannedMealDao = db.plannedMealDao();
        this.executors = AppExecutors.getInstance();
    }

    // ------------------------------------------------------------------ //
    // API calls — Retrofit. Every method returns immediately and          //
    // delivers its result to the callback later on the main thread.      //
    // ------------------------------------------------------------------ //

    /** Fetches the list of meal categories from {@code categories.php}. */
    public void getCategories(final RepositoryCallback<List<CategoryDto>> callback) {
        api.getCategories().enqueue(new Callback<CategoriesResponse>() {
            @Override
            public void onResponse(@NonNull Call<CategoriesResponse> call,
                                   @NonNull Response<CategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().getCategories() != null) {
                    callback.onSuccess(response.body().getCategories());
                } else {
                    // 4xx / 5xx, or unexpectedly-shaped body. We don't
                    // distinguish — the user just gets a generic error.
                    callback.onError("server");
                }
            }

            @Override
            public void onFailure(@NonNull Call<CategoriesResponse> call, @NonNull Throwable t) {
                // onFailure fires on transport errors: DNS failure, no
                // route to host, timed-out connection, etc.
                callback.onError("network");
            }
        });
    }

    /** Fetches meals for a category from {@code filter.php?c=...}. */
    public void getMealsByCategory(String category, final RepositoryCallback<List<MealDto>> callback) {
        api.getMealsByCategory(category).enqueue(mealsCallback(callback));
    }

    /** Fetches meals matching a name from {@code search.php?s=...}. */
    public void searchMeals(String query, final RepositoryCallback<List<MealDto>> callback) {
        api.searchMeals(query).enqueue(mealsCallback(callback));
    }

    /**
     * Shared Retrofit callback for the two meal-list endpoints — they
     * have the same response shape, so we don't repeat ourselves.
     *
     * The interesting detail: TheMealDB returns
     * {@code { "meals": null }} when there's nothing to return. We
     * translate that into an empty list here, so callers can treat
     * "no results" and "request failed" as cleanly different things.
     */
    private Callback<MealsResponse> mealsCallback(final RepositoryCallback<List<MealDto>> callback) {
        return new Callback<MealsResponse>() {
            @Override
            public void onResponse(@NonNull Call<MealsResponse> call,
                                   @NonNull Response<MealsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<MealDto> meals = response.body().getMeals();
                    callback.onSuccess(meals != null ? meals : Collections.<MealDto>emptyList());
                } else {
                    callback.onError("server");
                }
            }

            @Override
            public void onFailure(@NonNull Call<MealsResponse> call, @NonNull Throwable t) {
                callback.onError("network");
            }
        };
    }

    /** Fetches full recipe details from {@code lookup.php?i=...}. */
    public void getMealDetails(String mealId, final RepositoryCallback<MealDetailsDto> callback) {
        api.getMealDetails(mealId).enqueue(new Callback<MealDetailsResponse>() {
            @Override
            public void onResponse(@NonNull Call<MealDetailsResponse> call,
                                   @NonNull Response<MealDetailsResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().getMeals() != null
                        && !response.body().getMeals().isEmpty()) {
                    // lookup.php always returns a single-element list when
                    // the id is valid — index 0 is the meal we asked for.
                    callback.onSuccess(response.body().getMeals().get(0));
                } else {
                    // Either the meal id doesn't exist, or the body was
                    // unexpectedly empty/null. Same outcome either way.
                    callback.onError("notfound");
                }
            }

            @Override
            public void onFailure(@NonNull Call<MealDetailsResponse> call, @NonNull Throwable t) {
                callback.onError("network");
            }
        });
    }

    // ------------------------------------------------------------------ //
    // Room — all writes go through the ExecutorService. Reads either     //
    // return LiveData (Room handles threading) or are wrapped manually.  //
    // ------------------------------------------------------------------ //

    /**
     * Reactive favourites list for the Favourites screen. Room runs the
     * query off the main thread and pushes updates whenever any insert
     * or delete touches the {@code favorite_recipes} table.
     */
    public LiveData<List<FavoriteRecipeEntity>> getFavorites() {
        return favoriteDao.getAllFavorites();
    }

    /** Submits an INSERT to the background ExecutorService. */
    public void insertFavorite(final FavoriteRecipeEntity recipe) {
        executors.diskIO().execute(() -> favoriteDao.insert(recipe));
    }

    /** Submits a DELETE BY ID to the background ExecutorService. */
    public void deleteFavoriteById(final String mealId) {
        executors.diskIO().execute(() -> favoriteDao.deleteById(mealId));
    }

    /**
     * Synchronous Room read wrapped to be async-from-the-outside.
     *
     * Flow:
     *   1. Submit the {@code countById} query to {@code diskIO()}.
     *   2. On the disk thread, run the COUNT and decide true/false.
     *   3. Hop back to the main thread via {@code executors.mainThread(...)}
     *      and deliver the result through the callback.
     *
     * This pattern is the textbook "callback-from-IO" idiom and matches
     * what the Room lesson in {@code all_markdown_exports/} teaches.
     */
    public void isFavorite(final String mealId, final RepositoryCallback<Boolean> callback) {
        executors.diskIO().execute(() -> {
            final boolean exists = favoriteDao.countById(mealId) > 0;
            executors.mainThread(() -> callback.onSuccess(exists));
        });
    }

    /**
     * Helper that builds a lightweight {@link FavoriteRecipeEntity} from
     * the full meal details. Lives here (rather than on the entity)
     * because the Repository is the only class that touches both sides
     * of this conversion.
     */
    public static FavoriteRecipeEntity toFavorite(MealDetailsDto meal) {
        return new FavoriteRecipeEntity(meal.getIdMeal(), meal.getStrMeal(), meal.getStrMealThumb());
    }

    // ------------------------------------------------------------------ //
    // Planned meals — same threading rules as favourites.                 //
    // ------------------------------------------------------------------ //

    /**
     * Reactive list of every planned meal across the whole week, already
     * sorted by day-of-week then by insertion order within a day. The
     * Planner screen observes this directly and groups it into day
     * sections in the adapter.
     */
    public LiveData<List<PlannedMealEntity>> getPlannedMeals() {
        return plannedMealDao.getAllPlannedMeals();
    }

    /**
     * Adds a new planned meal occurrence.
     *
     * @param dateMillis midnight-UTC millis of the planned calendar
     *                   date — produced by {@code DateUtil} or returned
     *                   from {@code MaterialDatePicker.getSelection()}.
     *
     * Note we pass {@code id = 0} — Room replaces it with an
     * auto-generated value because the entity is declared with
     * {@code @PrimaryKey(autoGenerate = true)}. Passing 0 is the
     * idiomatic "I don't know the id yet, you assign it" signal.
     */
    public void insertPlannedMeal(String mealId, String mealName, String mealImageUrl,
                                  long dateMillis, int servings) {
        final PlannedMealEntity entity =
                new PlannedMealEntity(0L, mealId, mealName, mealImageUrl, dateMillis, servings);
        executors.diskIO().execute(() -> plannedMealDao.insert(entity));
    }

    /** Deletes a planned meal by its auto-generated row id. */
    public void deletePlannedMealById(final long id) {
        executors.diskIO().execute(() -> plannedMealDao.deleteById(id));
    }
}
