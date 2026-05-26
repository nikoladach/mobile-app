package com.foodis.recipies.data.db;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

// one saved recipe — maps to one row in the favorite_recipes table.
// we only store id, name, and image url because thats all a list item needs to render.
// full recipe details get re-fetched from the api when user opens a saved favourite.
// the unique index on mealId is what actually prevents saving the same recipe twice —
// enforced by sqlite itself, not just a convention.
@Entity(tableName = "favorite_recipes")
public class FavoriteRecipeEntity {

    // primary key, matches themealdb's idMeal
    @PrimaryKey
    @NonNull
    private String mealId;

    // e.g. "Teriyaki Chicken Casserole"
    private String mealName;

    // thumbnail url, can be null for some meals
    @Nullable
    private String mealImageUrl;

    // room calls this when it reads rows back from sqlite
    public FavoriteRecipeEntity(@NonNull String mealId, String mealName, @Nullable String mealImageUrl) {
        this.mealId = mealId;
        this.mealName = mealName;
        this.mealImageUrl = mealImageUrl;
    }

    // ----- getters / setters — room needs these to read and write the fields -----

    @NonNull
    public String getMealId() {
        return mealId;
    }

    public void setMealId(@NonNull String mealId) {
        this.mealId = mealId;
    }

    public String getMealName() {
        return mealName;
    }

    public void setMealName(String mealName) {
        this.mealName = mealName;
    }

    @Nullable
    public String getMealImageUrl() {
        return mealImageUrl;
    }

    public void setMealImageUrl(@Nullable String mealImageUrl) {
        this.mealImageUrl = mealImageUrl;
    }
}
