package com.foodis.recipies.ui.favourites;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.foodis.recipies.databinding.FragmentFavouritesBinding;
import com.foodis.recipies.ui.MainActivity;
import com.google.android.material.snackbar.Snackbar;
import com.foodis.recipies.R;

/**
 * Favourites screen — the second bottom-nav destination.
 *
 * Shows a vertical list of saved recipes from Room. Two interactions:
 *
 *   - Tap a row → open the Detail screen for that meal id.
 *   - Tap the row's "Remove" icon button → delete that favourite and
 *     show a confirmation Snackbar.
 *
 * If the list is empty, an empty-state view (heart icon + friendly
 * message) takes over the screen — required by the brief.
 *
 * This Fragment has NO StateRenderer because there are no
 * Loading/Error/Offline states to handle: Room serves the list straight
 * off disk, works without internet, and never "fails" in a way the user
 * needs to retry.
 */
public class FavouritesFragment extends Fragment {

    private FragmentFavouritesBinding binding;
    private FavouritesViewModel viewModel;
    private FavoriteAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFavouritesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(FavouritesViewModel.class);

        // The adapter hands clicks back through two callbacks: one for
        // "open this favourite", one for "remove this favourite".
        adapter = new FavoriteAdapter(new FavoriteAdapter.OnFavoriteListener() {
            @Override
            public void onFavoriteClick(com.foodis.recipies.data.db.FavoriteRecipeEntity favorite) {
                // Re-fetch full details from TheMealDB by id (requires
                // internet — DetailFragment will show Offline if not).
                ((MainActivity) requireActivity()).openDetail(favorite.getMealId());
            }

            @Override
            public void onRemoveClick(com.foodis.recipies.data.db.FavoriteRecipeEntity favorite) {
                // Delete via the ViewModel → Repository → ExecutorService.
                viewModel.removeFavorite(favorite.getMealId());
                // Confirm with a Snackbar (same MD3 pattern as the
                // Detail screen).
                Snackbar.make(binding.getRoot(), R.string.removed_from_favourites,
                        Snackbar.LENGTH_SHORT).show();
            }
        });
        binding.recyclerFavourites.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerFavourites.setHasFixedSize(true);
        binding.recyclerFavourites.setAdapter(adapter);

        // Observe the Room-backed LiveData. On any change, swap between
        // the list and the empty-state view as appropriate.
        viewModel.getFavorites().observe(getViewLifecycleOwner(), favorites -> {
            adapter.submitList(favorites);
            boolean empty = favorites == null || favorites.isEmpty();
            binding.emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.recyclerFavourites.setVisibility(empty ? View.GONE : View.VISIBLE);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding.recyclerFavourites.setAdapter(null);
        binding = null;
    }
}
