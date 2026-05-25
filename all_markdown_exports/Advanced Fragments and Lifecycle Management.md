# Advanced Fragments and Lifecycle Management


# Page 1

Advanced Fragments and Lifecycle ManagementTable of Contents1. [Fragment Lifecycle Deep Dive ]()2. [Fragment Lifecycle vs Activity Lifecycle ]()3. [Fragment State Management ]()4. [Advanced Fragment Transactions ]()5. [Fragment Communication Patterns ]()6. [Nested Fragments ]()7. [DialogFragments ]()8. [BottomSheetDialogFragments ]()9. [Fragment Lifecycle Edge Cases ]()10. [Summary ]()Fragment Lifecycle Deep DiveUnderstanding Fragment Lifecycle StatesBefore diving into methods, let's understand the **states ** a Fragment can be in:
```INITIALIZED → CREATED → STARTED → RESUMED → DESTROYED
```
**Think about this scenario: ** You have a Fragment in a ViewPager. When you swipe to another page, what happens to the first Fragment?<details><summary>Consider the lifecycle transitions...</summary>
**Answer: ** It doesn't get destroyed! It goes:


# Page 2

RESUMED → STARTED (onPause called)Stays in STARTED state (still created, view exists)When you swipe back: STARTED → RESUMED (onResume called)
**Key Insight: ** Fragments can stay in CREATED or STARTED state for a long time without being destroyed. This is different from Activities!</details>Complete Fragment Lifecycle Diagram
```┌─────────────────────────────────────────────────┐│                   Fragment                       ││                   Created                        │└───────────────────┬─────────────────────────────┘                    │                    ▼            ┌──────────────┐            │  onAttach()  │ ← Fragment attached to Activity            └──────┬───────┘                   │                   ▼            ┌──────────────┐            │  onCreate()  │ ← Fragment instance created            └──────┬───────┘                   │                   ▼         ┌────────────────────┐         │ onCreateView()     │ ← Inflate layout, CREATE view hierarchy         └──────┬─────────────┘                │                ▼         ┌────────────────────┐         │ onViewCreated()    │ ← View hierarchy created, safe to use views         └──────┬─────────────┘                │                ▼         ┌────────────────────┐         │onViewStateRestored()│ ← Saved view state restored         └──────┬─────────────┘                │


# Page 3

                ▼         ┌────────────────────┐         │    onStart()       │ ← Fragment visible         └──────┬─────────────┘                │                ▼         ┌────────────────────┐         │    onResume()      │ ← Fragment interactive         └──────┬─────────────┘                │         ┌──────▼─────────┐         │    ACTIVE      │         │   Fragment     │         └──────┬─────────┘                │                ▼         ┌────────────────────┐         │    onPause()       │ ← Fragment losing focus         └──────┬─────────────┘                │                ▼         ┌────────────────────┐         │    onStop()        │ ← Fragment no longer visible         └──────┬─────────────┘                │                ▼         ┌────────────────────┐         │ onDestroyView()    │ ← View hierarchy DESTROYED (important!)         └──────┬─────────────┘                │                ▼         ┌────────────────────┐         │   onDestroy()      │ ← Fragment instance destroyed         └──────┬─────────────┘                │                ▼         ┌────────────────────┐         │   onDetach()       │ ← Fragment detached from Activity         └────────────────────┘
```Detailed Lifecycle Method Explanations


# Page 4

