package com.foodis.recipies.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/**
 * Data Access Object for the {@code favorite_recipes} table.
 *
 * A DAO in Room is just an interface with annotated methods — Room writes
 * the actual implementation at build time. The annotations tell Room what
 * SQL to run:
 *
 *   - {@link Insert} / {@link Delete}: Room infers the SQL from the entity.
 *   - {@link Query}: we write the SQL by hand, and Room generates the
 *     binding code to plug parameters in safely (no string concatenation,
 *     no SQL injection).
 *
 * The brief explicitly required a DAO that exposes insert, delete and
 * query methods — all three are here.
 */
@Dao
public interface FavoriteRecipeDao {

    /**
     * Insert a favourite. {@code OnConflictStrategy.IGNORE} means: if a
     * row with the same {@code mealId} already exists (because mealId is
     * the primary key), this INSERT becomes a no-op instead of throwing a
     * {@code SQLiteConstraintException}.
     *
     * This is what physically prevents duplicate favourites — required by
     * the brief.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(FavoriteRecipeEntity recipe);

    /**
     * Delete by entity — Room matches on the primary key. We don't
     * actually call this from the app (we use {@link #deleteById(String)}
     * instead), but it's kept here because:
     *   - The brief asks for {@code @Delete} in the DAO.
     *   - It's a useful method to leave on a DAO API.
     */
    @Delete
    void delete(FavoriteRecipeEntity recipe);

    /**
     * Delete by id. More convenient than {@link #delete} when we don't
     * have the full entity in hand (e.g. on the detail screen, we only
     * know the mealId).
     */
    @Query("DELETE FROM favorite_recipes WHERE mealId = :mealId")
    void deleteById(String mealId);

    /**
     * Reactive query for the Favourites screen.
     *
     * Returning {@link LiveData} from a DAO is a Room superpower:
     *   - Room runs the SELECT on its own background thread (so no main
     *     thread access).
     *   - Whenever any insert/delete touches the {@code favorite_recipes}
     *     table, Room re-runs the SELECT and posts the new list to the
     *     LiveData. The Favourites screen updates automatically.
     */
    @Query("SELECT * FROM favorite_recipes ORDER BY mealName ASC")
    LiveData<List<FavoriteRecipeEntity>> getAllFavorites();

    /**
     * Synchronous "does a row with this id exist?" check. Returns 1 if
     * yes, 0 if no.
     *
     * Because this method is synchronous, we MUST call it from a
     * background thread — see {@code RecipeRepository.isFavorite(...)}
     * which wraps it in an {@code AppExecutors.diskIO().execute(...)}.
     */
    @Query("SELECT COUNT(*) FROM favorite_recipes WHERE mealId = :mealId")
    int countById(String mealId);
}
