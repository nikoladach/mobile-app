package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** Wrapper for lookup.php response: { "meals": [ { full details } ] }. */
public class MealDetailsResponse {

    @SerializedName("meals")
    private List<MealDetailsDto> meals;

    public List<MealDetailsDto> getMeals() {
        return meals;
    }
}
