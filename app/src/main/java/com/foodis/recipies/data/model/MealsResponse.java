package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

// response wrapper for filter.php and search.php. both return the same shape:
// { "meals": [ { ... } ] }
// heads up: themealdb returns { "meals": null } (not an empty list) when there
// are no results. the repository swaps null for an empty list before passing it up.
public class MealsResponse {

    @SerializedName("meals")
    private List<MealDto> meals;

    // may be null if themealdb returned no results — repository handles this case
    public List<MealDto> getMeals() {
        return meals;
    }
}
