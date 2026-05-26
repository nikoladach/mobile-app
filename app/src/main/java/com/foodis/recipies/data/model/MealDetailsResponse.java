package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

// wrapper for lookup.php response. even for a single meal, themealdb still returns
// { "meals": [ { ... } ] } — a list with one item. we grab index 0 in the repository.
// the list can also be null if the id doesn't exist — repository handles that as an error.
public class MealDetailsResponse {

    @SerializedName("meals")
    private List<MealDetailsDto> meals;

    public List<MealDetailsDto> getMeals() {
        return meals;
    }
}
