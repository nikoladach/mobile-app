package com.foodis.recipies.data.repository;

/**
 * Tiny callback interface used by every async {@code RecipeRepository}
 * method.
 *
 * Why our own interface instead of Retrofit's {@code Callback<T>}?
 * Because the ViewModels shouldn't have to import any networking types.
 * If we ever swap Retrofit for something else (Volley, OkHttp directly,
 * a different library), the ViewModels don't change — they only know
 * about {@code RepositoryCallback}.
 *
 * The contract:
 *   - exactly one of {@code onSuccess} or {@code onError} is called.
 *   - the callback fires on the MAIN THREAD, so it's safe to touch
 *     LiveData and Views from inside it.
 *
 * @param <T> the type of data delivered on success
 */
public interface RepositoryCallback<T> {

    /** Called once when the request completes successfully. */
    void onSuccess(T data);

    /**
     * Called once when the request fails. The message is an internal
     * code ("server", "network", "notfound") — the ViewModel translates
     * it into a user-facing string. We never show this raw value to the
     * user.
     */
    void onError(String message);
}