```javapublic class LifecycleDetailFragment extends Fragment {    private static final String TAG = "LifecycleDetail";        // 1. ATTACH - Fragment associated with Activity    @Override    public void onAttach(@NonNull Context context) {        super.onAttach(context);        Log.d(TAG, "onAttach() - Fragment attached to Activity");                // You can get Activity reference here        Activity activity = requireActivity();                // Set up communication with Activity if needed        // But be careful - Activity's onCreate not called yet!    }        // 2. CREATE - Fragment instance created    @Override    public void onCreate(@Nullable Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        Log.d(TAG, "onCreate() - Fragment instance created");                // Initialize fragment-level components        // Parse arguments from Bundle        if (getArguments() != null) {            String data = getArguments().getString("key");        }                // Restore saved instance state        if (savedInstanceState != null) {            // Restore non-view state        }                // NOTE: Views don't exist yet! Don't try to access them.    }        // 3. CREATE VIEW - Inflate layout    @Nullable    @Override    public View onCreateView(@NonNull LayoutInflater inflater,                            @Nullable ViewGroup container,


# Page 5

                            @Nullable Bundle savedInstanceState) {        Log.d(TAG, "onCreateView() - Inflating layout");                // Inflate the layout for this fragment        View view = inflater.inflate(R.layout.fragment_example, container, false);                // DON'T initialize views here - use onViewCreated instead        // The view hierarchy isn't fully set up yet                return view;    }        // 4. VIEW CREATED - View hierarchy complete    @Override    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {        super.onViewCreated(view, savedInstanceState);        Log.d(TAG, "onViewCreated() - View hierarchy ready");                // NOW it's safe to find and initialize views        TextView textView = view.findViewById(R.id.textView);        Button button = view.findViewById(R.id.button);                button.setOnClickListener(v -> {            textView.setText("Clicked!");        });                // Set up RecyclerView, ViewPager, etc.    }        // 5. VIEW STATE RESTORED - Saved view state applied    @Override    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {        super.onViewStateRestored(savedInstanceState);        Log.d(TAG, "onViewStateRestored() - View state restored");                // View state (like EditText content) has been restored        // This is called AFTER onViewCreated    }        // 6. START - Fragment visible    @Override


# Page 6

    public void onStart() {        super.onStart();        Log.d(TAG, "onStart() - Fragment visible");                // Fragment is visible but might not be in foreground        // Register broadcast receivers        // Start animations that should run when visible    }        // 7. RESUME - Fragment interactive    @Override    public void onResume() {        super.onResume();        Log.d(TAG, "onResume() - Fragment interactive");                // Fragment is in foreground and interactive        // Resume paused operations        // Start camera preview        // Resume game    }        // 8. PAUSE - Fragment losing focus    @Override    public void onPause() {        super.onPause();        Log.d(TAG, "onPause() - Fragment losing focus");                // User is leaving (might return quickly)        // Pause operations        // Save draft data        // Don't do heavy work - be FAST!    }        // 9. STOP - Fragment no longer visible    @Override    public void onStop() {        super.onStop();        Log.d(TAG, "onStop() - Fragment no longer visible");                // Fragment not visible        // Unregister receivers        // Stop animations        // Save data


# Page 7

    }        // 10. DESTROY VIEW - View hierarchy destroyed    @Override    public void onDestroyView() {        super.onDestroyView();        Log.d(TAG, "onDestroyView() - View destroyed");                // CRITICAL: Clean up view references to prevent memory leaks!        // This is called when fragment is on back stack        // Fragment instance still exists, but views are destroyed                // If using View Binding:        // binding = null;    }        // 11. DESTROY - Fragment instance destroyed    @Override    public void onDestroy() {        super.onDestroy();        Log.d(TAG, "onDestroy() - Fragment destroyed");                // Final cleanup        // Cancel background tasks        // Close database connections    }        // 12. DETACH - Fragment detached from Activity    @Override    public void onDetach() {        super.onDetach();        Log.d(TAG, "onDetach() - Fragment detached");                // Fragment no longer associated with Activity        // Clear Activity references    }        // SAVE STATE - Called before potential destruction    @Override    public void onSaveInstanceState(@NonNull Bundle outState) {        super.onSaveInstanceState(outState);        Log.d(TAG, "onSaveInstanceState() - Saving state");        


# Page 8

        // Save fragment state (not view state)        outState.putString("data", someData);                // View state is saved automatically    }}
```Critical Lifecycle Distinctions
**Question: ** What's the difference between `onDestroyView() ` and `onDestroy() `?<details><summary>This is crucial - think about back stack...</summary>
**onDestroyView(): **View hierarchy destroyedFragment instance STILL EXISTSCalled when fragment added to back stackMust release view references here!
**onDestroy(): **Fragment instance destroyedFragment completely removedNot called when on back stack
**Real Example: **
```java// Fragment A displayed// Replace with Fragment B, add to back stack// Result:// Fragment A: onPause() → onStop() → onDestroyView()// Fragment A onDestroy() NOT called!// Fragment A instance still in memory// Press back button// Fragment A: onCreateView() → onViewCreated() → onStart() → onResume()// Views recreated, but same fragment instance!
```


