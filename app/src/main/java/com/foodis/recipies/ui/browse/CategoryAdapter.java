package com.foodis.recipies.ui.browse;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.foodis.recipies.R;
import com.foodis.recipies.data.model.CategoryDto;
import com.foodis.recipies.databinding.ItemCategoryBinding;

/**
 * RecyclerView adapter for the category list on the Browse screen.
 *
 * Uses {@link ListAdapter} + {@link DiffUtil} (rather than the plain
 * RecyclerView.Adapter from the older course materials). The benefits:
 *
 *   - We call {@code submitList(newList)} instead of doing the diff by
 *     hand and calling {@code notifyItemChanged(...)} ourselves.
 *   - DiffUtil computes the minimal set of row inserts/removes/changes
 *     and animates them. No flicker, no full-list rebinds.
 *
 * The ViewHolder pattern is satisfied by the inner {@link CategoryViewHolder}
 * class — required by the assignment brief.
 */
public class CategoryAdapter extends ListAdapter<CategoryDto, CategoryAdapter.CategoryViewHolder> {

    /** Click contract — implemented by the Fragment. */
    public interface OnCategoryClickListener {
        void onCategoryClick(CategoryDto category);
    }

    private final OnCategoryClickListener listener;

    public CategoryAdapter(OnCategoryClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    /**
     * Tells DiffUtil how to compare two categories.
     *
     *   - areItemsTheSame: "are these the SAME logical row?" — compare ids.
     *   - areContentsTheSame: "given they're the same row, did anything
     *     visible change?" — compare displayed fields.
     */
    private static final DiffUtil.ItemCallback<CategoryDto> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<CategoryDto>() {
                @Override
                public boolean areItemsTheSame(@NonNull CategoryDto a, @NonNull CategoryDto b) {
                    return a.getIdCategory() != null && a.getIdCategory().equals(b.getIdCategory());
                }

                @Override
                public boolean areContentsTheSame(@NonNull CategoryDto a, @NonNull CategoryDto b) {
                    return a.getStrCategory() != null && a.getStrCategory().equals(b.getStrCategory());
                }
            };

    /** Inflate item_category.xml into a binding and wrap it in a ViewHolder. */
    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CategoryViewHolder(binding);
    }

    /** Hand off to the ViewHolder's bind() — keeps onBindViewHolder clean. */
    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    /**
     * One row's worth of view references + the logic to populate them.
     *
     * The class is non-static (an inner class of CategoryAdapter) so it
     * can reach the outer {@code listener} field for click handling.
     */
    class CategoryViewHolder extends RecyclerView.ViewHolder {

        private final ItemCategoryBinding binding;

        CategoryViewHolder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            // Click → forward to the Fragment.
            //
            // We look up the position INSIDE the listener (rather than
            // capturing it at construction) because the same ViewHolder
            // gets recycled into different positions as the user scrolls.
            binding.getRoot().setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onCategoryClick(getItem(pos));
                }
            });
        }

        /** Bind one CategoryDto's data into this row's views. */
        void bind(CategoryDto category) {
            binding.textCategoryName.setText(category.getStrCategory());
            // Glide handles: background-thread download, caching, image
            // decoding, recycler-aware target cancellation, etc.
            Glide.with(binding.imageCategory.getContext())
                    .load(category.getStrCategoryThumb())
                    .placeholder(R.drawable.ic_placeholder_meal)
                    .error(R.drawable.ic_placeholder_meal)
                    .into(binding.imageCategory);
        }
    }
}
