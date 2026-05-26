package com.foodis.recipies.ui.planner;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.foodis.recipies.R;
import com.foodis.recipies.data.db.PlannedMealEntity;
import com.foodis.recipies.databinding.ItemPlannerMealBinding;

/**
 * RecyclerView adapter for the Planner screen.
 *
 * Now that the planner shows one day at a time, this adapter is a
 * simple {@link ListAdapter} over {@link PlannedMealEntity} — no view
 * types, no day headers, no sealed hierarchy. The Fragment filters the
 * full list down to "meals for the currently selected day" before
 * submitting it here.
 *
 * Two interactions per row:
 *   - Tap the card → re-open the recipe in the Detail screen.
 *   - Tap the remove icon → delete that planned-meal occurrence.
 */
public class PlannerAdapter extends ListAdapter<PlannedMealEntity, PlannerAdapter.MealViewHolder> {

    public interface OnPlannedMealClickListener {
        void onClick(PlannedMealEntity meal);
    }

    public interface OnPlannedMealRemoveListener {
        void onRemove(PlannedMealEntity meal);
    }

    private final OnPlannedMealClickListener clickListener;
    private final OnPlannedMealRemoveListener removeListener;

    public PlannerAdapter(OnPlannedMealClickListener clickListener,
                          OnPlannedMealRemoveListener removeListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
        this.removeListener = removeListener;
    }

    /** Compare by row id (the primary key), then by mutable display fields. */
    private static final DiffUtil.ItemCallback<PlannedMealEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<PlannedMealEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull PlannedMealEntity a, @NonNull PlannedMealEntity b) {
                    return a.getId() == b.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull PlannedMealEntity a, @NonNull PlannedMealEntity b) {
                    return a.getServings() == b.getServings()
                            && a.getMealName() != null
                            && a.getMealName().equals(b.getMealName());
                }
            };

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPlannerMealBinding binding = ItemPlannerMealBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MealViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /** One planned-meal card — thumb + name + servings + remove button. */
    class MealViewHolder extends RecyclerView.ViewHolder {
        private final ItemPlannerMealBinding binding;

        MealViewHolder(ItemPlannerMealBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            // Whole-card tap → re-open recipe.
            binding.getRoot().setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    clickListener.onClick(getItem(pos));
                }
            });

            // Remove icon → delete this planned meal.
            binding.buttonRemovePlanned.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    removeListener.onRemove(getItem(pos));
                }
            });
        }

        void bind(PlannedMealEntity meal) {
            binding.textPlannedMealName.setText(meal.getMealName());

            // Plurals: "1 serving" vs "3 servings" — Android picks the
            // right form for the locale automatically.
            binding.textPlannedMealServings.setText(
                    binding.getRoot().getResources().getQuantityString(
                            R.plurals.servings_count,
                            meal.getServings(),
                            meal.getServings()));

            Glide.with(binding.imagePlannedMeal.getContext())
                    .load(meal.getMealImageUrl())
                    .placeholder(R.drawable.ic_placeholder_meal)
                    .error(R.drawable.ic_placeholder_meal)
                    .into(binding.imagePlannedMeal);
        }
    }
}
