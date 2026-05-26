package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Top-level JSON wrapper for {@code filter.php} (meals by category) and
 * {@code search.php} (search by meal name). Both endpoints return:
 *
 * <pre>
 * { "meals": [ { ... }, { ... } ] }
 * </pre>
 *
 * Important quirk: TheMealDB returns {@code { "meals": null }} (not an
 * empty list) when there are no matches. The Repository handles that by
 * substituting an empty list before passing the result up to the
 * ViewModel — see {@code RecipeRepository.mealsCallback(...)}.
 */
public class MealsResponse {

    @SerializedName("meals")
    private List<MealDto> meals;

    /** May be null if TheMealDB returned no results. */
    public List<MealDto> getMeals() {
        return meals;
    }
}
