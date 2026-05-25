package com.foodis.recipies.ui.favourites;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.foodis.recipies.data.db.FavoriteRecipeEntity;
import com.foodis.recipies.data.repository.RecipeRepository;

import java.util.List;

public class FavouritesViewModel extends AndroidViewModel {

    private final RecipeRepository repository;
    private final LiveData<List<FavoriteRecipeEntity>> favorites;

    public FavouritesViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
        this.favorites = repository.getFavorites();
    }

    /** Reactive favourites list straight from Room; works offline. */
    public LiveData<List<FavoriteRecipeEntity>> getFavorites() {
        return favorites;
    }

    public void removeFavorite(String mealId) {
        repository.deleteFavoriteById(mealId);
    }
}
