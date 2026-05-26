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

// viewmodel for the browse screen. uses AndroidViewModel because we need application
// context to build the repository and to check network status — can't store an activity
// reference here since it'd leak across rotations.
// one piece of state: livedata<uistate<list<categorydto>>> the fragment observes.
// categories are fetched once and cached across rotation.
public class BrowseViewModel extends AndroidViewModel {

    private final RecipeRepository repository;

    // mutablelivedata internally, exposed as read-only livedata to the fragment
    private final MutableLiveData<UiState<List<CategoryDto>>> state = new MutableLiveData<>();

    public BrowseViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
    }

    // read-only handle for the fragment to observe()
    public LiveData<UiState<List<CategoryDto>>> getState() {
        return state;
    }

    // only fetch if we dont already have data or if the last attempt failed.
    // prevents re-fetching after rotation when the data is already there.
    public void loadCategoriesIfNeeded() {
        if (state.getValue() == null
                || state.getValue().getStatus() == UiState.Status.OFFLINE
                || state.getValue().getStatus() == UiState.Status.ERROR) {
            loadCategories();
        }
    }

    // fetch (or retry) the category list. also wired to the retry button.
    public void loadCategories() {
        // offline check first — skip the request entirely if we know it'll fail
        if (!NetworkUtils.isOnline(getApplication())) {
            state.setValue(UiState.offline());
            return;
        }

        // show spinner
        state.setValue(UiState.loading());

        repository.getCategories(new RepositoryCallback<List<CategoryDto>>() {
            @Override
            public void onSuccess(List<CategoryDto> data) {
                // empty and success are different states — empty result is not the same as an error
                if (data.isEmpty()) {
                    state.setValue(UiState.empty());
                } else {
                    state.setValue(UiState.success(data));
                }
            }

            @Override
            public void onError(String message) {
                // server or network error — both map to generic error message on this screen
                state.setValue(UiState.error(message));
            }
        });
    }
}
