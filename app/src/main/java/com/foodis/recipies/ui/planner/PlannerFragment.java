package com.foodis.recipies.ui.planner;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.foodis.recipies.R;
import com.foodis.recipies.databinding.FragmentPlannerBinding;
import com.foodis.recipies.ui.MainActivity;
import com.foodis.recipies.utils.DateUtil;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.snackbar.Snackbar;

/**
 * Meal Planner screen — single-day view over real calendar dates.
 *
 * Date navigation is exactly the same UX as before, but the underlying
 * model is now a {@code long} (midnight-UTC millis) instead of an
 * abstract day of week:
 *
 *   1. {@code <} arrow → previous calendar day. Crosses month/year
 *      boundaries naturally because we just subtract a day.
 *   2. {@code >} arrow → next calendar day.
 *   3. Tap the date label → opens a full {@link MaterialDatePicker} so
 *      the user can jump to any date in any month/year (this is what
 *      satisfies "pick any week of the month and any month of the
 *      year").
 *
 * Selected date is held in {@link PlannerViewModel} as midnight-UTC
 * millis, surviving rotation.
 *
 * The "+" FAB navigates to the add-meal flow with that date carried
 * along as a Bundle arg.
 */
public class PlannerFragment extends Fragment {

    /** Tag used when showing MaterialDatePicker via FragmentManager. */
    private static final String DATE_PICKER_TAG = "planner_date_picker";

    private FragmentPlannerBinding binding;
    private PlannerViewModel viewModel;
    private PlannerAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPlannerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(PlannerViewModel.class);

        // ----- RecyclerView ----- //
        adapter = new PlannerAdapter(
                // Tap a card → re-open the recipe in DetailFragment.
                meal -> ((MainActivity) requireActivity()).openDetail(meal.getMealId()),
                // Tap remove icon → delete + confirm via Snackbar.
                meal -> {
                    viewModel.removePlannedMeal(meal.getId());
                    Snackbar.make(binding.getRoot(),
                            R.string.removed_from_plan, Snackbar.LENGTH_SHORT).show();
                });
        binding.recyclerPlanner.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerPlanner.setAdapter(adapter);

        // ----- Date navigator ----- //
        binding.buttonPrevDay.setOnClickListener(v -> viewModel.previousDay());
        binding.buttonNextDay.setOnClickListener(v -> viewModel.nextDay());
        // Tap the day/date column → open MaterialDatePicker.
        binding.layoutSelectedDate.setOnClickListener(v -> showDatePicker());

        // ----- FAB ----- //
        binding.fabAddMeal.setOnClickListener(v -> {
            Long date = viewModel.getSelectedDate().getValue();
            long millis = date == null ? DateUtil.todayUtcMillis() : date;
            ((MainActivity) requireActivity()).openAddMeal(millis);
        });

        // ----- Observers ----- //
        viewModel.getSelectedDate().observe(getViewLifecycleOwner(), this::renderSelectedDate);
        viewModel.getMealsForSelectedDate().observe(getViewLifecycleOwner(), meals -> {
            adapter.submitList(meals);
            updateEmptyStates();
        });
        viewModel.getHasAnyMeals().observe(getViewLifecycleOwner(), any -> updateEmptyStates());
    }

    /** Refresh the day name + date subtitle + per-day empty-state copy. */
    private void renderSelectedDate(long millis) {
        binding.textSelectedDay.setText(DateUtil.formatDayName(millis));
        binding.textSelectedDate.setText(DateUtil.formatLongDate(millis));
        binding.textEmptyDay.setText(getString(
                R.string.planner_empty_day, DateUtil.formatShortDate(millis)));
    }

    /**
     * Decides which view to show in the content area: the meal list,
     * the per-date empty state, or the whole-planner empty state.
     */
    private void updateEmptyStates() {
        boolean planHasMeals = Boolean.TRUE.equals(viewModel.getHasAnyMeals().getValue());
        boolean dateHasMeals = viewModel.getMealsForSelectedDate().getValue() != null
                && !viewModel.getMealsForSelectedDate().getValue().isEmpty();

        if (!planHasMeals) {
            // Nothing planned anywhere → big friendly empty state.
            binding.recyclerPlanner.setVisibility(View.GONE);
            binding.emptyStateDay.setVisibility(View.GONE);
            binding.emptyStateAll.setVisibility(View.VISIBLE);
        } else if (!dateHasMeals) {
            // Plan has meals but not for THIS date → smaller per-date hint.
            binding.recyclerPlanner.setVisibility(View.GONE);
            binding.emptyStateDay.setVisibility(View.VISIBLE);
            binding.emptyStateAll.setVisibility(View.GONE);
        } else {
            // Normal: show the list.
            binding.recyclerPlanner.setVisibility(View.VISIBLE);
            binding.emptyStateDay.setVisibility(View.GONE);
            binding.emptyStateAll.setVisibility(View.GONE);
        }
    }

    /**
     * Opens MaterialDatePicker so the user can jump to ANY date in any
     * month/year. Selection comes back as midnight-UTC millis, exactly
     * the format the ViewModel and Room expect.
     */
    private void showDatePicker() {
        Long current = viewModel.getSelectedDate().getValue();
        long initialSelection = current != null ? current : DateUtil.todayUtcMillis();

        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.planner_pick_date_title)
                .setSelection(initialSelection)
                .build();

        picker.addOnPositiveButtonClickListener(viewModel::setSelectedDate);
        // No need to handle dismiss/cancel — silently doing nothing is fine.

        picker.show(getChildFragmentManager(), DATE_PICKER_TAG);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding.recyclerPlanner.setAdapter(null);
        binding = null;
    }
}
