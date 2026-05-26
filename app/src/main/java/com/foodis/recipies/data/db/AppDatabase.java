package com.foodis.recipies.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// room database entry point for the app.
// version history: v1 had just favorites, v2 added planned meals, v3 switched
// planned meals from a day-of-week int to a date-in-millis long so you can plan
// for any specific calendar date.
// fallbackToDestructiveMigration wipes and rebuilds the db on schema changes — simple
// for a coursework project. a real app would write proper migration objects.
@Database(
        entities = {FavoriteRecipeEntity.class, PlannedMealEntity.class},
        version = 3,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    // sqlite file name on disk
    private static final String DB_NAME = "foodis.db";

    // volatile so changes are visible to other threads right away
    private static volatile AppDatabase instance;

    // ----- daos -----

    public abstract FavoriteRecipeDao favoriteRecipeDao();

    public abstract PlannedMealDao plannedMealDao();

    // ----- singleton -----

    // returns the singleton. double-checked locking means the heavy build only happens
    // once even if two threads call this for the first time simultaneously.
    // pass any context — we call getApplicationContext() internally so we never
    // hold onto an activity.
    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DB_NAME)
                            // simplest migration policy for a coursework project — just wipe and rebuild.
                            // a real app would have a Migration object that only adds the new table.
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
