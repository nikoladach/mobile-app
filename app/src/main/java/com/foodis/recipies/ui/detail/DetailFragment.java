package com.foodis.recipies.ui.detail;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.foodis.recipies.R;
import com.foodis.recipies.data.model.Ingredient;
import com.foodis.recipies.data.model.MealDetailsDto;
import com.foodis.recipies.databinding.FragmentDetailBinding;
import com.foodis.recipies.databinding.ItemIngredientBinding;
import com.foodis.recipies.ui.planner.MultiDateDialog;
import com.foodis.recipies.utils.Constants;
import com.foodis.recipies.utils.SettingsUtils;
import com.foodis.recipies.utils.StateRenderer;
import com.foodis.recipies.utils.UiState;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Recipe Detail screen.
 *
 * Three full-width action buttons stack at the bottom of the scroll
 * content:
 *
 *   1. <b>Save / Remove favourite</b> — filled, primary action. Text
 *      and icon flip depending on whether the recipe is already in
 *      Room's favourites table. Replaced the old floating-action-
 *      button (FAB) so the favourite control sits in line with the
 *      other actions.
 *
 *   2. <b>Add to Plan</b> — tonal. Opens
 *      {@link com.foodis.recipies.ui.planner.MultiDateDialog} so the
 *      user can pick ONE OR MORE calendar dates (any week, any month,
 *      any year) and a servings count in a single dialog. On confirm
 *      we add the recipe to the planner for every selected date.
 *
 *   3. <b>Share</b> — tonal. Fires {@code ACTION_SEND} with the recipe
 *      name + URL.
 *
 * Two LiveData streams feed the screen:
 *   - {@code state} — UiState<MealDetailsDto> for the recipe load.
 *   - {@code favorite} — boolean toggling the favourite button.
 */
public class DetailFragment extends Fragment {

    private FragmentDetailBinding binding;
    private DetailViewModel viewModel;
    private StateRenderer stateRenderer;

    public static DetailFragment newInstance(String mealId) {
        DetailFragment fragment = new DetailFragment();
        Bundle args = new Bundle();
        args.putString(Constants.ARG_MEAL_ID, mealId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String mealId = requireArguments().getString(Constants.ARG_MEAL_ID);

        binding.toolbar.setNavigationOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        viewModel = new ViewModelProvider(this).get(DetailViewModel.class);
        stateRenderer = new StateRenderer(binding.stateView, binding.contentScroll);

        stateRenderer.setRetryListener(v -> viewModel.load());
        stateRenderer.setSettingsListener(v -> SettingsUtils.openWifiSettings(requireContext()));

        // Favourite button. We capture the current state BEFORE
        // toggling so we know which Snackbar copy to show.
        binding.buttonFavourite.setOnClickListener(v -> {
            boolean wasFavorite = Boolean.TRUE.equals(viewModel.getFavorite().getValue());
            viewModel.toggleFavorite();
            int msg = wasFavorite ? R.string.removed_from_favourites : R.string.saved_to_favourites;
            Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
        });

        binding.buttonShare.setOnClickListener(v -> shareRecipe());

        binding.buttonAddToPlan.setOnClickListener(v -> showAddToPlanFlow());

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
        viewModel.getFavorite().observe(getViewLifecycleOwner(), this::renderFavorite);

        viewModel.start(mealId);
    }

    /** Render the recipe-load state. SUCCESS reveals the buttons too. */
    private void render(UiState<MealDetailsDto> state) {
        switch (state.getStatus()) {
            case LOADING:
                stateRenderer.showLoading();
                break;
            case SUCCESS:
                bindMeal(state.getData());
                stateRenderer.showContent();
                break;
            case OFFLINE:
                stateRenderer.showOffline(getString(R.string.offline_body));
                break;
            case ERROR:
            case EMPTY:
                stateRenderer.showError(getString(R.string.error_detail));
                break;
        }
    }

    /** Populate every view on the detail screen from the loaded meal. */
    private void bindMeal(MealDetailsDto meal) {
        binding.textMealName.setText(meal.getStrMeal());
        Glide.with(this)
                .load(meal.getStrMealThumb())
                .placeholder(R.drawable.ic_placeholder_meal)
                .error(R.drawable.ic_placeholder_meal)
                .into(binding.imageMeal);

        bindChip(binding.chipCategory, meal.getStrCategory());
        bindChip(binding.chipArea, meal.getStrArea());

        binding.textInstructions.setText(
                meal.getStrInstructions() == null ? "" : meal.getStrInstructions().trim());

        // Ingredients list — inflate one row per non-empty ingredient.
        binding.ingredientsContainer.removeAllViews();
        List<Ingredient> ingredients = meal.getIngredients();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (Ingredient ingredient : ingredients) {
            ItemIngredientBinding row = ItemIngredientBinding.inflate(
                    inflater, binding.ingredientsContainer, false);
            row.textIngredientName.setText(ingredient.getName());
            row.textIngredientMeasure.setText(ingredient.getMeasure());
            binding.ingredientsContainer.addView(row.getRoot());
        }
    }

    private void bindChip(com.google.android.material.chip.Chip chip, String text) {
        if (TextUtils.isEmpty(text)) {
            chip.setVisibility(View.GONE);
        } else {
            chip.setVisibility(View.VISIBLE);
            chip.setText(text);
        }
    }

    /** Update the favourite button's label + icon when state flips. */
    private void renderFavorite(Boolean isFavorite) {
        if (Boolean.TRUE.equals(isFavorite)) {
            binding.buttonFavourite.setText(R.string.remove_from_favourites);
            binding.buttonFavourite.setIconResource(R.drawable.ic_favourite);  // filled
        } else {
            binding.buttonFavourite.setText(R.string.save_to_favourites);
            binding.buttonFavourite.setIconResource(R.drawable.ic_favourite_border);  // outline
        }
    }

    /**
     * Opens the shared multi-date + servings dialog. On confirm we save
     * the recipe to the planner for every date the user picked, then
     * Snackbar-confirm using the plural copy.
     *
     * We pass {@code null} as the initial date — the Detail screen has
     * no implicit "this date" context, so the chip list starts empty
     * and the user picks at least one date via the dialog's "+ Add
     * date" button.
     */
    private void showAddToPlanFlow() {
        if (viewModel.getCurrentMeal() == null) {
            return;
        }
        MultiDateDialog.show(this, /* initialDate */ null, (dates, servings) -> {
            viewModel.addToPlan(dates, servings);
            // Plural snackbar — "Added to plan" for one date, "Added to
            // 3 dates" for more.
            String msg = getResources().getQuantityString(
                    R.plurals.added_to_plan_count, dates.size(), dates.size());
            Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
        });
    }

    /**
     * Build and fire an ACTION_SEND share intent for the recipe. Uses
     * {@code strSource} if available, otherwise the TheMealDB
     * fallback URL.
     */
    private void shareRecipe() {
        MealDetailsDto meal = viewModel.getCurrentMeal();
        if (meal == null) {
            return;
        }
        String url = !TextUtils.isEmpty(meal.getStrSource())
                ? meal.getStrSource()
                : Constants.MEAL_PAGE_URL + meal.getIdMeal();
        String text = "Check out this recipe: " + meal.getStrMeal()
                + "\n" + url
                + "\nSource: TheMealDB";

        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, meal.getStrMeal());
        sendIntent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(sendIntent, getString(R.string.share_chooser_title)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
