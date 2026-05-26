package com.foodis.recipies.ui.meals;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.foodis.recipies.data.model.MealDto;
import com.foodis.recipies.data.repository.RecipeRepository;
import com.foodis.recipies.data.repository.RepositoryCallback;
import com.foodis.recipies.utils.NetworkUtils;
import com.foodis.recipies.utils.UiState;

import java.util.List;

/**
 * ViewModel for the Meals screen — used in TWO different flows:
 *
 *   1. "Show me the meals in the Beef category" (CATEGORY mode).
 *   2. "Show me the results of searching for 'chicken'" (SEARCH mode).
 *
 * Both flows produce the same kind of data (a {@code List<MealDto>}) and
 * render with the same UI (a grid of meal cards). Sharing one
 * ViewModel + one Fragment avoids duplicating navigation, layout and
 * state-handling code.
 *
 * The {@link Mode} enum distinguishes them. The {@code argument} field
 * carries either the category name OR the search query, depending on
 * mode.
 */
public class MealsViewModel extends AndroidViewModel {

    /** What kind of meals list we're showing. */
    public enum Mode {CATEGORY, SEARCH}

    private final RecipeRepository repository;
    private final MutableLiveData<UiState<List<MealDto>>> state = new MutableLiveData<>();

    private Mode mode;
    private String argument;

    public MealsViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
    }

    public LiveData<UiState<List<MealDto>>> getState() {
        return state;
    }

    /**
     * One-shot init from the Fragment. Stores mode + argument, then fires
     * the initial load (only if we don't already have data — guards
     * against re-fetching after a rotation).
     */
    public void start(Mode mode, String argument) {
        this.mode = mode;
        this.argument = argument;
        if (state.getValue() == null) {
            load();
        }
    }

    /**
     * The single entry point for both loads and retries. Builds a
     * RepositoryCallback that's identical for both modes and routes the
     * actual call based on {@link #mode}.
     */
    public void load() {
        // Always offline-check FIRST, regardless of mode.
        if (!NetworkUtils.isOnline(getApplication())) {
            state.setValue(UiState.offline());
            return;
        }
        state.setValue(UiState.loading());

        // Build once, reuse for both branches below.
        RepositoryCallback<List<MealDto>> callback = new RepositoryCallback<List<MealDto>>() {
            @Override
            public void onSuccess(List<MealDto> data) {
                if (data.isEmpty()) {
                    // EMPTY is distinct from ERROR — see EXPLANATION.md §5.
                    state.setValue(UiState.empty());
                } else {
                    state.setValue(UiState.success(data));
                }
            }

            @Override
            public void onError(String message) {
                state.setValue(UiState.error(message));
            }
        };

        if (mode == Mode.SEARCH) {
            repository.searchMeals(argument, callback);
        } else {
            repository.getMealsByCategory(argument, callback);
        }
    }
}
