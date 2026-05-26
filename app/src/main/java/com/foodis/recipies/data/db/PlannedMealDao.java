package com.foodis.recipies.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * Data Access Object for the {@code planned_meals} table.
 *
 * Three operations:
 *
 *   - {@link #insert(PlannedMealEntity)} — adds a row. No conflict
 *     strategy needed: the primary key is auto-generated, so we can't
 *     collide.
 *
 *   - {@link #deleteById(long)} — removes one planned-meal
 *     occurrence by its row id. Note we use the ROW id (not the meal
 *     id) because the same meal can appear on multiple dates.
 *
 *   - {@link #getAllPlannedMeals()} — reactive list for the Planner
 *     screen. Sorted by {@code dateMillis} so meals come back grouped
 *     by date already; within a date, by {@code id} for stable
 *     insertion order.
 */
@Dao
public interface PlannedMealDao {

    /** Insert a planned meal. Room fills in the auto-generated id. */
    @Insert
    void insert(PlannedMealEntity meal);

    /** Delete by row id. */
    @Query("DELETE FROM planned_meals WHERE id = :id")
    void deleteById(long id);

    /**
     * Reactive query for the Planner screen. Sorted by date, then by
     * insertion order within each date.
     */
    @Query("SELECT * FROM planned_meals ORDER BY dateMillis ASC, id ASC")
    LiveData<List<PlannedMealEntity>> getAllPlannedMeals();
}
