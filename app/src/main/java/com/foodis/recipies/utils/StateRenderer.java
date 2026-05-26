package com.foodis.recipies.utils;

import android.view.View;

import com.foodis.recipies.databinding.ViewStateBinding;

// drives the loading/error/offline/empty overlay (view_state.xml) and hides it
// on success to reveal the real content behind it.
// without this every fragment would re-implement the same five visibility tweaks
// and inevitably forget at least one. with it, each fragment's render() is just
// a five-line switch.
// holds two refs: the state overlay binding and the actual content view.
public class StateRenderer {

    private final ViewStateBinding state;
    private final View content;

    public StateRenderer(ViewStateBinding state, View content) {
        this.state = state;
        this.content = content;
    }

    // retry button shown in error and offline states
    public void setRetryListener(View.OnClickListener listener) {
        state.retryButton.setOnClickListener(listener);
    }

    // "open settings" button shown only in offline state
    public void setSettingsListener(View.OnClickListener listener) {
        state.settingsButton.setOnClickListener(listener);
    }

    // loading: show spinner, hide everything else
    public void showLoading() {
        state.getRoot().setVisibility(View.VISIBLE);
        state.progressIndicator.setVisibility(View.VISIBLE);
        state.stateMessage.setVisibility(View.GONE);
        state.retryButton.setVisibility(View.GONE);
        state.settingsButton.setVisibility(View.GONE);
        content.setVisibility(View.GONE);
    }

    // success: hide overlay, show real content
    public void showContent() {
        state.getRoot().setVisibility(View.GONE);
        content.setVisibility(View.VISIBLE);
    }

    // error: show message + retry button. no settings button — error is not network-specific.
    public void showError(String message) {
        state.getRoot().setVisibility(View.VISIBLE);
        state.progressIndicator.setVisibility(View.GONE);
        state.stateMessage.setVisibility(View.VISIBLE);
        state.stateMessage.setText(message);
        state.retryButton.setVisibility(View.VISIBLE);
        state.settingsButton.setVisibility(View.GONE);
        content.setVisibility(View.GONE);
    }

    // offline: show message + retry + settings button so user can fix their wi-fi
    public void showOffline(String message) {
        state.getRoot().setVisibility(View.VISIBLE);
        state.progressIndicator.setVisibility(View.GONE);
        state.stateMessage.setVisibility(View.VISIBLE);
        state.stateMessage.setText(message);
        state.retryButton.setVisibility(View.VISIBLE);
        state.settingsButton.setVisibility(View.VISIBLE);
        content.setVisibility(View.GONE);
    }

    // empty: show message only — no retry because the server responded fine, just had no results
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
