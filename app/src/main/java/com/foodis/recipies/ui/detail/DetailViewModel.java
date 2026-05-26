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

/**
 * ViewModel for the Recipe Detail screen.
 *
 * Two independent {@link LiveData} streams feed the Fragment:
 *
 *   1. {@code state} — {@code UiState<MealDetailsDto>} representing the
 *      recipe load (Loading / Success / Error / Offline). The Fragment
 *      renders the full screen from this.
 *
 *   2. {@code favorite} — {@code Boolean} representing whether this
 *      recipe is currently saved as a favourite in Room. The Fragment
 *      uses this to flip the FAB between "Save" and "Remove" mode.
 *
 * Separating them is intentional: the favourite state has nothing to do
 * with whether the recipe data finished loading. If a recipe is already
 * in our local Room store and the user opens it offline, the favourite
 * stream still flips correctly even though the recipe stream is in the
 * Offline state.
 *
 * We also hold a plain reference to the currently-loaded
 * {@link MealDetailsDto} so that {@link #toggleFavorite()} can build a
 * {@link com.foodis.recipies.data.db.FavoriteRecipeEntity} from it on
 * save, and so the Fragment can read it back for the Share intent.
 */
public class DetailViewModel extends AndroidViewModel {

    private final RecipeRepository repository;
    private final MutableLiveData<UiState<MealDetailsDto>> state = new MutableLiveData<>();
    private final MutableLiveData<Boolean> favorite = new MutableLiveData<>();

    private String mealId;
    private MealDetailsDto currentMeal;  // populated on successful load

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

    /** Used by the Share button — the Fragment needs the full meal to
     *  build the share text. */
    public MealDetailsDto getCurrentMeal() {
        return currentMeal;
    }

    /**
     * Called by the Fragment once it knows which meal id to load.
     *
     *   - Always refresh the favourite flag, because we might be opening
     *     a recipe that the user saved earlier.
     *   - Only fire the recipe load on first start (state == null);
     *     subsequent calls (e.g. after rotation) reuse the cached state.
     */
    public void start(String mealId) {
        this.mealId = mealId;
        refreshFavorite();
        if (state.getValue() == null) {
            load();
        }
    }

    /** Loads (or reloads, after a Retry) the full recipe from TheMealDB. */
    public void load() {
        if (!NetworkUtils.isOnline(getApplication())) {
            state.setValue(UiState.offline());
            return;
        }
        state.setValue(UiState.loading());
        repository.getMealDetails(mealId, new RepositoryCallback<MealDetailsDto>() {
            @Override
            public void onSuccess(MealDetailsDto data) {
                // Stash the loaded meal so toggleFavorite() and Share can
                // reach it later — neither needs to re-fetch.
                currentMeal = data;
                state.setValue(UiState.success(data));
            }

            @Override
            public void onError(String message) {
                state.setValue(UiState.error(message));
            }
        });
    }

    /**
     * Looks up "is this meal id saved as a favourite?" in Room.
     * Repository.isFavorite runs the SELECT on the disk Executor and
     * posts the result back to the main thread — so it's safe to
     * setValue() on the LiveData here.
     */
    private void refreshFavorite() {
        repository.isFavorite(mealId, new RepositoryCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                favorite.setValue(data);
            }

            @Override
            public void onError(String message) {
                // No real way for a COUNT(*) to fail — but if it ever
                // did, assume "not a favourite" so the user can still
                // see the Save button.
                favorite.setValue(false);
            }
        });
    }

    /**
     * Save → Remove, or Remove → Save, depending on the current state.
     *
     * We OPTIMISTICALLY update {@code favorite} on the main thread (so
     * the FAB icon/label flip instantly) and submit the actual Room
     * write to the background ExecutorService inside the Repository.
     *
     * If currentMeal is null AND the recipe isn't a favourite yet, we
     * can't build an entity, so we do nothing. In practice this never
     * fires because the FAB is only visible when state == SUCCESS, and
     * SUCCESS always sets currentMeal.
     */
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

    /**
     * Adds the currently-loaded recipe to the meal plan for EACH date
     * in {@code dates}. Same servings count applied to all of them.
     *
     * The Repository submits each insert to the ExecutorService
     * independently. Because the executor is single-threaded, the
     * writes run sequentially in a predictable order — no need for an
     * explicit transaction.
     *
     * Same defensive null-check as {@link #toggleFavorite()}: the
     * trigger button is only visible when state == SUCCESS so
     * currentMeal is always non-null in practice.
     *
     * @param dates    list of calendar dates as midnight-UTC millis
     * @param servings portions per date (always >= 1, enforced by the
     *                 dialog)
     */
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
