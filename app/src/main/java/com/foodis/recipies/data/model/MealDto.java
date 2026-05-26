package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

/**
 * The "lightweight" meal shape returned by {@code filter.php?c=...} (meals
 * in a category) and {@code search.php?s=...} (search results). These
 * endpoints only give us three fields per meal — the id, the name and the
 * thumbnail — which is exactly what a list item in a RecyclerView needs.
 *
 * When the user taps one of these, we use {@link #getIdMeal()} to fetch
 * the FULL details via {@code lookup.php?i=...} which returns a
 * {@link MealDetailsDto}.
 *
 * The {@code @SerializedName} annotation tells Gson which JSON key maps
 * to which Java field. We could rename the Java fields to e.g.
 * {@code id} / {@code name} / {@code imageUrl} — but keeping them
 * identical to the JSON keys makes it instantly obvious which API field
 * we're looking at when debugging.
 */
public class MealDto {

    @SerializedName("idMeal")
    private String idMeal;

    @SerializedName("strMeal")
    private String strMeal;

    @SerializedName("strMealThumb")
    private String strMealThumb;

    public String getIdMeal() {
        return idMeal;
    }

    public String getStrMeal() {
        return strMeal;
    }

    public String getStrMealThumb() {
        return strMealThumb;
    }
}
