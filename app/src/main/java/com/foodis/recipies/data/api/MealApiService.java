package com.foodis.recipies.data.api;

import com.foodis.recipies.data.model.CategoriesResponse;
import com.foodis.recipies.data.model.MealDetailsResponse;
import com.foodis.recipies.data.model.MealsResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

// retrofit turns this interface into real http calls at runtime — we just write
// method signatures with annotations, retrofit handles the actual implementation.
// @GET is the relative path, @Query appends url params like ?c=beef.
// nothing actually happens until someone calls .enqueue() on the returned Call object.
public interface MealApiService {

    // all meal categories
    @GET("categories.php")
    Call<CategoriesResponse> getCategories();

    // meals in a specific category
    @GET("filter.php")
    Call<MealsResponse> getMealsByCategory(@Query("c") String category);

    // search meals by name
    @GET("search.php")
    Call<MealsResponse> searchMeals(@Query("s") String query);

    // full details for one specific meal by id
    @GET("lookup.php")
    Call<MealDetailsResponse> getMealDetails(@Query("i") String mealId);
}
