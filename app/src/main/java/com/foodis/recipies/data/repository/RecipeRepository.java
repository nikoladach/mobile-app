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

// single source of truth for all data in the app. viewmodels talk only to this class,
// never directly to retrofit or room. that keeps both libraries isolated in one place.
// threading: retrofit callbacks already arrive on main thread, room writes go to diskIO
// executor, room reactive reads return livedata and room handles threading for those.
public class RecipeRepository {

    private final MealApiService api;
    private final FavoriteRecipeDao favoriteDao;
    private final PlannedMealDao plannedMealDao;
    private final AppExecutors executors;

    public RecipeRepository(Context context) {
        // all four are singletons under the hood — cheap to grab
        this.api = RetrofitClient.getApiService();
        AppDatabase db = AppDatabase.getInstance(context);
        this.favoriteDao = db.favoriteRecipeDao();
        this.plannedMealDao = db.plannedMealDao();
        this.executors = AppExecutors.getInstance();
    }

    // ----- api calls via retrofit. returns immediately, delivers result later on main thread -----

    // fetch the category list from categories.php
    public void getCategories(final RepositoryCallback<List<CategoryDto>> callback) {
        api.getCategories().enqueue(new Callback<CategoriesResponse>() {
            @Override
            public void onResponse(@NonNull Call<CategoriesResponse> call,
                                   @NonNull Response<CategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().getCategories() != null) {
                    callback.onSuccess(response.body().getCategories());
                } else {
                    // 4xx / 5xx or bad body shape — user gets a generic error either way
                    callback.onError("server");
                }
            }

            @Override
            public void onFailure(@NonNull Call<CategoriesResponse> call, @NonNull Throwable t) {
                // network error — dns failure, no route, timeout, etc.
                callback.onError("network");
            }
        });
    }

    // fetch meals for a category from filter.php
    public void getMealsByCategory(String category, final RepositoryCallback<List<MealDto>> callback) {
        api.getMealsByCategory(category).enqueue(mealsCallback(callback));
    }

    // search meals by name from search.php
    public void searchMeals(String query, final RepositoryCallback<List<MealDto>> callback) {
        api.searchMeals(query).enqueue(mealsCallback(callback));
    }

    // shared callback for the two meal-list endpoints since they have the same response shape.
    // important: themealdb returns { "meals": null } for empty results, not an empty list.
    // we swap null for an empty list here so callers can distinguish "no results" from "request failed".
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

    // fetch full recipe details from lookup.php
    public void getMealDetails(String mealId, final RepositoryCallback<MealDetailsDto> callback) {
        api.getMealDetails(mealId).enqueue(new Callback<MealDetailsResponse>() {
            @Override
            public void onResponse(@NonNull Call<MealDetailsResponse> call,
                                   @NonNull Response<MealDetailsResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().getMeals() != null
                        && !response.body().getMeals().isEmpty()) {
                    // lookup.php always returns single-item list for a valid id — index 0 is our meal
                    callback.onSuccess(response.body().getMeals().get(0));
                } else {
                    // either bad id or empty body — same outcome either way
                    callback.onError("notfound");
                }
            }

            @Override
            public void onFailure(@NonNull Call<MealDetailsResponse> call, @NonNull Throwable t) {
                callback.onError("network");
            }
        });
    }

    //  room — writes go through executor, reads return livedata or are wrapped manually

    // reactive favourite list — room updates this whenever anything changes in the table
    public LiveData<List<FavoriteRecipeEntity>> getFavorites() {
        return favoriteDao.getAllFavorites();
    }

    // submit insert to background thread
    public void insertFavorite(final FavoriteRecipeEntity recipe) {
        executors.diskIO().execute(() -> favoriteDao.insert(recipe));
    }

    // submit delete to background thread
    public void deleteFavoriteById(final String mealId) {
        executors.diskIO().execute(() -> favoriteDao.deleteById(mealId));
    }

    // run the count query on disk thread, then hop back to main thread with the result.
    // this is the callback-from-io pattern: disk query → result deliverd on main thread.
    public void isFavorite(final String mealId, final RepositoryCallback<Boolean> callback) {
        executors.diskIO().execute(() -> {
            final boolean exists = favoriteDao.countById(mealId) > 0;
            executors.mainThread(() -> callback.onSuccess(exists));
        });
    }

    // build a db entity from the full api object. lives here because the repository
    // is the only class that touches both sides of this conversion.
    public static FavoriteRecipeEntity toFavorite(MealDetailsDto meal) {
        return new FavoriteRecipeEntity(meal.getIdMeal(), meal.getStrMeal(), meal.getStrMealThumb());
    }

    // ----- planned meals — same threading rules as favorites -----

    // reactive list of all planned meals, sorted by date then insertion order.
    // planner screen observes this and filters it down to the selected day.
    public LiveData<List<PlannedMealEntity>> getPlannedMeals() {
        return plannedMealDao.getAllPlannedMeals();
    }

    // adds one planned meal occurrence. pass 0 for id — room assigns it automatically
    // because the entity uses autoGenerate = true.
    public void insertPlannedMeal(String mealId, String mealName, String mealImageUrl,
                                  long dateMillis, int servings) {
        final PlannedMealEntity entity =
                new PlannedMealEntity(0L, mealId, mealName, mealImageUrl, dateMillis, servings);
        executors.diskIO().execute(() -> plannedMealDao.insert(entity));
    }

    // delete a single planned meal by its row id
    public void deletePlannedMealById(final long id) {
        executors.diskIO().execute(() -> plannedMealDao.deleteById(id));
    }
}
