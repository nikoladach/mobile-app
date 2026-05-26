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

// viewmodel for the meals screen — handles two different flows:
// 1. show meals in a specific category (CATEGORY mode)
// 2. show search results (SEARCH mode)
// both produce list<mealdto> and render the same grid ui, so one viewmodel + one
// fragment covers both without duplicating navigation or state-handling code.
public class MealsViewModel extends AndroidViewModel {

    // which type of meals list we're showing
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

    // init from the fragment. stores mode + argument, then fires the load only on first
    // call — guards against re-fetching after rotation when data is already there.
    public void start(Mode mode, String argument) {
        this.mode = mode;
        this.argument = argument;
        if (state.getValue() == null) {
            load();
        }
    }

    // loads or retries. works for both modes — routing happens based on the mode field.
    public void load() {
        // always check offline first
        if (!NetworkUtils.isOnline(getApplication())) {
            state.setValue(UiState.offline());
            return;
        }
        state.setValue(UiState.loading());

        // build callback once, reused for both branches below
        RepositoryCallback<List<MealDto>> callback = new RepositoryCallback<List<MealDto>>() {
            @Override
            public void onSuccess(List<MealDto> data) {
                // empty is distinct from error — server responded fine but had nothing to return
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
        };

        if (mode == Mode.SEARCH) {
            repository.searchMeals(argument, callback);
        } else {
            repository.getMealsByCategory(argument, callback);
        }
    }
}
