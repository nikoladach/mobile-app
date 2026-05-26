package com.foodis.recipies.utils;

import androidx.annotation.Nullable;

/**
 * UiState is the single object every screen passes around to describe
 * "what should the UI be showing right now?". It bundles three things:
 *
 *   - a {@link Status} telling us which of the five visual states we're in,
 *   - an optional payload (the data the screen needs when status is SUCCESS),
 *   - an optional message (used when status is ERROR).
 *
 * Why an immutable holder instead of a sealed class? Java doesn't have
 * sealed classes the way Kotlin does, so we fake it: one class, an enum for
 * the variant, and static factory methods (loading(), success(), error(),
 * offline(), empty()) so callers can't accidentally build an invalid
 * combination like "SUCCESS but no data".
 *
 * @param <T> the type of data carried in the SUCCESS variant
 */
public class UiState<T> {

    /** Every screen-state variant the UI knows how to render. */
    public enum Status {LOADING, SUCCESS, ERROR, OFFLINE, EMPTY}

    private final Status status;
    @Nullable
    private final T data;          // populated only when status == SUCCESS
    @Nullable
    private final String message;  // populated only when status == ERROR

    /** Private — callers must go through the static factories below. */
    private UiState(Status status, @Nullable T data, @Nullable String message) {
        this.status = status;
        this.data = data;
        this.message = message;
    }

    // ------------------------------------------------------------------ //
    // Factory methods: the only way to construct a UiState.              //
    // Each one corresponds to exactly one row in the "five states" table //
    // in EXPLANATION.md.                                                 //
    // ------------------------------------------------------------------ //

    /** "We just kicked off a request — show the spinner." */
    public static <T> UiState<T> loading() {
        return new UiState<>(Status.LOADING, null, null);
    }

    /** "We got the data — render it." */
    public static <T> UiState<T> success(T data) {
        return new UiState<>(Status.SUCCESS, data, null);
    }

    /** "Something went wrong on the server side — tell the user and show Retry." */
    public static <T> UiState<T> error(String message) {
        return new UiState<>(Status.ERROR, null, message);
    }

    /** "The device has no internet — show the offline screen, don't fire the request." */
    public static <T> UiState<T> offline() {
        return new UiState<>(Status.OFFLINE, null, null);
    }

    /** "The request worked, but the result is empty — show a friendly 'no results' state." */
    public static <T> UiState<T> empty() {
        return new UiState<>(Status.EMPTY, null, null);
    }

    // ------------------------------------------------------------------ //
    // Getters used by Fragments inside their render() method.            //
    // ------------------------------------------------------------------ //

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
