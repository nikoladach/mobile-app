package com.foodis.recipies.data.db;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * One saved favourite recipe — i.e. one row in the {@code favorite_recipes}
 * table.
 *
 * Room reads the {@link Entity} annotation when it generates the database
 * code, and uses {@link PrimaryKey} to set up a UNIQUE INDEX on
 * {@code mealId}. That index is what physically prevents the same recipe
 * from being saved twice — it isn't just a convention, it's enforced by
 * SQLite itself.
 *
 * Note that we deliberately store only the THREE fields a list cell needs
 * to render (id, name, image URL). The full recipe details live on
 * TheMealDB and we re-fetch them by id whenever the user opens a saved
 * favourite. That keeps the local DB small and means saved recipes stay
 * up-to-date if the source data changes.
 *
 * Why a Java class with getters/setters instead of a record? Because
 * Room's annotation processor expects a no-arg-friendly POJO with public
 * getters. Records work in newer Room versions but the verbose POJO
 * style matches what the course materials teach.
 */
@Entity(tableName = "favorite_recipes")
public class FavoriteRecipeEntity {

    /** Primary key — same value as TheMealDB's idMeal. */
    @PrimaryKey
    @NonNull
    private String mealId;

    /** Display name of the meal, e.g. "Teriyaki Chicken Casserole". */
    private String mealName;

    /** Thumbnail URL. Nullable because not every meal in TheMealDB has one. */
    @Nullable
    private String mealImageUrl;

    /** Room calls this constructor when it reads a row back from SQLite. */
    public FavoriteRecipeEntity(@NonNull String mealId, String mealName, @Nullable String mealImageUrl) {
        this.mealId = mealId;
        this.mealName = mealName;
        this.mealImageUrl = mealImageUrl;
    }

    // ----- Getters / setters: required by Room's annotation processor. ----- //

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
