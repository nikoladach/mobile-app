package com.foodis.recipies.ui.favourites;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.foodis.recipies.data.db.FavoriteRecipeEntity;
import com.foodis.recipies.data.repository.RecipeRepository;

import java.util.List;

/**
 * ViewModel for the Favourites screen.
 *
 * The simplest ViewModel in the app — it has no UiState wrapper, no
 * network logic, and no loading/offline states. Why?
 *
 *   - The data source is purely local (Room).
 *   - Room exposes the query as a {@link LiveData}, so it's already
 *     reactive: any insert or delete elsewhere in the app pushes a new
 *     list to subscribers automatically.
 *   - "Empty" is decided in the Fragment by checking whether the list
 *     has any items, so we don't need an EMPTY state in the ViewModel.
 *
 * The favourites list works offline by design — see EXPLANATION.md §1
 * and §6.
 */
public class FavouritesViewModel extends AndroidViewModel {

    private final RecipeRepository repository;
    private final LiveData<List<FavoriteRecipeEntity>> favorites;

    public FavouritesViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
        // Grab the reactive LiveData once — Room handles updates for us.
        this.favorites = repository.getFavorites();
    }

    /** The live list of saved recipes. Updates whenever Room changes. */
    public LiveData<List<FavoriteRecipeEntity>> getFavorites() {
        return favorites;
    }

    /**
     * Delete a favourite by id. The Repository forwards this to the
     * background ExecutorService — the LiveData above will then push
     * the updated list automatically.
     */
    public void removeFavorite(String mealId) {
        repository.deleteFavoriteById(mealId);
    }
}