# Page 9

</details>Fragment Lifecycle vs Activity LifecycleSide-by-Side Comparison
```Activity Lifecycle              Fragment Lifecycle                                                                onAttach()                                ↓                                onCreate()                                ↓onCreate()                      onCreateView()                                ↓                                onViewCreated()                                ↓                                onViewStateRestored()↓                               ↓onStart()                       onStart()↓                               ↓onResume()                      onResume()↓                               ↓[ACTIVE]                        [ACTIVE]↓                               ↓onPause()                       onPause()↓                               ↓onStop()                        onStop()                                ↓                                onDestroyView()  ← Fragment-specific!                                ↓onDestroy()                     onDestroy()                                ↓                                onDetach()  ← Fragment-specific!
```Lifecycle Synchronization


# Page 10

**Important: ** Fragment lifecycle is synchronized with its host Activity:
```java// When Activity goes through lifecycle, fragments follow:Activity.onCreate()  └→ Fragment.onAttach()  └→ Fragment.onCreate()  └→ Fragment.onCreateView()  └→ Fragment.onViewCreated()Activity.onStart()  └→ Fragment.onStart()Activity.onResume()  └→ Fragment.onResume()// And so on...
```
**Challenge: ** What happens to Fragment lifecycle when Activity is rotated?<details><summary>Trace through the lifecycle...</summary>
**During Rotation: **1. Activity.onPause()2. Fragment.onPause()3. Activity.onStop()4. Fragment.onStop()5. Fragment.onDestroyView()6. Fragment.onDestroy()7. Fragment.onDetach()8. Activity.onDestroy()
**Then Activity recreated: **1. Activity.onCreate()2. Fragment.onAttach() (new instance or restored)3. Fragment.onCreate()


# Page 11

