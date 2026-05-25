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

/** Backs the meals-by-category screen and the search-results screen. */
public class MealsViewModel extends AndroidViewModel {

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

    public void start(Mode mode, String argument) {
        this.mode = mode;
        this.argument = argument;
        if (state.getValue() == null) {
            load();
        }
    }

    public void load() {
        if (!NetworkUtils.isOnline(getApplication())) {
            state.setValue(UiState.offline());
            return;
        }
        state.setValue(UiState.loading());
        RepositoryCallback<List<MealDto>> callback = new RepositoryCallback<List<MealDto>>() {
            @Override
            public void onSuccess(List<MealDto> data) {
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
