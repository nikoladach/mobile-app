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

public class BrowseViewModel extends AndroidViewModel {

    private final RecipeRepository repository;
    private final MutableLiveData<UiState<List<CategoryDto>>> state = new MutableLiveData<>();

    public BrowseViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
    }

    public LiveData<UiState<List<CategoryDto>>> getState() {
        return state;
    }

    /** Loads categories once; call from the fragment when it first appears. */
    public void loadCategoriesIfNeeded() {
        if (state.getValue() == null
                || state.getValue().getStatus() == UiState.Status.OFFLINE
                || state.getValue().getStatus() == UiState.Status.ERROR) {
            loadCategories();
        }
    }

    public void loadCategories() {
        if (!NetworkUtils.isOnline(getApplication())) {
            state.setValue(UiState.offline());
            return;
        }
        state.setValue(UiState.loading());
        repository.getCategories(new RepositoryCallback<List<CategoryDto>>() {
            @Override
            public void onSuccess(List<CategoryDto> data) {
                if (data.isEmpty()) {
                    state.setValue(UiState.empty());
                } else {
                    state.setValue(UiState.success(data));
                }
            }

            @Override
            public void onError(String message) {
                state.setValue(UiState.error(message));
            }
        });
    }
}
