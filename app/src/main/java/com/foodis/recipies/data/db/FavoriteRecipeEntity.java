package com.foodis.recipies.data.db;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** A saved favourite recipe. Stores only lightweight info; full details are
 *  re-fetched from TheMealDB by mealId when the recipe is opened. */
@Entity(tableName = "favorite_recipes")
public class FavoriteRecipeEntity {

    @PrimaryKey
    @NonNull
    private String mealId;

    private String mealName;

    @Nullable
    private String mealImageUrl;

    public FavoriteRecipeEntity(@NonNull String mealId, String mealName, @Nullable String mealImageUrl) {
        this.mealId = mealId;
        this.mealName = mealName;
        this.mealImageUrl = mealImageUrl;
    }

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
