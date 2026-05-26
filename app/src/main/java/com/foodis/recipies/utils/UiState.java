package com.foodis.recipies.utils;

import androidx.annotation.Nullable;

// wrapper that describes what the ui should be showing right now: a status enum,
// an optional data payload (only on success), and an optional error message.
// static factory methods enforce valid combinations — you can't accidentally
// build "success with no data" or "error with data attached".
public class UiState<T> {

    // all the screen states the ui knows how to render
    public enum Status {LOADING, SUCCESS, ERROR, OFFLINE, EMPTY}

    private final Status status;
    @Nullable
    private final T data;          // only set when status == SUCCESS
    @Nullable
    private final String message;  // only set when status == ERROR

    // private — use the static factories below
    private UiState(Status status, @Nullable T data, @Nullable String message) {
        this.status = status;
        this.data = data;
        this.message = message;
    }

    // ----- factory methods — the only way to construct a UiState -----

    // kick off a request — show the spinner
    public static <T> UiState<T> loading() {
        return new UiState<>(Status.LOADING, null, null);
    }

    // request done — render the data
    public static <T> UiState<T> success(T data) {
        return new UiState<>(Status.SUCCESS, data, null);
    }

    // something went wrong — show error message and retry button
    public static <T> UiState<T> error(String message) {
        return new UiState<>(Status.ERROR, null, message);
    }

    // no internet — show offline screen without even firing the request
    public static <T> UiState<T> offline() {
        return new UiState<>(Status.OFFLINE, null, null);
    }

    // request worked but returned no results — show a friendly empty state
    public static <T> UiState<T> empty() {
        return new UiState<>(Status.EMPTY, null, null);
    }

    // ----- getters used by fragments inside their render() method -----

    public Status getStatus() {
        return status;
    }

    @Nullable
    public T getData() {
        return data;
    }

    @Nullable
    public String getMessage() {
        return message;
    }
}
