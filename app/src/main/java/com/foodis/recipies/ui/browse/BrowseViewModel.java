package com.foodis.recipies.ui.browse;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.foodis.recipies.data.model.CategoryDto;
import com.foodis.recipies.data.repository.RecipeRepository;
import com.foodis.recipies.data.repository.RepositoryCallback;
import com.foodis.recipies.utils.NetworkUtils;
import com.foodis.recipies.utils.UiState;

import java.util.List;

/**
 * ViewModel for the Browse screen.
 *
 * Why {@link AndroidViewModel} (not plain ViewModel)?
 *   AndroidViewModel gives us a long-lived {@link Application} context,
 *   which we need both to construct the Repository (Room needs a Context)
 *   and to call {@code NetworkUtils.isOnline()}. We can't safely store an
 *   Activity reference in a ViewModel — it would leak across rotations —
 *   but the Application context is safe.
 *
 * Shape: one {@code LiveData<UiState<List<CategoryDto>>>} exposed to the
 * Fragment. Everything funnels into that single piece of state. The
 * Fragment observes it and renders.
 *
 * Lifecycle: a ViewModel survives configuration changes (e.g. rotation),
 * so the categories list is fetched once and remembered until the user
 * leaves the screen for real.
 */
public class BrowseViewModel extends AndroidViewModel {

    private final RecipeRepository repository;

    /**
     * The screen's single piece of state. {@link MutableLiveData} lets US
     * write to it; we hand out only the read-only {@link LiveData} via
     * {@link #getState()} so the Fragment can only observe, never mutate.
     */
    private final MutableLiveData<UiState<List<CategoryDto>>> state = new MutableLiveData<>();

    public BrowseViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
    }

    /** Read-only handle for the Fragment to {@code observe()}. */
    public LiveData<UiState<List<CategoryDto>>> getState() {
        return state;
    }

    /**
     * Called by the Fragment in {@code onViewCreated()}.
     *
     * Reasons we might want to (re-)fetch:
     *   - state is null: first time the screen is created.
     *   - last state was OFFLINE: maybe the user reconnected since.
     *   - last state was ERROR: maybe the server's back.
     *
     * If the previous load succeeded, we don't refetch — survival across
     * rotation means the user already has the data.
     */
    public void loadCategoriesIfNeeded() {
        if (state.getValue() == null
                || state.getValue().getStatus() == UiState.Status.OFFLINE
                || state.getValue().getStatus() == UiState.Status.ERROR) {
            loadCategories();
        }
    }

    /**
     * Fetch the categories list. Wired to the Retry button too — the
     * StateRenderer in the Fragment forwards retry clicks here.
     */
    public void loadCategories() {
        // STEP 1: offline check first, so we never even start a request
        //         we already know will fail.
        if (!NetworkUtils.isOnline(getApplication())) {
            state.setValue(UiState.offline());
            return;
        }

        // STEP 2: publish LOADING so the Fragment shows the spinner.
        state.setValue(UiState.loading());

        // STEP 3: ask the Repository for the data.
        repository.getCategories(new RepositoryCallback<List<CategoryDto>>() {
            @Override
            public void onSuccess(List<CategoryDto> data) {
                // EMPTY and SUCCESS are deliberately different states —
                // see EXPLANATION.md §5 on why.
                if (data.isEmpty()) {
                    state.setValue(UiState.empty());
                } else {
                    state.setValue(UiState.success(data));
                }
            }

            @Override
            public void onError(String message) {
                // We don't distinguish "server" from "network" in the UI
                // for this screen — both become a generic error message.
                state.setValue(UiState.error(message));
            }
        });
    }
}
