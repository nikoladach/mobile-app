package com.foodis.recipies.utils;

import android.view.View;

import com.foodis.recipies.databinding.ViewStateBinding;

/**
 * StateRenderer is a small helper that toggles the shared overlay defined
 * in {@code res/layout/view_state.xml} between the four "non-success"
 * states (LOADING, ERROR, OFFLINE, EMPTY) and hides itself again on
 * SUCCESS so the real content shows through.
 *
 * Why a helper class at all?
 *   Every screen needs the same five visibility tweaks (spinner on/off,
 *   message on/off, retry button on/off, settings button on/off, content
 *   view on/off). Without a helper, every Fragment would re-implement
 *   that logic and forget at least one of the visibility toggles. With
 *   the helper, every Fragment's render() boils down to five one-line
 *   cases in a switch.
 *
 * The renderer holds two references:
 *   - {@code state}: the ViewBinding for the included view_state.xml
 *     overlay (spinner, message TextView, Retry button, Open Settings
 *     button).
 *   - {@code content}: the actual screen content (e.g. a RecyclerView or
 *     a NestedScrollView) that should be visible on SUCCESS and hidden
 *     during every other state.
 */
public class StateRenderer {

    private final ViewStateBinding state;
    private final View content;

    public StateRenderer(ViewStateBinding state, View content) {
        this.state = state;
        this.content = content;
    }

    /** Sets the click listener for the Retry button shown in ERROR/OFFLINE. */
    public void setRetryListener(View.OnClickListener listener) {
        state.retryButton.setOnClickListener(listener);
    }

    /** Sets the click listener for the "Open Settings" button shown in OFFLINE. */
    public void setSettingsListener(View.OnClickListener listener) {
        state.settingsButton.setOnClickListener(listener);
    }

    /** LOADING: spinner visible, everything else hidden. */
    public void showLoading() {
        state.getRoot().setVisibility(View.VISIBLE);
        state.progressIndicator.setVisibility(View.VISIBLE);
        state.stateMessage.setVisibility(View.GONE);
        state.retryButton.setVisibility(View.GONE);
        state.settingsButton.setVisibility(View.GONE);
        content.setVisibility(View.GONE);
    }

    /** SUCCESS: overlay gone, real content visible. */
    public void showContent() {
        state.getRoot().setVisibility(View.GONE);
        content.setVisibility(View.VISIBLE);
    }

    /** ERROR: message + Retry button, no Settings button (it's network-agnostic). */
    public void showError(String message) {
        state.getRoot().setVisibility(View.VISIBLE);
        state.progressIndicator.setVisibility(View.GONE);
        state.stateMessage.setVisibility(View.VISIBLE);
        state.stateMessage.setText(message);
        state.retryButton.setVisibility(View.VISIBLE);
        state.settingsButton.setVisibility(View.GONE);
        content.setVisibility(View.GONE);
    }

    /** OFFLINE: message + Retry + Open Settings (so the user can fix Wi-Fi). */
    public void showOffline(String message) {
        state.getRoot().setVisibility(View.VISIBLE);
        state.progressIndicator.setVisibility(View.GONE);
        state.stateMessage.setVisibility(View.VISIBLE);
        state.stateMessage.setText(message);
        state.retryButton.setVisibility(View.VISIBLE);
        state.settingsButton.setVisibility(View.VISIBLE);
        content.setVisibility(View.GONE);
    }

    /** EMPTY: message only — no Retry, because retrying won't change "no results". */
    public void showEmpty(String message) {
        state.getRoot().setVisibility(View.VISIBLE);
        state.progressIndicator.setVisibility(View.GONE);
        state.stateMessage.setVisibility(View.VISIBLE);
        state.stateMessage.setText(message);
        state.retryButton.setVisibility(View.GONE);
        state.settingsButton.setVisibility(View.GONE);
        content.setVisibility(View.GONE);
    }
}
