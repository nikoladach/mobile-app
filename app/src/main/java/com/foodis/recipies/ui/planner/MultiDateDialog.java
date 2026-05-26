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

/**
 * Shared "add to plan" dialog that lets the user pick MULTIPLE dates
 * before confirming. Used by both the Recipe Detail screen's
 * "Add to Plan" button and the Planner's "+" FAB flow.
 *
 * Why a shared helper instead of inlining the dialog into each
 * Fragment? Both call sites need exactly the same UX:
 *
 *   1. Show a chip group with the currently-selected dates (each
 *      removable via its built-in close icon).
 *   2. Offer an "+ Add date" button that opens
 *      {@link MaterialDatePicker} so the user can append any calendar
 *      date.
 *   3. Take a servings count.
 *   4. On confirm, hand the caller back the list of dates + servings.
 *
 * Implementing that twice would mean two places to keep in sync.
 * Implementing it once as a static {@link #show} call lets each
 * Fragment provide just an {@link OnConfirmListener}.
 *
 * The dialog is opened with an optional <em>initial</em> date — the
 * Planner FAB passes the currently-viewed date so the user doesn't
 * have to re-pick it; the Detail screen passes {@code null} so the
 * chip list starts empty.
 */
public final class MultiDateDialog {

    /** Tag used when showing MaterialDatePicker inside this dialog. */
    private static final String DATE_PICKER_TAG = "multi_date_picker";

    /** Callback invoked once when the user taps Add. Never on cancel. */
    public interface OnConfirmListener {
        /**
         * @param dates    chosen calendar dates as midnight-UTC millis,
         *                 sorted ascending. Guaranteed non-empty (the
         *                 dialog refuses to confirm an empty list).
         * @param servings the parsed servings value (always >= 1).
         */
        void onConfirm(List<Long> dates, int servings);
    }

    private MultiDateDialog() {
    }

    /**
     * Show the dialog from inside a Fragment.
     *
     * @param host        the host Fragment — used as the FragmentManager
     *                    owner for the inner {@link MaterialDatePicker}.
     * @param initialDate optional starting date (midnight-UTC millis).
     *                    If non-null, the chip list starts with this
     *                    date already added. Pass null to start empty.
     * @param listener    fires once on Add.
     */
    public static void show(Fragment host, Long initialDate, OnConfirmListener listener) {
        final Context ctx = host.requireContext();

        // The mutable state for the lifetime of the dialog. Captured by
        // closures below and rebuilt into the chip group on every change.
        final List<Long> selectedDates = new ArrayList<>();
        if (initialDate != null) {
            selectedDates.add(DateUtil.atMidnightUtc(initialDate));
        }

        final DialogPickDatesAndServingsBinding binding =
                DialogPickDatesAndServingsBinding.inflate(LayoutInflater.from(ctx), null, false);

        refreshChips(ctx, binding.chipGroupDates, selectedDates);

        // "+ Add date" → open MaterialDatePicker; on selection, append.
        binding.buttonAddDate.setOnClickListener(v -> {
            // Default the picker to today, or to the latest already-chosen
            // date if the user has picked some — saves taps when adding
            // a run of nearby dates.
            long initialSelection = selectedDates.isEmpty()
                    ? DateUtil.todayUtcMillis()
                    : selectedDates.get(selectedDates.size() - 1);

            MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText(R.string.add_to_plan_pick_date_title)
                    .setSelection(initialSelection)
                    .build();

            picker.addOnPositiveButtonClickListener(millis -> {
                long normalised = DateUtil.atMidnightUtc(millis);
                // Silently skip duplicates — adding the same date twice
                // would just create two identical chips.
                if (!selectedDates.contains(normalised)) {
                    selectedDates.add(normalised);
                    Collections.sort(selectedDates);
                    refreshChips(ctx, binding.chipGroupDates, selectedDates);
                }
            });

            picker.show(host.getChildFragmentManager(), DATE_PICKER_TAG);
        });

        // Build the dialog. We attach the positive listener AFTER show()
        // (via setOnShowListener) so we can validate without auto-dismissing.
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
                    // Standard MD3 dialogs don't bundle inline error UX
                    // for actions; a Toast is the simplest portable nag.
                    Toast.makeText(ctx, R.string.add_to_plan_pick_at_least_one,
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                int servings = parseServings(binding);
                // Hand the caller a defensive copy so it can mutate
                // freely without disturbing our internal state.
                listener.onConfirm(new ArrayList<>(selectedDates), servings);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    /**
     * Re-renders the chip group from {@code dates}. Each chip carries a
     * close icon that removes itself from the list and re-runs this
     * method (so the UI tracks the model exactly).
     */
    private static void refreshChips(Context ctx, ChipGroup container, List<Long> dates) {
        container.removeAllViews();
        for (Long dateVal : dates) {
            final long date = dateVal;
            Chip chip = new Chip(ctx);
            chip.setText(DateUtil.formatShortDate(date));
            chip.setCloseIconVisible(true);
            // Long.valueOf(date) forces List.remove(Object) — without
            // it, the compiler would call List.remove(int) and try to
            // delete the row at that index.
            chip.setOnCloseIconClickListener(v -> {
                dates.remove(Long.valueOf(date));
                refreshChips(ctx, container, dates);
            });
            container.addView(chip);
        }
    }

    /** Parse the servings field. Anything non-positive / unparseable → 1. */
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
