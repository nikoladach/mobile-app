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
import com.foodis.recipies.ui.planner.AddMealFragment;
import com.foodis.recipies.ui.planner.AddMealMealsFragment;
import com.foodis.recipies.ui.planner.PlannerFragment;

// the one and only activity — whole app runs inside this single host.
// three jobs: host the fragment container, drive the bottom nav,
// and expose helper methods that fragments use to navigate forward.
public class MainActivity extends AppCompatActivity {

    // named backstack entry for the add-meal flow. popping this inclusive removes the whole
    // flow (AddMealFragment + any AddMealMealsFragment on top) in one shot.
    private static final String ADD_MEAL_BACKSTACK = "add_meal_flow";

    // view binding gives typed access to views without findViewByid
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // inflate layout and set as content view
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // only add the fragment on first creation — after rotation the fragment manager
        // restores it from savedInstanceState automatically
        if (savedInstanceState == null) {
            switchRoot(new BrowseFragment());
        }

        // bottom nav taps swap between the top-level tabs
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_browse) {
                switchRoot(new BrowseFragment());
                return true;
            } else if (id == R.id.nav_planner) {
                switchRoot(new PlannerFragment());
                return true;
            } else if (id == R.id.nav_favourites) {
                switchRoot(new FavouritesFragment());
                return true;
            }
            return false;
        });
    }

    // swap to a new root fragment and clear any screens already on the back stack.
    // tapping a tab should always land at the top of that tab, not drop you back into
    // whatever you were looking at three screens deep before.
    private void switchRoot(Fragment fragment) {
        getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.nav_host_container, fragment)
                .commit();
    }

    // push the meals screen — can be a category list or search results
    public void openMeals(MealsViewModel.Mode mode, String argument, String title) {
        navigateForward(MealsFragment.newInstance(mode, argument, title));
    }

    // push the recipe detail screen
    public void openDetail(String mealId) {
        navigateForward(DetailFragment.newInstance(mealId));
    }

    // push the add-meal entry screen from the planner fab. uses a named backstack entry
    // so the whole planning flow can be popped at once via popToPlanner().
    public void openAddMeal(long dateMillis) {
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.nav_host_container, AddMealFragment.newInstance(dateMillis))
                .addToBackStack(ADD_MEAL_BACKSTACK)
                .commit();
    }

    // second step in the add-meal flow — the meal grid screen
    public void openAddMealMeals(long dateMillis,
                                 com.foodis.recipies.ui.meals.MealsViewModel.Mode mode,
                                 String argument,
                                 String title) {
        navigateForward(AddMealMealsFragment.newInstance(dateMillis, mode, argument, title));
    }

    // pop the entire add-meal flow off the backstack, jumping straight back to the planner
    public void popToPlanner() {
        getSupportFragmentManager().popBackStack(
                ADD_MEAL_BACKSTACK, FragmentManager.POP_BACK_STACK_INCLUSIVE);
    }

    // push a fragment onto the back stack so the system back button pops back to previous screen
    private void navigateForward(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)  // small perf optimisation for the fragment manager
                .replace(R.id.nav_host_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}
