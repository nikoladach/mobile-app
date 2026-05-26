package com.foodis.recipies.ui.meals;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.foodis.recipies.R;
import com.foodis.recipies.data.model.MealDto;
import com.foodis.recipies.databinding.FragmentMealsBinding;
import com.foodis.recipies.ui.MainActivity;
import com.foodis.recipies.utils.Constants;
import com.foodis.recipies.utils.SettingsUtils;
import com.foodis.recipies.utils.StateRenderer;
import com.foodis.recipies.utils.UiState;

import java.util.List;

/**
 * Meals list screen. Displays either:
 *   - all meals in a given category, or
 *   - results from a search query.
 *
 * Layout: a 2-column grid of meal cards (each card = image + name).
 *
 * The mode/argument/title come in through the Fragment's
 * {@link android.os.Bundle arguments}, created by {@link #newInstance}.
 * That's the standard, configuration-change-safe way to pass parameters
 * to a Fragment — DO NOT pass them through a constructor, because the
 * system re-creates Fragments using their default constructor.
 */
public class MealsFragment extends Fragment {

    private FragmentMealsBinding binding;
    private MealsViewModel viewModel;
    private MealAdapter adapter;
    private StateRenderer stateRenderer;

    /**
     * Factory used by MainActivity to create the Fragment with the right
     * arguments already attached.
     */
    public static MealsFragment newInstance(MealsViewModel.Mode mode, String argument, String title) {
        MealsFragment fragment = new MealsFragment();
        Bundle args = new Bundle();
        // ARG_MODE / ARG_CATEGORY / ARG_TITLE all live in Constants, so
        // a typo on either the put-side or the get-side won't compile.
        args.putString(Constants.ARG_MODE, mode.name());
        args.putString(Constants.ARG_CATEGORY, argument);
        args.putString(Constants.ARG_TITLE, title);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMealsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Read the arguments passed in by newInstance(). requireArguments()
        // throws if they're missing — but they always exist because
        // newInstance is the only public construction path.
        Bundle args = requireArguments();
        MealsViewModel.Mode mode = MealsViewModel.Mode.valueOf(args.getString(Constants.ARG_MODE));
        String argument = args.getString(Constants.ARG_CATEGORY);
        String title = args.getString(Constants.ARG_TITLE);

        // Toolbar: title + a back arrow that just pops the back stack.
        binding.toolbar.setTitle(title);
        binding.toolbar.setNavigationOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        viewModel = new ViewModelProvider(this).get(MealsViewModel.class);
        stateRenderer = new StateRenderer(binding.stateView, binding.recyclerMeals);

        // RecyclerView with a 2-column grid layout — feels more
        // "cookbook" than a tall single column.
        adapter = new MealAdapter(meal ->
                ((MainActivity) requireActivity()).openDetail(meal.getIdMeal()));
        binding.recyclerMeals.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.recyclerMeals.setHasFixedSize(true);
        binding.recyclerMeals.setAdapter(adapter);

        stateRenderer.setRetryListener(v -> viewModel.load());
        stateRenderer.setSettingsListener(v -> SettingsUtils.openWifiSettings(requireContext()));

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
        viewModel.start(mode, argument);
    }

    /** Same shape as BrowseFragment.render() — one case per UiState status. */
    private void render(UiState<List<MealDto>> state) {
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
        binding.recyclerMeals.setAdapter(null);
        binding = null;
    }
}
