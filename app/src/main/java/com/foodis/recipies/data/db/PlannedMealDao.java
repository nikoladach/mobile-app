package com.foodis.recipies.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

// dao for the planned_meals table. three operations: insert, delete by row id,
// and a reactive query sorted by date then by insertion order within each date.
// note: we delete by row id (not meal id) because the same meal can be planned on multiple dates.
@Dao
public interface PlannedMealDao {

    // insert a planned meal. room fills in the auto-generated id.
    @Insert
    void insert(PlannedMealEntity meal);

    // delete a specific planned meal occurrence by its row id
    @Query("DELETE FROM planned_meals WHERE id = :id")
    void deleteById(long id);

    // reactive list for the planner screen, sorted by date then insertion order
    @Query("SELECT * FROM planned_meals ORDER BY dateMillis ASC, id ASC")
    LiveData<List<PlannedMealEntity>> getAllPlannedMeals();
}