4. Fragment.onCreateView()5. Fragment.onViewCreated()6. Activity.onStart()7. Fragment.onStart()8. Activity.onResume()9. Fragment.onResume()
**Note: ** FragmentManager handles recreation automatically!</details>Fragment State ManagementSaving and Restoring State
```javapublic class StateManagementFragment extends Fragment {    private String userName;    private int score;    private boolean isLoggedIn;        @Override    public void onCreate(@Nullable Bundle savedInstanceState) {        super.onCreate(savedInstanceState);                if (savedInstanceState != null) {            // Restore fragment state            userName = savedInstanceState.getString("userName");            score = savedInstanceState.getInt("score");            isLoggedIn = savedInstanceState.getBoolean("isLoggedIn");        } else {            // First time creation            userName = "";            score = 0;            isLoggedIn = false;        }    }    


# Page 12

    @Override    public void onSaveInstanceState(@NonNull Bundle outState) {        super.onSaveInstanceState(outState);                // Save fragment state        outState.putString("userName", userName);        outState.putInt("score", score);        outState.putBoolean("isLoggedIn", isLoggedIn);    }}
```View State vs Fragment State
**Understanding the Difference: **
```javapublic class StateTypesFragment extends Fragment {        // FRAGMENT STATE - Saved in onSaveInstanceState    private String userId;  // Business data    private int currentPage;  // App state        // VIEW STATE - Saved automatically    EditText nameInput;  // Text content saved automatically    CheckBox termsCheckbox;  // Checked state saved automatically        @Override    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {        super.onViewCreated(view, savedInstanceState);                nameInput = view.findViewById(R.id.nameInput);        termsCheckbox = view.findViewById(R.id.termsCheckbox);                // View state restored automatically after this method    }        @Override    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {        super.onViewStateRestored(savedInstanceState);        


# Page 13

        // NOW view state is restored        // nameInput already has its text back        // termsCheckbox already has its checked state                // Use restored view state if needed        String enteredName = nameInput.getText().toString();    }        @Override    public void onSaveInstanceState(@NonNull Bundle outState) {        super.onSaveInstanceState(outState);                // Save FRAGMENT state (not view state)        outState.putString("userId", userId);        outState.putInt("currentPage", currentPage);                // Don't need to save EditText text - automatic!        // Don't need to save CheckBox state - automatic!    }}
```Using ViewModel for State (Recommended)
```javapublic class UserViewModel extends ViewModel {    private MutableLiveData<String> userName = new MutableLiveData<>();    private MutableLiveData<Integer> score = new MutableLiveData<>();        public LiveData<String> getUserName() { return userName; }    public LiveData<Integer> getScore() { return score; }        public void setUserName(String name) { userName.setValue(name); }    public void setScore(int s) { score.setValue(s); }}public class ModernStateFragment extends Fragment {    private UserViewModel viewModel;        @Override    public void onCreate(@Nullable Bundle savedInstanceState) {        super.onCreate(savedInstanceState);


# Page 14

                // ViewModel survives configuration changes automatically!        viewModel = new ViewModelProvider(this).get(UserViewModel.class);    }        @Override    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {        super.onViewCreated(view, savedInstanceState);                TextView nameText = view.findViewById(R.id.nameText);        TextView scoreText = view.findViewById(R.id.scoreText);                // Observe data        viewModel.getUserName().observe(getViewLifecycleOwner(), name -> {            nameText.setText(name);        });                viewModel.getScore().observe(getViewLifecycleOwner(), score -> {            scoreText.setText(String.valueOf(score));        });    }}
```
**Why ViewModel? **Survives configuration changes (rotation)No need for onSaveInstanceState for UI stateCleaner architectureEasier testingAdvanced Fragment TransactionsUnderstanding Transaction Animations
```javagetSupportFragmentManager()    .beginTransaction()


# Page 15

    .setCustomAnimations(        R.anim.slide_in_right,   // enter animation        R.anim.slide_out_left,   // exit animation        R.anim.slide_in_left,    // pop enter (when pressing back)        R.anim.slide_out_right   // pop exit (when pressing back)    )    .replace(R.id.container, new DetailFragment())    .addToBackStack(null)    .commit();
```
**Animation Timing: **
```Forward navigation:  Old Fragment: slide_out_left  New Fragment: slide_in_rightBack button:  Old Fragment: slide_out_right  New Fragment: slide_in_left
```Transaction Options
```javaFragmentTransaction transaction = getSupportFragmentManager().beginTransaction();// Reorderingtransaction.setReorderingAllowed(true);  // Optimize back stack operations// Transitiontransaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE);// Custom animationstransaction.setCustomAnimations(enter, exit, popEnter, popExit);// Add to back stack with nametransaction.addToBackStack("detail_fragment");// Replace or addtransaction.replace(R.id.container, fragment);  // Removes existing


# Page 16

transaction.add(R.id.container, fragment);      // Adds alongside existing// Commit optionstransaction.commit();                  // Asynchronous, might lose statetransaction.commitNow();              // Synchronous, can't use back stacktransaction.commitAllowingStateLoss(); // Dangerous! Avoid if possible
```Postponing Fragment Transitions
**For smooth transitions with images: **
```javapublic class ImageFragment extends Fragment {        @Override    public void onCreate(@Nullable Bundle savedInstanceState) {        super.onCreate(savedInstanceState);                // Postpone transition until image is loaded        postponeEnterTransition();    }        @Override    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {        super.onViewCreated(view, savedInstanceState);                ImageView imageView = view.findViewById(R.id.imageView);                // Load image        Glide.with(this)            .load(imageUrl)            .listener(new RequestListener<Drawable>() {                @Override                public boolean onResourceReady(Drawable resource, Object model,                                              Target<Drawable> target,                                               DataSource dataSource,                                              boolean isFirstResource) {                    // Image loaded - start transition                    startPostponedEnterTransition();


# Page 17

                    return false;                }                                @Override                public boolean onLoadFailed(@Nullable GlideException e, Object model,                                           Target<Drawable> target,                                            boolean isFirstResource) {                    // Failed - start anyway                    startPostponedEnterTransition();                    return false;                }            })            .into(imageView);    }}
```Fragment Communication PatternsPattern 1: Shared ViewModel (Recommended)
```java// Shared between fragments in same Activitypublic class SharedViewModel extends ViewModel {    private final MutableLiveData<String> selectedItem = new MutableLiveData<>();        public void selectItem(String item) {        selectedItem.setValue(item);    }        public LiveData<String> getSelectedItem() {        return selectedItem;    }}// Fragment A - Sends datapublic class ListFragment extends Fragment {


# Page 18

    private SharedViewModel viewModel;        @Override    public void onCreate(@Nullable Bundle savedInstanceState) {        super.onCreate(savedInstanceState);                // Scope to Activity        viewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);    }        private void onItemClick(String item) {        viewModel.selectItem(item);    }}// Fragment B - Receives datapublic class DetailFragment extends Fragment {    private SharedViewModel viewModel;        @Override    public void onCreate(@Nullable Bundle savedInstanceState) {        super.onCreate(savedInstanceState);                // Same instance as Fragment A!        viewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);    }        @Override    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {        super.onViewCreated(view, savedInstanceState);                TextView detailText = view.findViewById(R.id.detailText);                viewModel.getSelectedItem().observe(getViewLifecycleOwner(), item -> {            detailText.setText(item);        });    }}
```


