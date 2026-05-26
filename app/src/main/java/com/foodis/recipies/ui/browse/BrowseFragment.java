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

/**
 * Browse screen — the app's home tab.
 *
 * Shows two things:
 *   1. A search bar at the top (TextInputLayout + Search button). Either
 *      tapping the button or pressing the IME's Search action submits
 *      the query.
 *   2. A scrollable list of meal categories below it. Each row uses a
 *      MaterialCardView holding the category's name and thumbnail.
 *
 * Like every Fragment in this app, this class is deliberately thin:
 *   - Inflate XML via View Binding.
 *   - Wire click listeners.
 *   - Observe the ViewModel's UiState and render it.
 *   - Hand user actions back to the ViewModel.
 *
 * It contains NO network code and NO database code.
 */
public class BrowseFragment extends Fragment {

    private FragmentBrowseBinding binding;
    private BrowseViewModel viewModel;
    private CategoryAdapter adapter;
    private StateRenderer stateRenderer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate the layout via the generated binding class.
        binding = FragmentBrowseBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Get (or create) the ViewModel scoped to this Fragment.
        viewModel = new ViewModelProvider(this).get(BrowseViewModel.class);

        // The StateRenderer owns the LOADING / ERROR / OFFLINE / EMPTY
        // overlay. The "content" view it should reveal on SUCCESS is the
        // category RecyclerView.
        stateRenderer = new StateRenderer(binding.stateView, binding.recyclerCategories);

        // ----- RecyclerView setup ----- //
        adapter = new CategoryAdapter(category ->
                // Tap on a category → open the Meals screen in CATEGORY mode.
                ((MainActivity) requireActivity()).openMeals(
                        MealsViewModel.Mode.CATEGORY,
                        category.getStrCategory(),
                        category.getStrCategory()));
        binding.recyclerCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerCategories.setHasFixedSize(true);  // small perf hint
        binding.recyclerCategories.setAdapter(adapter);

        // Retry button → re-fire the categories request.
        stateRenderer.setRetryListener(v -> viewModel.loadCategories());
        // Open Settings (offline state) → take the user to Wi-Fi settings.
        stateRenderer.setSettingsListener(v -> SettingsUtils.openWifiSettings(requireContext()));

        // ----- Search bar setup ----- //
        // Two equivalent triggers: button tap OR pressing the Search
        // action on the soft keyboard.
        binding.searchButton.setOnClickListener(v -> submitSearch());
        binding.searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                submitSearch();
                return true;   // we handled it
            }
            return false;
        });

        // ----- Observe ----- //
        // getViewLifecycleOwner() (not 'this') means the observer is
        // automatically removed when the Fragment's view is destroyed —
        // important to avoid leaks and double-callbacks on rotation.
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);

        // Trigger the initial load (or re-load if last attempt failed).
        viewModel.loadCategoriesIfNeeded();
    }

    /** Validates the search field and navigates to the Meals screen in SEARCH mode. */
    private void submitSearch() {
        String query = binding.searchEditText.getText() == null
                ? "" : binding.searchEditText.getText().toString().trim();
        if (TextUtils.isEmpty(query)) {
            // TextInputLayout.setError shows a red helper line under the
            // field — much more discoverable than a Toast.
            binding.searchInputLayout.setError(getString(R.string.search_hint));
            return;
        }
        binding.searchInputLayout.setError(null);
        hideKeyboard();
        ((MainActivity) requireActivity()).openMeals(MealsViewModel.Mode.SEARCH, query, query);
    }

    /** Programmatically dismiss the soft keyboard. */
    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager)
                requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.searchEditText.getWindowToken(), 0);
        }
    }

    /** The only place that turns UiState into pixels. One case per status. */
    private void render(UiState<java.util.List<com.foodis.recipies.data.model.CategoryDto>> state) {
        switch (state.getStatus()) {
            case LOADING:
                stateRenderer.showLoading();
                break;
            case SUCCESS:
                // submitList() + DiffUtil figures out exactly which rows
                // changed and animates the diff. See CategoryAdapter.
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
        // Detach the adapter so the RecyclerView doesn't hold onto views.
        binding.recyclerCategories.setAdapter(null);
        // Null out the binding — Fragment views can outlive their View
        // briefly and we don't want to leak.
        binding = null;
    }
}
