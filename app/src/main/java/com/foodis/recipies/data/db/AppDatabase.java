package com.foodis.recipies.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * The Room database entry point.
 *
 * Schema version history:
 *   - v1: just {@link FavoriteRecipeEntity}.
 *   - v2: added {@link PlannedMealEntity} for the meal planner feature.
 *   - v3: changed {@code PlannedMealEntity.dayOfWeek} (int 1..7) to
 *         {@code dateMillis} (long, midnight-UTC). Lets meals be
 *         planned for any specific calendar date, not just an abstract
 *         day of the week.
 *
 * Each version bump is paired with
 * {@code fallbackToDestructiveMigration()}, which wipes the DB and
 * rebuilds it from scratch on schema change. That's the simplest
 * policy for a coursework project: any locally planned meals from
 * earlier versions are lost, but favourites can be re-saved easily
 * and recipes are re-fetched from TheMealDB anyway. A production app
 * would write a proper {@code Migration} per version.
 *
 * AppDatabase is abstract because Room generates the implementation at
 * build time. We declare the entities, the version, and the DAOs we
 * want; Room provides everything else.
 */
@Database(
        entities = {FavoriteRecipeEntity.class, PlannedMealEntity.class},
        version = 3,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    /** SQLite file name on disk. */
    private static final String DB_NAME = "foodis.db";

    /** {@code volatile} so writes are visible to other threads immediately. */
    private static volatile AppDatabase instance;

    // ----- DAOs ----- //

    public abstract FavoriteRecipeDao favoriteRecipeDao();

    public abstract PlannedMealDao plannedMealDao();

    // ----- Singleton ----- //

    /**
     * Returns the singleton AppDatabase. Always pass any Context — we
     * call {@code getApplicationContext()} internally so we never hold
     * onto an Activity.
     */
    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DB_NAME)
                            // Simplest viable migration policy for coursework.
                            // In a production app we'd write a proper Migration
                            // object that just runs CREATE TABLE planned_meals.
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
