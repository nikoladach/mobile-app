package com.foodis.recipies.ui.planner;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.foodis.recipies.R;
import com.foodis.recipies.data.model.CategoryDto;
import com.foodis.recipies.databinding.FragmentAddMealBinding;
import com.foodis.recipies.ui.MainActivity;
import com.foodis.recipies.ui.browse.CategoryAdapter;
import com.foodis.recipies.ui.meals.MealsViewModel;
import com.foodis.recipies.utils.Constants;
import com.foodis.recipies.utils.DateUtil;
import com.foodis.recipies.utils.SettingsUtils;
import com.foodis.recipies.utils.StateRenderer;
import com.foodis.recipies.utils.UiState;

import java.util.List;

// meal-picker entry screen, reached from the planner's + fab.
// basically the same layout as BrowseFragment — search bar + category list —
// but tapping a category pushes AddMealMealsFragment instead of the normal MealsFragment.
// the carried date arg is what ties this screen to the planner flow.
public class AddMealFragment extends Fragment {

    private FragmentAddMealBinding binding;
    private AddMealViewModel viewModel;
    private CategoryAdapter adapter;
    private StateRenderer stateRenderer;

    // the date the picked meal will be added to
    private long dateMillis;

    public static AddMealFragment newInstance(long dateMillis) {
        AddMealFragment fragment = new AddMealFragment();
        Bundle args = new Bundle();
        args.putLong(Constants.ARG_DATE_MILLIS, dateMillis);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAddMealBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dateMillis = requireArguments().getLong(
                Constants.ARG_DATE_MILLIS, DateUtil.todayUtcMillis());

        // toolbar title shows which date we're adding to, e.g. "Add meal to Mon, Mar 9"
        binding.toolbar.setTitle(getString(
                R.string.add_meal_title, DateUtil.formatShortDate(dateMillis)));
        binding.toolbar.setNavigationOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        viewModel = new ViewModelProvider(this).get(AddMealViewModel.class);
        stateRenderer = new StateRenderer(binding.stateView, binding.recyclerCategories);

        adapter = new CategoryAdapter(category ->
                ((MainActivity) requireActivity()).openAddMealMeals(
                        dateMillis,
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

    // validate search field, then push the add-meal meals screen in search mode
    private void submitSearch() {
        String query = binding.searchEditText.getText() == null
                ? "" : binding.searchEditText.getText().toString().trim();
        if (TextUtils.isEmpty(query)) {
            binding.searchInputLayout.setError(getString(R.string.add_meal_search_hint));
            return;
        }
        binding.searchInputLayout.setError(null);
        hideKeyboard();
        ((MainActivity) requireActivity()).openAddMealMeals(
                dateMillis,
                MealsViewModel.Mode.SEARCH,
                query,
                query);
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager)
                requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.searchEditText.getWindowToken(), 0);
        }
    }

    // mirrors BrowseFragment.render() — one case per uistate status
    private void render(UiState<List<CategoryDto>> state) {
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
