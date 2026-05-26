package com.foodis.recipies.utils;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AppExecutors is the project's central place for "do this off the main
 * thread, then come back". It exists because the assignment brief requires
 * all database operations to run on an {@link ExecutorService} (not on
 * coroutines and not on the UI thread).
 *
 * There are two halves to it:
 *
 *   1. {@link #diskIO()} — a single-threaded {@link ExecutorService}.
 *      We use this for every Room write (insert / delete) and for the one
 *      synchronous Room read we have ({@code countById}).
 *
 *      A single thread (rather than a pool) is deliberate: writes happen
 *      in submission order, so two of them can't race against each other.
 *
 *   2. {@link #mainThread(Runnable)} — a tiny convenience that hops a
 *      Runnable back onto the UI thread via the main-looper {@link Handler}.
 *      We use it when a background DB read needs to deliver its result to
 *      a Fragment / ViewModel that lives on the main thread.
 *
 * Singleton via double-checked locking — we want exactly one
 * ExecutorService for the whole app lifetime so we don't accidentally
 * spawn a new thread every time a Fragment is created.
 */
public final class AppExecutors {

    private static volatile AppExecutors instance;

    private final ExecutorService diskIO;
    private final Handler mainThreadHandler;

    /** Private — go through {@link #getInstance()}. */
    private AppExecutors() {
        // A single worker thread for disk I/O. Tasks run in submission order.
        this.diskIO = Executors.newSingleThreadExecutor();
        // Looper.getMainLooper() always points at the UI thread.
        this.mainThreadHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * Returns the one and only AppExecutors instance. The double-checked
     * locking pattern keeps the construction cheap (no synchronisation
     * after the first call) while still being safe if two threads call
     * this for the very first time at the same moment.
     */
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

    /**
     * The ExecutorService the Repository submits Room work to.
     * Anything passed to {@code execute(...)} on the result runs on a
     * background thread.
     */
    public ExecutorService diskIO() {
        return diskIO;
    }

    /**
     * Posts a Runnable onto the main thread. Use this when a background
     * task (e.g. a synchronous Room query) needs to deliver its result
     * back to UI code.
     */
    public void mainThread(Runnable runnable) {
        mainThreadHandler.post(runnable);
    }
}
