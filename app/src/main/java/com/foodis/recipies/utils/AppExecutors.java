package com.foodis.recipies.utils;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// central place for running work off the main thread.
// two halves: diskIO() is a single-threaded executor for all room writes (and the one
// synchronous room read we have), and mainThread() posts a runnable back to the ui thread.
// single thread for disk i/o is deliberate — writes happen in submission order with no races.
// singleton via double-checked locking so we dont spawn a new thread every time a fragment is created.
public final class AppExecutors {

    private static volatile AppExecutors instance;

    private final ExecutorService diskIO;
    private final Handler mainThreadHandler;

    private AppExecutors() {
        // single worker thread for disk i/o — tasks run in the order they were submitted
        this.diskIO = Executors.newSingleThreadExecutor();
        // Looper.getMainLooper() always points at the ui thread
        this.mainThreadHandler = new Handler(Looper.getMainLooper());
    }

    // double-checked locking — construction only happens on first call,
    // safe if two threads try to initialize at the exact same moment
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

    // the executor the repository submits room work to.
    // tasks passed to execute() run on a background thread.
    public ExecutorService diskIO() {
        return diskIO;
    }

    // post a runnable back to the ui thread. use this when a background db query
    // needs to deliver its result to a fragment or viewmodel.
    public void mainThread(Runnable runnable) {
        mainThreadHandler.post(runnable);
    }
}
