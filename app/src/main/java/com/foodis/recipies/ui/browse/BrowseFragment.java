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

public class BrowseFragment extends Fragment {

    private FragmentBrowseBinding binding;
    private BrowseViewModel viewModel;
    private CategoryAdapter adapter;
    private StateRenderer stateRenderer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBrowseBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(BrowseViewModel.class);
        stateRenderer = new StateRenderer(binding.stateView, binding.recyclerCategories);

        adapter = new CategoryAdapter(category ->
                ((MainActivity) requireActivity()).openMeals(
                        MealsViewModel.Mode.CATEGORY,
                        category.getStrCategory(),
                        category.getStrCategory()));
        binding.recyclerCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerCategories.setHasFixedSize(true);
        binding.recyclerCategories.setAdapter(adapter);

        stateRenderer.setRetryListener(v -> viewModel.loadCategories());
        stateRenderer.setSettingsListener(v -> SettingsUtils.openWifiSettings(requireContext()));

        binding.searchButton.setOnClickListener(v -> submitSearch());
        binding.searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                submitSearch();
                return true;
            }
            return false;
        });

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
        viewModel.loadCategoriesIfNeeded();
    }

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

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager)
                requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.searchEditText.getWindowToken(), 0);
        }
    }

    private void render(UiState<java.util.List<com.foodis.recipies.data.model.CategoryDto>> state) {
        switch (state.getStatus()) {
            case LOADING:
                stateRenderer.showLoading();
                break;
            case SUCCESS:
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
        binding.recyclerCategories.setAdapter(null);
        binding = null;
    }
}
