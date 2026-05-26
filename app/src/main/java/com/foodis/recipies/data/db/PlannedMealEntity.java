package com.foodis.recipies.data.db;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * One planned meal — i.e. one row in the {@code planned_meals} table.
 *
 * The primary key is an auto-generated {@code long}, NOT the meal id,
 * so the same recipe can be planned multiple times (e.g. "Spaghetti on
 * March 9 AND on March 16"). Using mealId as the PK would collapse
 * those into one row.
 *
 * Fields:
 *   - {@code id}           — auto-generated row id, the PK.
 *   - {@code mealId}       — TheMealDB id, used to re-open the recipe.
 *   - {@code mealName}     — display name (snapshot at the time it was
 *     planned), so the planner screen works offline.
 *   - {@code mealImageUrl} — thumbnail URL (also snapshotted).
 *   - {@code dateMillis}   — the planned calendar date as midnight-UTC
 *     epoch millis (see {@code DateUtil}). Stored as a long instead of
 *     three year/month/day ints because:
 *       • date math (add a day, sort, range queries) is trivial,
 *       • it matches what MaterialDatePicker produces, and
 *       • SQLite can index a single column more efficiently than three.
 *   - {@code servings}     — portions to cook. Always >= 1.
 */
@Entity(tableName = "planned_meals")
public class PlannedMealEntity {

    /** Auto-generated primary key — Room fills it in on insert. */
    @PrimaryKey(autoGenerate = true)
    private long id;

    /** TheMealDB meal id. Used to navigate back to the Recipe Detail screen. */
    @NonNull
    private String mealId;

    /** Snapshot of the meal name at the time it was added to the plan. */
    private String mealName;

    /** Snapshot of the thumbnail URL. Nullable because some meals have none. */
    @Nullable
    private String mealImageUrl;

    /** Midnight UTC of the planned calendar date. See {@code DateUtil}. */
    private long dateMillis;

    /** Servings/portions for this planned occurrence. Always >= 1. */
    private int servings;

    /** Room calls this when materialising rows from SQLite. */
    public PlannedMealEntity(long id, @NonNull String mealId, String mealName,
                             @Nullable String mealImageUrl, long dateMillis, int servings) {
        this.id = id;
        this.mealId = mealId;
        this.mealName = mealName;
        this.mealImageUrl = mealImageUrl;
        this.dateMillis = dateMillis;
        this.servings = servings;
    }

    // ----- Getters / setters: required by Room's annotation processor. ----- //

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
