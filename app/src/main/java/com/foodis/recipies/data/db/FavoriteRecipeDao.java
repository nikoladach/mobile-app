package com.foodis.recipies.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

// dao for the favorite_recipes table.
// room generates all the actual sql at build time based on the annotations.
// we just declare what we want and room provides the implementation.
@Dao
public interface FavoriteRecipeDao {

    // insert a favourite. IGNORE means if a row with the same mealId already exists
    // it just does nothing instead of crashing — thats what prevents duplicate saves.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(FavoriteRecipeEntity recipe);

    // delete by entity. not actually called anywhere in app right now but the
    // brief asked for @Delete in the dao so its kept here.
    @Delete
    void delete(FavoriteRecipeEntity recipe);

    // delete by id — easier when you only have the id and not the full entity object
    @Query("DELETE FROM favorite_recipes WHERE mealId = :mealId")
    void deleteById(String mealId);

    // room runs this on a background thread and re-runs it automatically whenever
    // the table changes. fragments just observe and get updates for free.
    @Query("SELECT * FROM favorite_recipes ORDER BY mealName ASC")
    LiveData<List<FavoriteRecipeEntity>> getAllFavorites();

    // synchronous check — returns 1 if the meal is saved, 0 if not.
    // must be called from background thread, see RecipeRepository.isFavorite()
    @Query("SELECT COUNT(*) FROM favorite_recipes WHERE mealId = :mealId")
    int countById(String mealId);
}
