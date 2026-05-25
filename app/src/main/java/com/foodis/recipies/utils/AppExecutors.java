package com.foodis.recipies.utils;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Centralised threading for off-main-thread work. Room write operations run on
 * the single-thread {@link ExecutorService}; results are posted back to the UI
 * thread via {@link #mainThread()}.
 */
public final class AppExecutors {

    private static volatile AppExecutors instance;

    private final ExecutorService diskIO;
    private final Handler mainThreadHandler;

    private AppExecutors() {
        this.diskIO = Executors.newSingleThreadExecutor();
        this.mainThreadHandler = new Handler(Looper.getMainLooper());
    }

    public static AppExecutors getInstance() {
        if (instance == null) {
            synchronized (AppExecutors.class) {
                if (instance == null) {
                    instance = new AppExecutors();
                }
            }
        }
        return instance;
    }

    public ExecutorService diskIO() {
        return diskIO;
    }

    public void mainThread(Runnable runnable) {
        mainThreadHandler.post(runnable);
    }
}