# Page 19

Pattern 2: Fragment Result API (Sibling Communication)
```java// Fragment A - Sets resultpublic class SenderFragment extends Fragment {        private void sendResult() {        Bundle result = new Bundle();        result.putString("selected_item", "Item 123");                // Set result for "request_key"        getParentFragmentManager().setFragmentResult("request_key", result);    }}// Fragment B - Receives resultpublic class ReceiverFragment extends Fragment {        @Override    public void onCreate(@Nullable Bundle savedInstanceState) {        super.onCreate(savedInstanceState);                // Listen for result        getParentFragmentManager().setFragmentResultListener(            "request_key",            this,            (requestKey, result) -> {                String selectedItem = result.getString("selected_item");                updateUI(selectedItem);            }        );    }        private void updateUI(String item) {        // Update UI with received data    }}
```Pattern 3: Interface Callback (Fragment to Activity)
```java


# Page 20

// Fragmentpublic class CallbackFragment extends Fragment {        public interface OnDataSelectedListener {        void onDataSelected(String data);    }        private OnDataSelectedListener listener;        @Override    public void onAttach(@NonNull Context context) {        super.onAttach(context);                if (context instanceof OnDataSelectedListener) {            listener = (OnDataSelectedListener) context;        } else {            throw new RuntimeException(context.toString()                + " must implement OnDataSelectedListener");        }    }        private void selectData(String data) {        if (listener != null) {            listener.onDataSelected(data);        }    }        @Override    public void onDetach() {        super.onDetach();        listener = null;  // Prevent memory leak    }}// Activitypublic class HostActivity extends AppCompatActivity     implements CallbackFragment.OnDataSelectedListener {        @Override    public void onDataSelected(String data) {        // Handle data from fragment        DetailFragment detailFragment = (DetailFragment)             


# Page 21

getSupportFragmentManager().findFragmentById(R.id.detailContainer);                if (detailFragment != null) {            detailFragment.updateDetail(data);        }    }}
```Nested FragmentsUsing Child Fragment Manager
```javapublic class ParentFragment extends Fragment {        @Override    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {        super.onViewCreated(view, savedInstanceState);                // Add child fragment        if (savedInstanceState == null) {            ChildFragment childFragment = new ChildFragment();                        // Use getChildFragmentManager() for nested fragments!            getChildFragmentManager()                .beginTransaction()                .add(R.id.childContainer, childFragment)                .commit();        }    }}public class ChildFragment extends Fragment {        private void navigateFromChild() {        // To replace child fragment        getParentFragmentManager()  // Parent's child manager


# Page 22

            .beginTransaction()            .replace(R.id.childContainer, new AnotherChildFragment())            .addToBackStack(null)            .commit();    }        private void communicateWithParent() {        // Access parent fragment        Fragment parent = getParentFragment();        if (parent instanceof ParentFragment) {            ((ParentFragment) parent).someMethod();        }    }}
```
**Critical: ** Always use `getChildFragmentManager() ` for nested fragments, not 
`getParentFragmentManager() ` or Activity's fragment manager!ViewPager with Nested Fragments
```javapublic class TabHostFragment extends Fragment {        @Override    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {        super.onViewCreated(view, savedInstanceState);                ViewPager2 viewPager = view.findViewById(R.id.viewPager);        TabLayout tabLayout = view.findViewById(R.id.tabLayout);                // Use child fragment manager!        FragmentStateAdapter adapter = new FragmentStateAdapter(this) {            @NonNull            @Override            public Fragment createFragment(int position) {                switch (position) {                    case 0: return new Tab1Fragment();                    case 1: return new Tab2Fragment();                    case 2: return new Tab3Fragment();                    default: return new Tab1Fragment();


# Page 23

                }            }                        @Override            public int getItemCount() {                return 3;            }        };                viewPager.setAdapter(adapter);                new TabLayoutMediator(tabLayout, viewPager,            (tab, position) -> {                tab.setText("Tab " + (position + 1));            }        ).attach();    }}
```DialogFragmentsBasic DialogFragment
```javapublic class ConfirmDialogFragment extends DialogFragment {        public interface ConfirmDialogListener {        void onDialogPositiveClick(DialogFragment dialog);        void onDialogNegativeClick(DialogFragment dialog);    }        private ConfirmDialogListener listener;        public static ConfirmDialogFragment newInstance(String title, String message) {        ConfirmDialogFragment fragment = new ConfirmDialogFragment();        Bundle args = new Bundle();        args.putString("title", title);


# Page 24

        args.putString("message", message);        fragment.setArguments(args);        return fragment;    }        @Override    public void onAttach(@NonNull Context context) {        super.onAttach(context);                try {            listener = (ConfirmDialogListener) context;        } catch (ClassCastException e) {            throw new ClassCastException(context.toString()                + " must implement ConfirmDialogListener");        }    }        @NonNull    @Override    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {        String title = getArguments() != null ?             getArguments().getString("title") : "Confirm";        String message = getArguments() != null ?             getArguments().getString("message") : "";                AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());        builder.setTitle(title)            .setMessage(message)            .setPositiveButton("OK", (dialog, id) -> {                if (listener != null) {                    listener.onDialogPositiveClick(this);                }            })            .setNegativeButton("Cancel", (dialog, id) -> {                if (listener != null) {                    listener.onDialogNegativeClick(this);                }            });                return builder.create();    }}


# Page 25

// Usage in Activitypublic class MainActivity extends AppCompatActivity     implements ConfirmDialogFragment.ConfirmDialogListener {        private void showDialog() {        ConfirmDialogFragment dialog = ConfirmDialogFragment.newInstance(            "Delete Item",            "Are you sure you want to delete this item?"        );        dialog.show(getSupportFragmentManager(), "confirm_dialog");    }        @Override    public void onDialogPositiveClick(DialogFragment dialog) {        // Handle positive button        deleteItem();    }        @Override    public void onDialogNegativeClick(DialogFragment dialog) {        // Handle negative button    }}
```Custom DialogFragment Layout
```javapublic class CustomDialogFragment extends DialogFragment {        @Nullable    @Override    public View onCreateView(@NonNull LayoutInflater inflater,                            @Nullable ViewGroup container,                            @Nullable Bundle savedInstanceState) {        // Use custom layout instead of AlertDialog        return inflater.inflate(R.layout.dialog_custom, container, false);    }        @Override    public void onViewCreated(@NonNull View view, @Nullable Bundle 


# Page 26

savedInstanceState) {        super.onViewCreated(view, savedInstanceState);                EditText nameInput = view.findViewById(R.id.nameInput);        Button saveButton = view.findViewById(R.id.saveButton);        Button cancelButton = view.findViewById(R.id.cancelButton);                saveButton.setOnClickListener(v -> {            String name = nameInput.getText().toString();            // Send result back            Bundle result = new Bundle();            result.putString("name", name);            getParentFragmentManager().setFragmentResult("dialog_result", result);            dismiss();        });                cancelButton.setOnClickListener(v -> dismiss());    }        @Override    public void onStart() {        super.onStart();                // Make dialog full width        Dialog dialog = getDialog();        if (dialog != null && dialog.getWindow() != null) {            dialog.getWindow().setLayout(                ViewGroup.LayoutParams.MATCH_PARENT,                ViewGroup.LayoutParams.WRAP_CONTENT            );        }    }}
```BottomSheetDialogFragmentsBasic BottomSheet


