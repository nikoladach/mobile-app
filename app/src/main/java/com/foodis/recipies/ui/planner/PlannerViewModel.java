package com.foodis.recipies.ui.planner;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.foodis.recipies.data.db.PlannedMealEntity;
import com.foodis.recipies.data.repository.RecipeRepository;
import com.foodis.recipies.utils.DateUtil;

import java.util.ArrayList;
import java.util.List;

// viewmodel for the planner screen. three pieces of livedata state:
// selectedDateMillis — which calendar date the user is viewing (defaults to today)
// mealsForSelectedDate — derived, only the meals matching the selected date
// hasAnyMeals — derived, is the planner completely empty across all dates
// both derived values use MediatorLiveData so they recompute whenever either input changes.
public class PlannerViewModel extends AndroidViewModel {

    private final RecipeRepository repository;

    // midnight-utc millis of the calendar date currently shown on screen
    private final MutableLiveData<Long> selectedDateMillis =
            new MutableLiveData<>(DateUtil.todayUtcMillis());

    // full room-backed list, sorted by date then insertion order
    private final LiveData<List<PlannedMealEntity>> allMeals;

    // filtered down to just the meals matching the selected date
    private final MediatorLiveData<List<PlannedMealEntity>> mealsForSelectedDate = new MediatorLiveData<>();

    // true if anything is planned on any date — drives the big empty state
    private final MediatorLiveData<Boolean> hasAnyMeals = new MediatorLiveData<>();

    public PlannerViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
        this.allMeals = repository.getPlannedMeals();

        // re-filter whenever either input changes — room pushes new list or user changes date
        mealsForSelectedDate.addSource(allMeals, meals -> recomputeFilteredList());
        mealsForSelectedDate.addSource(selectedDateMillis, date -> recomputeFilteredList());

        // hasAnyMeals only depends on the full list
        hasAnyMeals.addSource(allMeals, meals ->
                hasAnyMeals.setValue(meals != null && !meals.isEmpty()));
    }

    // ----- public livedata accessors used by the fragment -----

    public LiveData<Long> getSelectedDate() {
        return selectedDateMillis;
    }

    public LiveData<List<PlannedMealEntity>> getMealsForSelectedDate() {
        return mealsForSelectedDate;
    }

    public LiveData<Boolean> getHasAnyMeals() {
        return hasAnyMeals;
    }

    // ----- date navigation -----

    // jump directly to a date from the MaterialDatePicker.
    // normalise to midnight utc defensively — picker should return midnight already but just in case.
    public void setSelectedDate(long millis) {
        long normalised = DateUtil.atMidnightUtc(millis);
        Long current = selectedDateMillis.getValue();
        if (current == null || current != normalised) {
            selectedDateMillis.setValue(normalised);
        }
    }

    // move one day forward — no boundary, calendar dates are unbounded
    public void nextDay() {
        Long current = selectedDateMillis.getValue();
        long base = current == null ? DateUtil.todayUtcMillis() : current;
        selectedDateMillis.setValue(DateUtil.plusDays(base, 1));
    }

    // move one day backward
    public void previousDay() {
        Long current = selectedDateMillis.getValue();
        long base = current == null ? DateUtil.todayUtcMillis() : current;
        selectedDateMillis.setValue(DateUtil.plusDays(base, -1));
    }

    // ----- mutations -----

    // delete a planned meal occurrence by its row id
    public void removePlannedMeal(long id) {
        repository.deletePlannedMealById(id);
    }

    // ----- private helpers -----

    // filter allMeals to just the meals matching the selected date.
    // called via mediatorlivedata whenever either allMeals or selectedDateMillis changes.
    private void recomputeFilteredList() {
        Long date = selectedDateMillis.getValue();
        List<PlannedMealEntity> source = allMeals.getValue();
        if (date == null || source == null) {
            mealsForSelectedDate.setValue(new ArrayList<>());
            return;
        }
        List<PlannedMealEntity> filtered = new ArrayList<>();
        for (PlannedMealEntity meal : source) {
            if (meal.getDateMillis() == date) {
                filtered.add(meal);
            }
        }
        mealsForSelectedDate.setValue(filtered);
    }
}
