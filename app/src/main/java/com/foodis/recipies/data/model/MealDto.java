package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

// lightweight meal shape from filter.php (meals by category) and search.php.
// these endpoints only return three fields per meal — id, name, and thumbnail.
// when the user taps one we use the id to fetch full details via lookup.php.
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
