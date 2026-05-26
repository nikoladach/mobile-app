package com.foodis.recipies.data.db;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

// one planned meal occurrence in the planned_meals table.
// primary key is an auto-generated long (not the meal id) so the same recipe
// can be planned for multiple dates without colliding rows.
// dateMillis is stored as midnight utc epoch millis — makes date math easy,
// matches what MaterialDatePicker returns, and a single column indexes better than three.
@Entity(tableName = "planned_meals")
public class PlannedMealEntity {

    // auto-generated primary key, room fills this in on insert
    @PrimaryKey(autoGenerate = true)
    private long id;

    // themealdb meal id — used to navigate back to the recipe detail screen
    @NonNull
    private String mealId;

    // snapshot of the name at time it was planned, so the planner works offline
    private String mealName;

    // snapshot of thumbnail url, can be null
    @Nullable
    private String mealImageUrl;

    // midnight utc of the planned date — see DateUtil
    private long dateMillis;

    // how many portions, always >= 1
    private int servings;

    // room calls this when materialising rows from sqlite
    public PlannedMealEntity(long id, @NonNull String mealId, String mealName,
                             @Nullable String mealImageUrl, long dateMillis, int servings) {
        this.id = id;
        this.mealId = mealId;
        this.mealName = mealName;
        this.mealImageUrl = mealImageUrl;
        this.dateMillis = dateMillis;
        this.servings = servings;
    }

    // ----- getters / setters — required by room -----

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public long getDateMillis() {
        return dateMillis;
    }

    public void setDateMillis(long dateMillis) {
        this.dateMillis = dateMillis;
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        this.servings = servings;
    }
}
