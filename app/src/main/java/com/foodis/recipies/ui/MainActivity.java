package com.foodis.recipies.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.foodis.recipies.R;
import com.foodis.recipies.databinding.ActivityMainBinding;
import com.foodis.recipies.ui.browse.BrowseFragment;
import com.foodis.recipies.ui.detail.DetailFragment;
import com.foodis.recipies.ui.favourites.FavouritesFragment;
import com.foodis.recipies.ui.meals.MealsFragment;
import com.foodis.recipies.ui.meals.MealsViewModel;

/**
 * Single-Activity host. Bottom navigation swaps the two root destinations
 * (Browse, Favourites); Meals and Detail are pushed onto the back stack.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (savedInstanceState == null) {
            switchRoot(new BrowseFragment());
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_browse) {
                switchRoot(new BrowseFragment());
                return true;
            } else if (id == R.id.nav_favourites) {
                switchRoot(new FavouritesFragment());
                return true;
            }
            return false;
        });
    }

    /** Replaces the current root, clearing any Meals/Detail back stack. */
    private void switchRoot(Fragment fragment) {
        getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.nav_host_container, fragment)
                .commit();
    }

    /** Opens the meals-by-category or search-results screen. */
    public void openMeals(MealsViewModel.Mode mode, String argument, String title) {
        navigateForward(MealsFragment.newInstance(mode, argument, title));
    }

    /** Opens the recipe detail screen for a meal id. */
    public void openDetail(String mealId) {
        navigateForward(DetailFragment.newInstance(mealId));
    }

    private void navigateForward(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.nav_host_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}
