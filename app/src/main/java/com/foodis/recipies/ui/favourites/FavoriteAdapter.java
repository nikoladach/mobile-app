package com.foodis.recipies.ui.favourites;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.foodis.recipies.R;
import com.foodis.recipies.data.db.FavoriteRecipeEntity;
import com.foodis.recipies.databinding.ItemFavouriteBinding;

public class FavoriteAdapter extends ListAdapter<FavoriteRecipeEntity, FavoriteAdapter.FavoriteViewHolder> {

    public interface OnFavoriteListener {
        void onFavoriteClick(FavoriteRecipeEntity favorite);

        void onRemoveClick(FavoriteRecipeEntity favorite);
    }

    private final OnFavoriteListener listener;

    public FavoriteAdapter(OnFavoriteListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<FavoriteRecipeEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<FavoriteRecipeEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull FavoriteRecipeEntity a, @NonNull FavoriteRecipeEntity b) {
                    return a.getMealId().equals(b.getMealId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull FavoriteRecipeEntity a, @NonNull FavoriteRecipeEntity b) {
                    return a.getMealName() != null && a.getMealName().equals(b.getMealName());
                }
            };

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFavouriteBinding binding = ItemFavouriteBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new FavoriteViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class FavoriteViewHolder extends RecyclerView.ViewHolder {

        private final ItemFavouriteBinding binding;

        FavoriteViewHolder(ItemFavouriteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.getRoot().setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onFavoriteClick(getItem(pos));
                }
            });
            binding.buttonRemove.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onRemoveClick(getItem(pos));
                }
            });
        }

        void bind(FavoriteRecipeEntity favorite) {
            binding.textFavouriteName.setText(favorite.getMealName());
            Glide.with(binding.imageFavourite.getContext())
                    .load(favorite.getMealImageUrl())
                    .placeholder(R.drawable.ic_placeholder_meal)
                    .error(R.drawable.ic_placeholder_meal)
                    .into(binding.imageFavourite);
        }
    }
}
