package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

/** A lightweight meal item from filter.php (by category) and search.php results. */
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
