package com.foodis.recipies.data.api;

import com.foodis.recipies.data.model.CategoriesResponse;
import com.foodis.recipies.data.model.MealDetailsResponse;
import com.foodis.recipies.data.model.MealsResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/** Retrofit interface for TheMealDB (v1 test key "1"). */
public interface MealApiService {

    @GET("categories.php")
    Call<CategoriesResponse> getCategories();

    @GET("filter.php")
    Call<MealsResponse> getMealsByCategory(@Query("c") String category);

    @GET("search.php")
    Call<MealsResponse> searchMeals(@Query("s") String query);

    @GET("lookup.php")
    Call<MealDetailsResponse> getMealDetails(@Query("i") String mealId);
}
