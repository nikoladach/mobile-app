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

/**
 * ViewModel for the Planner screen.
 *
 * State (all as LiveData so the Fragment can observe and survive
 * rotation):
 *
 *   - {@link #selectedDateMillis} — which calendar date the user is
 *     looking at, as midnight-UTC millis (see {@link DateUtil}).
 *     Defaults to today.
 *   - {@link #allMeals}            — the FULL Room-backed list of
 *     planned meals (every date). Used to derive…
 *   - {@link #mealsForSelectedDate} — only the meals whose
 *     {@code dateMillis} matches the currently selected date. Uses a
 *     {@link MediatorLiveData} so it recomputes whenever EITHER the
 *     date changes OR Room pushes new data.
 *   - {@link #hasAnyMeals}         — true iff at least one meal is
 *     planned across any date (used for the whole-planner empty state).
 *
 * Date navigation: {@link #nextDay()} / {@link #previousDay()} just
 * add or subtract one day from the current value. {@link #setSelectedDate(long)}
 * jumps directly to whatever the user picked from
 * {@code MaterialDatePicker}, normalising to midnight-UTC defensively.
 */
public class PlannerViewModel extends AndroidViewModel {

    private final RecipeRepository repository;

    /** Midnight-UTC millis of the calendar date currently shown. */
    private final MutableLiveData<Long> selectedDateMillis =
            new MutableLiveData<>(DateUtil.todayUtcMillis());

    /** All planned meals across all dates — sorted by date, then by id. */
    private final LiveData<List<PlannedMealEntity>> allMeals;

    /** Derived: just the meals matching {@link #selectedDateMillis}. */
    private final MediatorLiveData<List<PlannedMealEntity>> mealsForSelectedDate = new MediatorLiveData<>();

    /** Derived: is the planner totally empty? Drives the big empty state. */
    private final MediatorLiveData<Boolean> hasAnyMeals = new MediatorLiveData<>();

    public PlannerViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
        this.allMeals = repository.getPlannedMeals();

        // Re-filter on either input change.
        mealsForSelectedDate.addSource(allMeals, meals -> recomputeFilteredList());
        mealsForSelectedDate.addSource(selectedDateMillis, date -> recomputeFilteredList());

        // hasAnyMeals only depends on the full list.
        hasAnyMeals.addSource(allMeals, meals ->
                hasAnyMeals.setValue(meals != null && !meals.isEmpty()));
    }

    // ----- Public LiveData accessors used by the Fragment ----- //

    public LiveData<Long> getSelectedDate() {
        return selectedDateMillis;
    }

    public LiveData<List<PlannedMealEntity>> getMealsForSelectedDate() {
        return mealsForSelectedDate;
    }

    public LiveData<Boolean> getHasAnyMeals() {
        return hasAnyMeals;
    }

    // ----- Date navigation ----- //

    /**
     * Jump directly to a date — used when the user picks one out of
     * {@link com.google.android.material.datepicker.MaterialDatePicker}.
     * Normalises to midnight UTC defensively in case the input isn't
     * already aligned.
     */
    public void setSelectedDate(long millis) {
        long normalised = DateUtil.atMidnightUtc(millis);
        Long current = selectedDateMillis.getValue();
        if (current == null || current != normalised) {
            selectedDateMillis.setValue(normalised);
        }
    }

    /** Move one day forward. No wrap — calendar dates have no boundary. */
    public void nextDay() {
        Long current = selectedDateMillis.getValue();
        long base = current == null ? DateUtil.todayUtcMillis() : current;
        selectedDateMillis.setValue(DateUtil.plusDays(base, 1));
    }

    /** Move one day backward. */
    public void previousDay() {
        Long current = selectedDateMillis.getValue();
        long base = current == null ? DateUtil.todayUtcMillis() : current;
        selectedDateMillis.setValue(DateUtil.plusDays(base, -1));
    }

    // ----- Mutations ----- //

    /** Delete a planned-meal occurrence by its row id. */
    public void removePlannedMeal(long id) {
        repository.deletePlannedMealById(id);
    }

    // ----- Private helpers ----- //

    /**
     * Re-filters the full list against the selected date. Called
     * whenever either input changes via {@link MediatorLiveData}.
     */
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
