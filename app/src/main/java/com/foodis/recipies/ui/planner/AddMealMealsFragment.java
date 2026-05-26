package com.foodis.recipies.ui.planner;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.foodis.recipies.R;
import com.foodis.recipies.data.model.MealDto;
import com.foodis.recipies.data.repository.RecipeRepository;
import com.foodis.recipies.databinding.FragmentAddMealMealsBinding;
import com.foodis.recipies.ui.MainActivity;
import com.foodis.recipies.ui.meals.MealAdapter;
import com.foodis.recipies.ui.meals.MealsViewModel;
import com.foodis.recipies.utils.Constants;
import com.foodis.recipies.utils.DateUtil;
import com.foodis.recipies.utils.SettingsUtils;
import com.foodis.recipies.utils.StateRenderer;
import com.foodis.recipies.utils.UiState;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Second step of the "plan from Browse" flow reached via the Planner
 * "+" FAB.
 *
 * Same meal grid as {@code MealsFragment} (by category or by search),
 * but tapping a meal opens
 * {@link MultiDateDialog} with the Planner's currently-viewed date
 * pre-selected. The user can:
 *
 *   - confirm immediately to add the meal just for that date,
 *   - tap "+ Add date" to plan the same meal for additional dates,
 *   - remove the pre-selected date and replace it with something else.
 *
 * On confirm we save one planned-meal row per selected date, then call
 * {@link MainActivity#popToPlanner()} which pops the whole add-meal
 * flow off the back stack in one shot.
 *
 * Reuses {@link MealsViewModel} as the data source; each Fragment gets
 * its own ViewModel instance so there's no state leakage with the
 * regular Browse → Meals flow.
 *
 * Bundle args (set via {@link #newInstance}):
 *   - {@link Constants#ARG_DATE_MILLIS} — long, midnight-UTC. The date
 *     the user was viewing on the Planner when they tapped "+".
 *   - {@link Constants#ARG_MODE}        — "CATEGORY" or "SEARCH".
 *   - {@link Constants#ARG_CATEGORY}    — category name OR search query.
 *   - {@link Constants#ARG_TITLE}       — toolbar title.
 */
public class AddMealMealsFragment extends Fragment {

    private FragmentAddMealMealsBinding binding;
    private MealsViewModel viewModel;
    private MealAdapter adapter;
    private StateRenderer stateRenderer;

    private long dateMillis;
    /** Direct repo handle, used only for the one-shot addToPlan writes. */
    private RecipeRepository repository;

    public static AddMealMealsFragment newInstance(long dateMillis,
                                                   MealsViewModel.Mode mode,
                                                   String argument,
                                                   String title) {
        AddMealMealsFragment fragment = new AddMealMealsFragment();
        Bundle args = new Bundle();
        args.putLong(Constants.ARG_DATE_MILLIS, dateMillis);
        args.putString(Constants.ARG_MODE, mode.name());
        args.putString(Constants.ARG_CATEGORY, argument);
        args.putString(Constants.ARG_TITLE, title);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAddMealMealsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = requireArguments();
        dateMillis = args.getLong(Constants.ARG_DATE_MILLIS, DateUtil.todayUtcMillis());
        MealsViewModel.Mode mode = MealsViewModel.Mode.valueOf(args.getString(Constants.ARG_MODE));
        String argument = args.getString(Constants.ARG_CATEGORY);
        String title = args.getString(Constants.ARG_TITLE);

        binding.toolbar.setTitle(title);
        binding.toolbar.setNavigationOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        repository = new RecipeRepository(requireContext());

        viewModel = new ViewModelProvider(this).get(MealsViewModel.class);
        stateRenderer = new StateRenderer(binding.stateView, binding.recyclerMeals);

        adapter = new MealAdapter(this::showAddToPlanDialog);
        binding.recyclerMeals.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.recyclerMeals.setHasFixedSize(true);
        binding.recyclerMeals.setAdapter(adapter);

        stateRenderer.setRetryListener(v -> viewModel.load());
        stateRenderer.setSettingsListener(v -> SettingsUtils.openWifiSettings(requireContext()));

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
        viewModel.start(mode, argument);
    }

    /**
     * Opens the shared multi-date dialog with the Planner's date
     * pre-selected. On confirm we save one row per chosen date and
     * pop back to the Planner.
     */
    private void showAddToPlanDialog(MealDto meal) {
        MultiDateDialog.show(this, dateMillis, (dates, servings) -> {
            for (Long date : dates) {
                repository.insertPlannedMeal(
                        meal.getIdMeal(),
                        meal.getStrMeal(),
                        meal.getStrMealThumb(),
                        date,
                        servings);
            }
            // Snackbar anchored to the Activity root so it survives the
            // back-stack pop that immediately follows.
            String msg = getResources().getQuantityString(
                    R.plurals.added_to_plan_count, dates.size(), dates.size());
            Snackbar.make(
                    requireActivity().findViewById(android.R.id.content),
                    msg, Snackbar.LENGTH_SHORT).show();
            ((MainActivity) requireActivity()).popToPlanner();
        });
    }

    /** Standard UiState switch. */
    private void render(UiState<List<MealDto>> state) {
        switch (state.getStatus()) {
            case LOADING:
                stateRenderer.showLoading();
                break;
            case SUCCESS:
                adapter.submitList(state.getData());
                stateRenderer.showContent();
                break;
            case EMPTY:
                stateRenderer.showEmpty(getString(R.string.empty_results));
                break;
            case OFFLINE:
                stateRenderer.showOffline(getString(R.string.offline_body));
                break;
            case ERROR:
                stateRenderer.showError(getString(R.string.error_generic));
                break;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding.recyclerMeals.setAdapter(null);
        binding = null;
    }
}
