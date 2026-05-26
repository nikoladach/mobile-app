package com.foodis.recipies.ui.planner;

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
 * ViewModel for {@link AddMealFragment} — the "browse for planning"
 * entry point.
 *
 * Shape mirrors {@code BrowseViewModel} almost exactly: it fetches the
 * meal categories from TheMealDB and exposes them as a {@link UiState}
 * for the Fragment to render. We don't share BrowseViewModel itself
 * because the planning flow needs its own state lifecycle (a separate
 * Retry button, a separate load history) — but the logic is identical.
 *
 * The Fragment also has a search bar; when the user submits a query
 * the navigation jumps to {@link AddMealMealsFragment} so the actual
 * search results don't live here.
 */
public class AddMealViewModel extends AndroidViewModel {

    private final RecipeRepository repository;
    private final MutableLiveData<UiState<List<CategoryDto>>> state = new MutableLiveData<>();

    public AddMealViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
    }

    public LiveData<UiState<List<CategoryDto>>> getState() {
        return state;
    }

    /**
     * First-load helper. Fetches categories only if we don't already
     * have them (or if the previous attempt failed). Lets us re-enter
     * the screen via the back stack without redoing the request.
     */
    public void loadCategoriesIfNeeded() {
        if (state.getValue() == null
                || state.getValue().getStatus() == UiState.Status.OFFLINE
                || state.getValue().getStatus() == UiState.Status.ERROR) {
            loadCategories();
        }
    }

    /** Fetch (or re-fetch on Retry) the categories list. */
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
