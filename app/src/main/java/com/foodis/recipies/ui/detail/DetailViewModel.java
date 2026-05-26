package com.foodis.recipies.ui.detail;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.foodis.recipies.data.model.MealDetailsDto;
import com.foodis.recipies.data.repository.RecipeRepository;
import com.foodis.recipies.data.repository.RepositoryCallback;
import com.foodis.recipies.utils.NetworkUtils;
import com.foodis.recipies.utils.UiState;

import java.util.List;

// viewmodel for the detail screen. two separate livedata streams:
// 1. state — the recipe load (loading / success / error / offline)
// 2. favorite — whether this recipe is currently saved in room
// keeping them separate means the favourite button works even offline because
// it reads from local room, not the api.
public class DetailViewModel extends AndroidViewModel {

    private final RecipeRepository repository;
    private final MutableLiveData<UiState<MealDetailsDto>> state = new MutableLiveData<>();
    private final MutableLiveData<Boolean> favorite = new MutableLiveData<>();

    // set on successful load, used by toggleFavorite and share
    private String mealId;
    private MealDetailsDto currentMeal;

    public DetailViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
    }

    public LiveData<UiState<MealDetailsDto>> getState() {
        return state;
    }

    public LiveData<Boolean> getFavorite() {
        return favorite;
    }

    // used by the share button — fragment needs the full meal to build the share text
    public MealDetailsDto getCurrentMeal() {
        return currentMeal;
    }

    // called by fragment once it knows the meal id.
    // always refreshes the favourite flag, but only fires the recipe load on first call.
    public void start(String mealId) {
        this.mealId = mealId;
        refreshFavorite();
        if (state.getValue() == null) {
            load();
        }
    }

    // loads (or reloads on retry) the full recipe from themealdb
    public void load() {
        if (!NetworkUtils.isOnline(getApplication())) {
            state.setValue(UiState.offline());
            return;
        }
        state.setValue(UiState.loading());
        repository.getMealDetails(mealId, new RepositoryCallback<MealDetailsDto>() {
            @Override
            public void onSuccess(MealDetailsDto data) {
                // cache the meal so toggleFavorite() and share can reach it without re-fetching
                currentMeal = data;
                state.setValue(UiState.success(data));
            }

            @Override
            public void onError(String message) {
                state.setValue(UiState.error(message));
            }
        });
    }

    // check room to see if this meal is already saved as a favourite.
    // repository runs the query on disk thread and posts result back to main thread.
    private void refreshFavorite() {
        repository.isFavorite(mealId, new RepositoryCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                favorite.setValue(data);
            }

            @Override
            public void onError(String message) {
                // count(*) really shouldn't fail but if it does, default to "not a favourite"
                // so the user can still see the save button
                favorite.setValue(false);
            }
        });
    }

    // optimistically update the livedata on main thread so the button flips instantly,
    // and send the actual room write to the background executor inside the repository.
    // the currentMeal null check is defensive — in practice the button is only visible
    // when state == SUCCESS so currentMeal is always set at that point.
    public void toggleFavorite() {
        boolean isFav = favorite.getValue() != null && favorite.getValue();
        if (isFav) {
            repository.deleteFavoriteById(mealId);
            favorite.setValue(false);
        } else if (currentMeal != null) {
            repository.insertFavorite(RecipeRepository.toFavorite(currentMeal));
            favorite.setValue(true);
        }
    }

    // save the current recipe to the plan for each selected date.
    // the repository executor is single-threaded so writes run in order — no explicit transaction needed.
    public void addToPlan(List<Long> dates, int servings) {
        if (currentMeal == null || dates == null || dates.isEmpty()) {
            return;
        }
        for (Long dateMillis : dates) {
            repository.insertPlannedMeal(
                    currentMeal.getIdMeal(),
                    currentMeal.getStrMeal(),
                    currentMeal.getStrMealThumb(),
                    dateMillis,
                    servings);
        }
    }
}
