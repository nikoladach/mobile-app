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

// meal planner screen — single-day view over real calendar dates.
// three ways to navigate dates: < and > arrows for prev/next day,
// tap the date label to jump anywhere via MaterialDatePicker.
// the + fab opens the add-meal flow with the currently viewed date carried along.
// selected date lives in the viewmodel as midnight-utc millis, surviving rotation.
public class PlannerFragment extends Fragment {

    // tag for the materialdatepicker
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

        // ----- recyclerview -----
        adapter = new PlannerAdapter(
                // tap card → re-open the recipe in DetailFragment
                meal -> ((MainActivity) requireActivity()).openDetail(meal.getMealId()),
                // tap remove icon → delete + confirm with snackbar
                meal -> {
                    viewModel.removePlannedMeal(meal.getId());
                    Snackbar.make(binding.getRoot(),
                            R.string.removed_from_plan, Snackbar.LENGTH_SHORT).show();
                });
        binding.recyclerPlanner.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerPlanner.setAdapter(adapter);

        // ----- date navigator -----
        binding.buttonPrevDay.setOnClickListener(v -> viewModel.previousDay());
        binding.buttonNextDay.setOnClickListener(v -> viewModel.nextDay());
        // tap the date label to jump to any date via full calendar picker
        binding.layoutSelectedDate.setOnClickListener(v -> showDatePicker());

        // ----- fab -----
        binding.fabAddMeal.setOnClickListener(v -> {
            Long date = viewModel.getSelectedDate().getValue();
            long millis = date == null ? DateUtil.todayUtcMillis() : date;
            ((MainActivity) requireActivity()).openAddMeal(millis);
        });

        // ----- observers -----
        viewModel.getSelectedDate().observe(getViewLifecycleOwner(), this::renderSelectedDate);
        viewModel.getMealsForSelectedDate().observe(getViewLifecycleOwner(), meals -> {
            adapter.submitList(meals);
            updateEmptyStates();
        });
        viewModel.getHasAnyMeals().observe(getViewLifecycleOwner(), any -> updateEmptyStates());
    }

    // update day name, full date subtitle, and the per-day empty state message
    private void renderSelectedDate(long millis) {
        binding.textSelectedDay.setText(DateUtil.formatDayName(millis));
        binding.textSelectedDate.setText(DateUtil.formatLongDate(millis));
        binding.textEmptyDay.setText(getString(
                R.string.planner_empty_day, DateUtil.formatShortDate(millis)));
    }

    // three cases: planner totally empty (big empty state), plan has meals but not today
    // (smaller per-day hint), or normal — show the list
    private void updateEmptyStates() {
        boolean planHasMeals = Boolean.TRUE.equals(viewModel.getHasAnyMeals().getValue());
        boolean dateHasMeals = viewModel.getMealsForSelectedDate().getValue() != null
                && !viewModel.getMealsForSelectedDate().getValue().isEmpty();

        if (!planHasMeals) {
            binding.recyclerPlanner.setVisibility(View.GONE);
            binding.emptyStateDay.setVisibility(View.GONE);
            binding.emptyStateAll.setVisibility(View.VISIBLE);
        } else if (!dateHasMeals) {
            binding.recyclerPlanner.setVisibility(View.GONE);
            binding.emptyStateDay.setVisibility(View.VISIBLE);
            binding.emptyStateAll.setVisibility(View.GONE);
        } else {
            binding.recyclerPlanner.setVisibility(View.VISIBLE);
            binding.emptyStateDay.setVisibility(View.GONE);
            binding.emptyStateAll.setVisibility(View.GONE);
        }
    }

    // open the full calendar picker so user can jump to any month and year.
    // result comes back as midnight-utc millis, exactly what the viewmodel expects.
    private void showDatePicker() {
        Long current = viewModel.getSelectedDate().getValue();
        // default picker to current date so it doesn't open on jan 1 1970
        long initialSelection = current != null ? current : DateUtil.todayUtcMillis();

        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.planner_pick_date_title)
                .setSelection(initialSelection)
                .build();

        picker.addOnPositiveButtonClickListener(viewModel::setSelectedDate);

        picker.show(getChildFragmentManager(), DATE_PICKER_TAG);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding.recyclerPlanner.setAdapter(null);
        binding = null;
    }
}