# Page 27

```javapublic class BottomSheetFragment extends BottomSheetDialogFragment {        @Nullable    @Override    public View onCreateView(@NonNull LayoutInflater inflater,                            @Nullable ViewGroup container,                            @Nullable Bundle savedInstanceState) {        return inflater.inflate(R.layout.bottom_sheet_layout, container, false);    }        @Override    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {        super.onViewCreated(view, savedInstanceState);                view.findViewById(R.id.option1).setOnClickListener(v -> {            // Handle option 1            dismiss();        });                view.findViewById(R.id.option2).setOnClickListener(v -> {            // Handle option 2            dismiss();        });    }}// UsageBottomSheetFragment bottomSheet = new BottomSheetFragment();bottomSheet.show(getSupportFragmentManager(), "bottom_sheet");
```Persistent BottomSheet
```javapublic class PersistentBottomSheetFragment extends BottomSheetDialogFragment {        @Override    public void onViewCreated(@NonNull View view, @Nullable Bundle 


# Page 28

savedInstanceState) {        super.onViewCreated(view, savedInstanceState);                // Make it persistent (can't dismiss by dragging down)        BottomSheetBehavior<View> behavior = BottomSheetBehavior.from((View) view.getParent());        behavior.setHideable(false);        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);                // Listen to state changes        behavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {            @Override            public void onStateChanged(@NonNull View bottomSheet, int newState) {                // Handle state change            }                        @Override            public void onSlide(@NonNull View bottomSheet, float slideOffset) {                // Handle sliding            }        });    }}
```Fragment Lifecycle Edge CasesCase 1: Fragment in ViewPager
```java// Fragment lifecycle in ViewPager:// When you swipe to another page:onPause() called(Fragment stays in STARTED state, views exist)// When you swipe back:


# Page 29

onResume() called(Same fragment instance, same views)// Key Point: onDestroyView() NOT called when switching pages!
```Case 2: Fragment on Back Stack
```java// Replace Fragment A with Fragment B, add to back stack:Fragment A: onPause() → onStop() → onDestroyView()// Fragment A instance still exists!// Fragment A onDestroy() NOT calledFragment B: onAttach() → onCreate() → ... → onResume()// Press back:Fragment B: onPause() → onStop() → onDestroyView() → onDestroy() → onDetach()Fragment A: onCreateView() → onViewCreated() → onStart() → onResume()// Fragment A views recreated, but same instance!
```Case 3: Configuration Change
```java// Device rotated:All fragments: onPause() → onStop() → onDestroyView() → onDestroy() → onDetach()// Fragment instances destroyed// After rotation:FragmentManager automatically recreates fragments:All fragments: onAttach() → onCreate() → ... → onResume()// New instances, but state restored
```Case 4: Fragment Retained During Config Change
```java@Override


# Page 30

public void onCreate(@Nullable Bundle savedInstanceState) {    super.onCreate(savedInstanceState);        // Retain this fragment during config changes    setRetainInstance(true);  // Deprecated but still works}// During rotation:onPause() → onStop() → onDestroyView()// Fragment instance NOT destroyed!// onCreate() NOT called after rotation// After rotation:onCreateView() → onViewCreated() → onStart() → onResume()// Same fragment instance, new views// Better alternative: Use ViewModel instead!
```Case 5: Fragment Replaced Without Back Stack
```java// Replace Fragment A with Fragment B, NO back stack:Fragment A: onPause() → onStop() → onDestroyView() → onDestroy() → onDetach()Fragment B: onAttach() → onCreate() → ... → onResume()// Press back:// Exits Activity (Fragment A is gone forever)
```Memory Leak Prevention
```javapublic class LeakSafeFragment extends Fragment {    private Handler handler;    private Runnable runnable;        @Override    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {        super.onViewCreated(view, savedInstanceState);


# Page 31

                TextView textView = view.findViewById(R.id.textView);                handler = new Handler();        runnable = () -> {            // Potential leak: Fragment might be destroyed but handler still runs            if (isAdded() && getView() != null) {  // Safety check                textView.setText("Updated");            }        };                handler.postDelayed(runnable, 5000);    }        @Override    public void onDestroyView() {        super.onDestroyView();                // CRITICAL: Cancel callbacks to prevent leak        if (handler != null) {            handler.removeCallbacks(runnable);        }    }}
```SummaryCore Lifecycle Concepts1. **Fragment Lifecycle States **INITIALIZED → CREATED → STARTED → RESUMED → DESTROYEDFragments can stay in CREATED/STARTED without RESUMED2. **Critical Lifecycle Methods **onAttach() - Fragment attached to ActivityonCreate() - Fragment instance created


# Page 32

onCreateView() - Inflate layoutonViewCreated() - View hierarchy ready (use this!)onDestroyView() - Views destroyed (clean up here!)onDestroy() - Fragment destroyed3. **Fragment vs Activity **Fragment has more lifecycle methodsonDestroyView() vs onDestroy()Fragment lifecycle tied to Activity4. **State Management **Use ViewModel for UI state (recommended)Use onSaveInstanceState() for fragment stateView state saved automatically5. **Communication Patterns **Shared ViewModel (best)Fragment Result APIInterface callbacksNever direct fragment referencesQuick Reference
**Fragment Lifecycle Order: **
```onAttach → onCreate → onCreateView → onViewCreated → onViewStateRestored → onStart → onResume →[ACTIVE] →onPause → onStop → onDestroyView → onDestroy → onDetach
```
**Memory Leak Prevention: **
```java@Overridepublic void onDestroyView() {    super.onDestroyView();        // Clean up references


# Page 33

    binding = null;        // Cancel callbacks    handler.removeCallbacks(runnable);        // Unregister listeners    someObject.removeListener(listener);}
```
**End of Advanced Fragments Section **