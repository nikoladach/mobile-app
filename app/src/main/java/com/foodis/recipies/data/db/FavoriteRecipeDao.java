package com.foodis.recipies.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface FavoriteRecipeDao {

    /** IGNORE prevents duplicate favourites (mealId is the primary key). */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(FavoriteRecipeEntity recipe);

    @Delete
    void delete(FavoriteRecipeEntity recipe);

    @Query("DELETE FROM favorite_recipes WHERE mealId = :mealId")
    void deleteById(String mealId);

    /** Reactive list for the Favourites screen; Room runs this off the main thread. */
    @Query("SELECT * FROM favorite_recipes ORDER BY mealName ASC")
    LiveData<List<FavoriteRecipeEntity>> getAllFavorites();

    /** Synchronous favourite check; call only from a background thread. */
    @Query("SELECT COUNT(*) FROM favorite_recipes WHERE mealId = :mealId")
    int countById(String mealId);
}
