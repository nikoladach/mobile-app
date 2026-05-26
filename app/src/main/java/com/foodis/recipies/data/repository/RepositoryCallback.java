package com.foodis.recipies.data.repository;

// simple callback for async repository methods. exactly one of these two methods always fires,
// and it always fires on the main thread so its safe to touch livedata from inside it.
// the error message is an internal code like "server", "network", "notfound" —
// viewmodels translate it into something user-facing, we never show the raw value.
public interface RepositoryCallback<T> {

    // called once when the request finishes successfully
    void onSuccess(T data);

    // called once on failure. message is an internal code, not shown to user directly.
    void onError(String message);
}
