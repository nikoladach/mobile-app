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

// recyclerview adapter for the category list on the browse screen.
// uses ListAdapter + DiffUtil so we can call submitList() and let diffutil handle
// the diff animations — no manual notifyItemChanged calls needed.
public class CategoryAdapter extends ListAdapter<CategoryDto, CategoryAdapter.CategoryViewHolder> {

    // click contract — fragment implements this
    public interface OnCategoryClickListener {
        void onCategoryClick(CategoryDto category);
    }

    private final OnCategoryClickListener listener;

    public CategoryAdapter(OnCategoryClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    // tells diffutil how to compare two categories:
    // areItemsTheSame checks if its the same logical row (by id),
    // areContentsTheSame checks if anything visible actually changed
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

    // inflate item_category.xml and wrap it in a viewholder
    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CategoryViewHolder(binding);
    }

    // delegate to the viewholder's bind method
    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    // one row's views + logic to populate them.
    // inner class (not static) so it can access the outer adapter's listener field.
    class CategoryViewHolder extends RecyclerView.ViewHolder {

        private final ItemCategoryBinding binding;

        CategoryViewHolder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            // look up position inside the listener, not at construction time —
            // the same viewholder gets recycled into different positions as user scrolls
            binding.getRoot().setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onCategoryClick(getItem(pos));
                }
            });
        }

        // load data into this row's views
        void bind(CategoryDto category) {
            binding.textCategoryName.setText(category.getStrCategory());
            // glide handles background download, caching, and cancellation when view is recycled
            Glide.with(binding.imageCategory.getContext())
                    .load(category.getStrCategoryThumb())
                    .placeholder(R.drawable.ic_placeholder_meal)
                    .error(R.drawable.ic_placeholder_meal)
                    .into(binding.imageCategory);
        }
    }
}
