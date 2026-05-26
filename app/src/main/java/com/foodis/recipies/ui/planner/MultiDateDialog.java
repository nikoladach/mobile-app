package com.foodis.recipies.ui.planner;

import android.content.Context;
import android.view.LayoutInflater;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.foodis.recipies.R;
import com.foodis.recipies.databinding.DialogPickDatesAndServingsBinding;
import com.foodis.recipies.utils.DateUtil;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// shared "add to plan" dialog used by both DetailFragment and AddMealMealsFragment.
// lets the user pick multiple dates before confirming — each selected date shows as
// a removable chip. + add date button opens MaterialDatePicker, servings is a number field.
// built as a static show() method so fragments just pass a listener and don't have to
// know anything about the dialog's internal state.
public final class MultiDateDialog {

    // tag for the materialdatepicker that opens inside this dialog
    private static final String DATE_PICKER_TAG = "multi_date_picker";

    // fires once when user confirms. dates are sorted ascending and guaranteed non-empty.
    // servings is always >= 1.
    public interface OnConfirmListener {
        void onConfirm(List<Long> dates, int servings);
    }

    private MultiDateDialog() {
    }

    // show the dialog from a fragment.
    // host is needed for the inner materialdatepicker's fragment manager.
    // initialDate is optional — planner passes its current date, detail screen passes null to start empty.
    public static void show(Fragment host, Long initialDate, OnConfirmListener listener) {
        final Context ctx = host.requireContext();

        // mutable state for the lifetime of this dialog, captured by closures below
        final List<Long> selectedDates = new ArrayList<>();
        if (initialDate != null) {
            // pre-populate with the initial date if one was provided
            selectedDates.add(DateUtil.atMidnightUtc(initialDate));
        }

        final DialogPickDatesAndServingsBinding binding =
                DialogPickDatesAndServingsBinding.inflate(LayoutInflater.from(ctx), null, false);

        refreshChips(ctx, binding.chipGroupDates, selectedDates);

        // + add date → open the picker. default to today or the latest already-chosen date
        // to save taps when adding a run of nearby dates.
        binding.buttonAddDate.setOnClickListener(v -> {
            long initialSelection = selectedDates.isEmpty()
                    ? DateUtil.todayUtcMillis()
                    : selectedDates.get(selectedDates.size() - 1);

            MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText(R.string.add_to_plan_pick_date_title)
                    .setSelection(initialSelection)
                    .build();

            picker.addOnPositiveButtonClickListener(millis -> {
                long normalised = DateUtil.atMidnightUtc(millis);
                // skip duplicates — adding the same date twice would just create two identical chips
                if (!selectedDates.contains(normalised)) {
                    selectedDates.add(normalised);
                    Collections.sort(selectedDates);
                    refreshChips(ctx, binding.chipGroupDates, selectedDates);
                }
            });

            picker.show(host.getChildFragmentManager(), DATE_PICKER_TAG);
        });

        // attach positive listener after show() so we can validate without auto-dismissing
        final AlertDialog dialog = new MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.add_to_plan_title)
                .setView(binding.getRoot())
                .setPositiveButton(R.string.action_add, null)
                .setNegativeButton(R.string.action_cancel, null)
                .create();

        dialog.setOnShowListener(d -> {
            Button addButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            addButton.setOnClickListener(v -> {
                if (selectedDates.isEmpty()) {
                    // MaterialAlertDialog doesn't have inline validation for buttons,
                    // toast is the simplest way to tell the user to pick at least one date
                    Toast.makeText(ctx, R.string.add_to_plan_pick_at_least_one,
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                int servings = parseServings(binding);
                // defensive copy so the caller can mutate the list freely
                listener.onConfirm(new ArrayList<>(selectedDates), servings);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    // re-render the chip group from scratch. each chip gets a close icon that removes
    // it from the list and calls this again to keep the ui in sync with the data.
    private static void refreshChips(Context ctx, ChipGroup container, List<Long> dates) {
        container.removeAllViews();
        for (Long dateVal : dates) {
            final long date = dateVal;
            Chip chip = new Chip(ctx);
            chip.setText(DateUtil.formatShortDate(date));
            chip.setCloseIconVisible(true);
            // Long.valueOf(date) forces List.remove(Object) — without the cast the compiler
            // would call List.remove(int) and delete the item at that index position instead
            chip.setOnCloseIconClickListener(v -> {
                dates.remove(Long.valueOf(date));
                refreshChips(ctx, container, dates);
            });
            container.addView(chip);
        }
    }

    // parse the servings field. any non-positive value or parse error defaults to 1.
    private static int parseServings(DialogPickDatesAndServingsBinding b) {
        String text = b.editServings.getText() == null
                ? "" : b.editServings.getText().toString().trim();
        try {
            int parsed = Integer.parseInt(text);
            return parsed >= 1 ? parsed : 1;
        } catch (NumberFormatException ignored) {
            return 1;
        }
    }
}
