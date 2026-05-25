package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** Wrapper for filter.php and search.php responses: { "meals": [ ... ] }.
 *  TheMealDB returns { "meals": null } when there are no results. */
public class MealsResponse {

    @SerializedName("meals")
    private List<MealDto> meals;

    public List<MealDto> getMeals() {
        return meals;
    }
}
