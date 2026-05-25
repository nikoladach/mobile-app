package com.foodis.recipies.data.repository;

/** Simple one-shot async result callback for repository API calls. */
public interface RepositoryCallback<T> {
    void onSuccess(T data);

    void onError(String message);
}
