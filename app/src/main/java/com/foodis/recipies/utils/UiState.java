package com.foodis.recipies.utils;

import androidx.annotation.Nullable;

/**
 * Immutable screen-state holder for data-loading screens. Java equivalent of the
 * sealed UiState in the spec: each screen renders one of these states.
 *
 * @param <T> the success payload type
 */
public class UiState<T> {

    public enum Status {LOADING, SUCCESS, ERROR, OFFLINE, EMPTY}

    private final Status status;
    @Nullable
    private final T data;
    @Nullable
    private final String message;

    private UiState(Status status, @Nullable T data, @Nullable String message) {
        this.status = status;
        this.data = data;
        this.message = message;
    }

    public static <T> UiState<T> loading() {
        return new UiState<>(Status.LOADING, null, null);
    }

    public static <T> UiState<T> success(T data) {
        return new UiState<>(Status.SUCCESS, data, null);
    }

    public static <T> UiState<T> error(String message) {
        return new UiState<>(Status.ERROR, null, message);
    }

    public static <T> UiState<T> offline() {
        return new UiState<>(Status.OFFLINE, null, null);
    }

    public static <T> UiState<T> empty() {
        return new UiState<>(Status.EMPTY, null, null);
    }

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
