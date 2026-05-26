package com.foodis.recipies.ui.favourites;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.foodis.recipies.data.db.FavoriteRecipeEntity;
import com.foodis.recipies.data.repository.RecipeRepository;

import java.util.List;

// simplest viewmodel in the app — no network, no uistate wrapper.
// just a pass-through to the room livedata. any insert or delete anywhere in the app
// automaticaly pushes an updated list to anyone observing this.
public class FavouritesViewModel extends AndroidViewModel {

    private final RecipeRepository repository;
    private final LiveData<List<FavoriteRecipeEntity>> favorites;

    public FavouritesViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
        // grab the reactive livedata once — room handles updates from here on
        this.favorites = repository.getFavorites();
    }

    // live list of saved recipes. updates whenever room changes.
    public LiveData<List<FavoriteRecipeEntity>> getFavorites() {
        return favorites;
    }

    // delete by id — repository sends it to the background executor,
    // then room pushes the updated list through the livedata above automatically.
    public void removeFavorite(String mealId) {
        repository.deleteFavoriteById(mealId);
    }
}
