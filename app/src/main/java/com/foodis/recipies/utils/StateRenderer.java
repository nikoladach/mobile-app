package com.foodis.recipies.utils;

import android.view.View;

import com.foodis.recipies.databinding.ViewStateBinding;

/**
 * Toggles a shared {@link ViewStateBinding} overlay between loading / error /
 * offline / empty, and shows the content view on success. Keeps every screen's
 * state handling consistent.
 */
public class StateRenderer {

    private final ViewStateBinding state;
    private final View content;

    public StateRenderer(ViewStateBinding state, View content) {
        this.state = state;
        this.content = content;
    }

    public void setRetryListener(View.OnClickListener listener) {
        state.retryButton.setOnClickListener(listener);
    }

    public void setSettingsListener(View.OnClickListener listener) {
        state.settingsButton.setOnClickListener(listener);
    }

    public void showLoading() {
        state.getRoot().setVisibility(View.VISIBLE);
        state.progressIndicator.setVisibility(View.VISIBLE);
        state.stateMessage.setVisibility(View.GONE);
        state.retryButton.setVisibility(View.GONE);
        state.settingsButton.setVisibility(View.GONE);
        content.setVisibility(View.GONE);
    }

    public void showContent() {
        state.getRoot().setVisibility(View.GONE);
        content.setVisibility(View.VISIBLE);
    }

    public void showError(String message) {
        state.getRoot().setVisibility(View.VISIBLE);
        state.progressIndicator.setVisibility(View.GONE);
        state.stateMessage.setVisibility(View.VISIBLE);
        state.stateMessage.setText(message);
        state.retryButton.setVisibility(View.VISIBLE);
        state.settingsButton.setVisibility(View.GONE);
        content.setVisibility(View.GONE);
    }

    public void showOffline(String message) {
        state.getRoot().setVisibility(View.VISIBLE);
        state.progressIndicator.setVisibility(View.GONE);
        state.stateMessage.setVisibility(View.VISIBLE);
        state.stateMessage.setText(message);
        state.retryButton.setVisibility(View.VISIBLE);
        state.settingsButton.setVisibility(View.VISIBLE);
        content.setVisibility(View.GONE);
    }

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
