package com.foodis.recipies.ui.browse;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.foodis.recipies.R;
import com.foodis.recipies.databinding.FragmentBrowseBinding;
import com.foodis.recipies.ui.MainActivity;
import com.foodis.recipies.ui.meals.MealsViewModel;
import com.foodis.recipies.utils.SettingsUtils;
import com.foodis.recipies.utils.StateRenderer;
import com.foodis.recipies.utils.UiState;

// browse screen — the home tab.
// shows a search bar at the top and a scrollable list of meal categories below.
// this fragment is deliberately thin: inflate, wire clicks, observe viewmodel, render.
// no network or database code in here.
public class BrowseFragment extends Fragment {

    private FragmentBrowseBinding binding;
    private BrowseViewModel viewModel;
    private CategoryAdapter adapter;
    private StateRenderer stateRenderer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // inflate via view binding
        binding = FragmentBrowseBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // scoped to this fragment so it survives rotation
        viewModel = new ViewModelProvider(this).get(BrowseViewModel.class);

        // staterenderer owns the loading/error/offline/empty overlay.
        // the content view it reveals on success is the category recyclerview.
        stateRenderer = new StateRenderer(binding.stateView, binding.recyclerCategories);

        // ----- recyclerview setup -----
        adapter = new CategoryAdapter(category ->
                // tap a category → open the meals screen in category mode
                ((MainActivity) requireActivity()).openMeals(
                        MealsViewModel.Mode.CATEGORY,
                        category.getStrCategory(),
                        category.getStrCategory()));
        binding.recyclerCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerCategories.setHasFixedSize(true);  // small perf hint — rows don't change height
        binding.recyclerCategories.setAdapter(adapter);

        // retry → re-request categories
        stateRenderer.setRetryListener(v -> viewModel.loadCategories());
        // settings → take user to wifi settings
        stateRenderer.setSettingsListener(v -> SettingsUtils.openWifiSettings(requireContext()));

        // ----- search bar -----
        // two ways to submit: button tap or pressing the search action key on the keyboard
        binding.searchButton.setOnClickListener(v -> submitSearch());
        binding.searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                submitSearch();
                return true;
            }
            return false;
        });

        // getViewLifecycleOwner not 'this' — observer is removed when the view is destroyed,
        // prevents leaks and duplicate callbacks after rotation
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);

        // kick off the initial load (or retry if previous attempt failed)
        viewModel.loadCategoriesIfNeeded();
    }

    // validate the search field and navigate to meals screen in search mode.
    // using TextInputLayout.setError so the error shows inline under the field.
    private void submitSearch() {
        String query = binding.searchEditText.getText() == null
                ? "" : binding.searchEditText.getText().toString().trim();
        if (TextUtils.isEmpty(query)) {
            binding.searchInputLayout.setError(getString(R.string.search_hint));
            return;
        }
        binding.searchInputLayout.setError(null);
        hideKeyboard();
        ((MainActivity) requireActivity()).openMeals(MealsViewModel.Mode.SEARCH, query, query);
    }

    // programmatically dismiss the soft keyboard
    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager)
                requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.searchEditText.getWindowToken(), 0);
        }
    }

    // turn the current uistate into pixels — one case per status
    private void render(UiState<java.util.List<com.foodis.recipies.data.model.CategoryDto>> state) {
        switch (state.getStatus()) {
            case LOADING:
                stateRenderer.showLoading();
                break;
            case SUCCESS:
                // submitList + diffutil figures out which rows changed and animates the diff
                adapter.submitList(state.getData());
                stateRenderer.showContent();
                break;
            case EMPTY:
                stateRenderer.showEmpty(getString(R.string.empty_results));
                break;
            case OFFLINE:
                stateRenderer.showOffline(getString(R.string.offline_body));
                break;
            case ERROR:
                stateRenderer.showError(getString(R.string.error_generic));
                break;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // null out adapter and binding so we don't leak views
        binding.recyclerCategories.setAdapter(null);
        binding = null;
    }
}
