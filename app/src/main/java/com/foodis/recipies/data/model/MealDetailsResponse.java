package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Top-level JSON wrapper for {@code lookup.php?i={mealId}}. Even though
 * we're looking up a single meal, TheMealDB still returns:
 *
 * <pre>
 * { "meals": [ { full details object } ] }
 * </pre>
 *
 * So we parse it as a list and the Repository grabs index 0.
 *
 * The list itself can also be null if the meal id doesn't exist — the
 * Repository treats that case as "notfound" and reports an error to the
 * ViewModel.
 */
public class MealDetailsResponse {

    @SerializedName("meals")
    private List<MealDetailsDto> meals;

    public List<MealDetailsDto> getMeals() {
        return meals;
    }
}
