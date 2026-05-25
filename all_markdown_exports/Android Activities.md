# Android Activities


# Page 1

Android ActivitiesTable of Contents1. [Activity Lifecycle Deep Dive ]()2. [Starting Activities and Navigation ]()3. [Passing Data Between Activities ]()4. [Activity Results ]()5. [Activity Launch Modes ]()6. [Task Management ]()7. [Activity Transitions ]()8. [Summary ]()Activity Lifecycle Deep DiveUnderstanding the Activity LifecycleBefore we dive into the code, let's think about this:
**Question: ** When you open an app, rotate your phone, press home, then come back - what happens to the app each time? Does it stay in memory? Does it restart?The Activity lifecycle is fundamental to Android development. Every Activity goes through a series of states from creation to destruction.The Complete Lifecycle Diagram
```                     ┌─────────────┐                     │   Launched  │                     └──────┬──────┘                            │


# Page 2

                            ▼                     ┌─────────────┐                     │  onCreate() │ ◄───────┐                     └──────┬──────┘         │                            │                │                            ▼                │                     ┌─────────────┐         │                     │  onStart()  │ ◄───┐   │                     └──────┬──────┘     │   │                            │            │   │                            ▼            │   │                     ┌─────────────┐     │   │                     │ onResume()  │     │   │ Configuration                     └──────┬──────┘     │   │ Change                            │            │   │                    ┌───────▼────────┐   │   │                    │    Activity    │   │   │                    │    Running     │   │   │                    └───────┬────────┘   │   │                            │            │   │          ┌─────────────────┼────────────┘   │          │                 │                │          │                 ▼                │          │          ┌─────────────┐         │          │          │  onPause()  │         │          │          └──────┬──────┘         │          │                 │                │          │     ┌───────────┴────────────┐   │          │     │                        │   │          │     ▼                        ▼   │          │  [Still visible]      ┌─────────────┐          │                       │  onStop()   │          │                       └──────┬──────┘          │                              │          │                    ┌─────────┴──────────┐          │                    │                    │          │                    ▼                    ▼          │             ┌─────────────┐      ┌─────────────┐          │             │ onRestart() │      │ onDestroy() │          │             └──────┬──────┘      └─────────────┘          │                    │                    │          └────────────────────┘                    ▼                                              [Destroyed]


# Page 3

```Lifecycle Methods Explained
```javapublic class LifecycleActivity extends AppCompatActivity {    private static final String TAG = "LifecycleActivity";        // Called when activity is first created    @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                Log.d(TAG, "onCreate() called");                // Initialize views        // Set up click listeners        // Restore saved state if exists                // This runs ONCE per activity instance    }        // Called when activity becomes visible    @Override    protected void onStart() {        super.onStart();        Log.d(TAG, "onStart() called");                // Start animations        // Register broadcast receivers        // Activity is now visible but not interactive    }        // Called when activity starts interacting with user    @Override    protected void onResume() {        super.onResume();        Log.d(TAG, "onResume() called");                // Start camera preview        // Resume game


# Page 4

        // Start location updates                // Activity is now in foreground and interactive    }        // Called when activity loses focus    @Override    protected void onPause() {        super.onPause();        Log.d(TAG, "onPause() called");                // Pause animations        // Save draft data        // Stop camera preview                // User is leaving - might come back quickly        // Be FAST here - user is waiting!    }        // Called when activity is no longer visible    @Override    protected void onStop() {        super.onStop();        Log.d(TAG, "onStop() called");                // Release resources        // Unregister broadcast receivers        // Save larger data sets                // Activity is in background - might be killed    }        // Called before activity is destroyed    @Override    protected void onDestroy() {        super.onDestroy();        Log.d(TAG, "onDestroy() called");                // Final cleanup        // Close database connections        // Cancel background tasks                // Activity is about to be destroyed


# Page 5

    }        // Called when returning from stopped state    @Override    protected void onRestart() {        super.onRestart();        Log.d(TAG, "onRestart() called");                // Called after onStop(), before onStart()        // Activity is restarting    }}
```Lifecycle Scenarios - Test Your Understanding
**Scenario 1: User Opens Your App **
```What happens? Think about it before looking at the answer...Answer:onCreate() → onStart() → onResume()
```
**Scenario 2: User Presses Home Button **
```What happens? Your activity is still in memory...Answer:onPause() → onStop()(Activity moved to background but not destroyed)
```
**Scenario 3: User Returns to Your App **
```What happens? The activity was stopped but still in memory...Answer:onRestart() → onStart() → onResume()
```


# Page 6

**Scenario 4: User Rotates Device **
```What happens? This is important - think carefully...Answer:onPause() → onStop() → onDestroy() → onCreate() → onStart() → onResume()(Complete recreation! State must be saved/restored)
```
**Scenario 5: Dialog Appears Over Activity **
```What happens? Activity is still visible underneath...Answer:onPause() only(Activity visible but not focused)
```
**Practice Exercise: ** Open LogCat and watch your app's lifecycle. What happens when you:1. Start the app2. Press home3. Reopen the app4. Rotate the screen5. Press back buttonPractical Lifecycle Example
```javapublic class MusicPlayerActivity extends AppCompatActivity {    private MediaPlayer mediaPlayer;    private TextView songTitle;    private boolean isPlaying = false;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_music_player);                songTitle = findViewById(R.id.songTitle);        Button playButton = findViewById(R.id.playButton);


# Page 7

                // Initialize media player        mediaPlayer = MediaPlayer.create(this, R.raw.song);                playButton.setOnClickListener(v -> togglePlayback());                // Restore state if activity was recreated        if (savedInstanceState != null) {            isPlaying = savedInstanceState.getBoolean("isPlaying", false);            int position = savedInstanceState.getInt("position", 0);                        if (mediaPlayer != null) {                mediaPlayer.seekTo(position);                if (isPlaying) {                    mediaPlayer.start();                }            }        }    }        @Override    protected void onPause() {        super.onPause();                // User is leaving - pause music        if (mediaPlayer != null && mediaPlayer.isPlaying()) {            mediaPlayer.pause();        }    }        @Override    protected void onResume() {        super.onResume();                // User returned - resume if was playing        if (isPlaying && mediaPlayer != null) {            mediaPlayer.start();        }    }        @Override    protected void onDestroy() {        super.onDestroy();


# Page 8

                // Release media player resources        if (mediaPlayer != null) {            mediaPlayer.release();            mediaPlayer = null;        }    }        @Override    protected void onSaveInstanceState(Bundle outState) {        super.onSaveInstanceState(outState);                // Save state before destruction (rotation, etc.)        outState.putBoolean("isPlaying", isPlaying);        if (mediaPlayer != null) {            outState.putInt("position", mediaPlayer.getCurrentPosition());        }    }        private void togglePlayback() {        if (mediaPlayer.isPlaying()) {            mediaPlayer.pause();            isPlaying = false;        } else {            mediaPlayer.start();            isPlaying = true;        }    }}
```
**Discussion Point: ** In the music player example above, why do we pause in `onPause() ` instead of 
`onStop() `? What's the difference in user experience?Lifecycle Best Practices
**DO: **Initialize UI in `onCreate() `Start animations/updates in `onResume() `Pause animations/updates in `onPause() `Release resources in `onDestroy() `


# Page 9

Save state in `onSaveInstanceState() `
**DON'T: **Perform long operations in lifecycle methods (blocks UI thread)Assume activity won't be destroyedLeak memory by not cleaning up in `onDestroy() `Save large data in `onSaveInstanceState() ` (use ViewModel instead)Starting Activities and NavigationBasic Activity NavigationThe most fundamental task: moving from one screen to another.
```javapublic class MainActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                Button nextButton = findViewById(R.id.nextButton);        nextButton.setOnClickListener(v -> navigateToSecondActivity());    }        private void navigateToSecondActivity() {        // Create Intent to start SecondActivity        Intent intent = new Intent(this, SecondActivity.class);        startActivity(intent);    }}
```
**What happens behind the scenes: **1. Intent created specifying target activity2. System checks if target activity is declared in manifest


# Page 10

3. New activity created and started4. Current activity moved to background (onPause → onStop)5. New activity comes to foreground (onCreate → onStart → onResume)Intent Flags for Navigation Control
```javapublic class NavigationExamples extends AppCompatActivity {        // Clear all previous activities and start new one    private void navigateToHomeAndClearStack() {        Intent intent = new Intent(this, HomeActivity.class);                // Clear entire back stack        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);        startActivity(intent);                // Now back button will exit app from HomeActivity    }        // Don't create new instance if already on top    private void navigateWithSingleTop() {        Intent intent = new Intent(this, ProfileActivity.class);        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);        startActivity(intent);                // If ProfileActivity already on top, reuses existing instance        // Calls onNewIntent() instead of onCreate()    }        // Clear everything above target activity    private void navigateAndClearAbove() {        Intent intent = new Intent(this, MainActivity.class);        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);        startActivity(intent);                // If MainActivity is in stack, everything above it is destroyed    }        // Typical login flow    private void navigateAfterLogin() {


# Page 11

        Intent intent = new Intent(this, HomeActivity.class);                // Clear login activities from stack        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);        startActivity(intent);        finish(); // Close current activity                // User cannot go back to login screen    }}
```Finishing Activities
```javapublic class FinishExamples extends AppCompatActivity {        // Simple finish    private void closeActivity() {        finish();        // Activity will be destroyed        // Returns to previous activity in stack    }        // Finish with result    private void finishWithSuccess() {        Intent resultIntent = new Intent();        resultIntent.putExtra("result", "Success");        setResult(RESULT_OK, resultIntent);        finish();    }        // Finish and remove from recents    private void finishAndRemoveTask() {        finishAndRemoveTask();        // Activity finished and removed from recent apps    }        // Finish all activities in task    private void finishAffinity() {        finishAffinity();


# Page 12

        // All activities in this task are finished        // App completely exits    }}
```Navigation Patterns
**Pattern 1: Linear Navigation **
```A → B → C → DEach screen leads to next, back button goes to previous
```
```java// Activity AstartActivity(new Intent(this, ActivityB.class));// Activity B  startActivity(new Intent(this, ActivityC.class));// Back button: D → C → B → A → Exit
```
**Pattern 2: Hub Navigation **
```       B       ↑   A → ← → C       ↓       D       Main activity (A) is hub, others return to it
```
```java// From B, C, or D - return to AIntent intent = new Intent(this, MainActivity.class);intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);startActivity(intent);
```


# Page 13

**Pattern 3: Temporary Flow **
```Main → Login → Register → MainLogin flow should not be in back stack after successful login
```
```java// After successful loginIntent intent = new Intent(this, MainActivity.class);intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);startActivity(intent);
```
**Question for Reflection: ** In your own app ideas, which navigation pattern would work best? Why?Passing Data Between ActivitiesSending Primitive Data
```javapublic class SenderActivity extends AppCompatActivity {        private void sendDataToNextActivity() {        Intent intent = new Intent(this, ReceiverActivity.class);                // Primitive types        intent.putExtra("username", "John Doe");        intent.putExtra("age", 25);        intent.putExtra("score", 95.5);        intent.putExtra("isActive", true);                // Arrays        intent.putExtra("scores", new int[]{85, 90, 95});        intent.putExtra("names", new String[]{"Alice", "Bob"});                startActivity(intent);


# Page 14

    }}public class ReceiverActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_receiver);                // Get Intent        Intent intent = getIntent();                // Retrieve data with default values        String username = intent.getStringExtra("username"); // null if not found        int age = intent.getIntExtra("age", 0); // 0 if not found        double score = intent.getDoubleExtra("score", 0.0);        boolean isActive = intent.getBooleanExtra("isActive", false);                // Arrays        int[] scores = intent.getIntArrayExtra("scores");        String[] names = intent.getStringArrayExtra("names");                // Display data        TextView infoText = findViewById(R.id.infoText);        infoText.setText("Username: " + username + "\nAge: " + age);    }}
```Sending Objects - Using Parcelable
**Why Parcelable? ** Objects need to be serialized to pass between activities. Parcelable is Android's efficient serialization mechanism.
```java// User class implementing Parcelablepublic class User implements Parcelable {    private String name;    private int age;    private String email;


# Page 15

        public User(String name, int age, String email) {        this.name = name;        this.age = age;        this.email = email;    }        // Parcelable constructor - reads from Parcel    protected User(Parcel in) {        name = in.readString();        age = in.readInt();        email = in.readString();    }        // Write object data to Parcel    @Override    public void writeToParcel(Parcel dest, int flags) {        dest.writeString(name);        dest.writeInt(age);        dest.writeString(email);    }        @Override    public int describeContents() {        return 0;    }        // Creator used to recreate object from Parcel    public static final Creator<User> CREATOR = new Creator<User>() {        @Override        public User createFromParcel(Parcel in) {            return new User(in);        }                @Override        public User[] newArray(int size) {            return new User[size];        }    };        // Getters    public String getName() { return name; }    public int getAge() { return age; }


# Page 16

    public String getEmail() { return email; }}// Sending User objectpublic class MainActivity extends AppCompatActivity {        private void sendUserObject() {        User user = new User("John Doe", 25, "john@example.com");                Intent intent = new Intent(this, ProfileActivity.class);        intent.putExtra("user", user);        startActivity(intent);    }}// Receiving User objectpublic class ProfileActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_profile);                // Retrieve Parcelable object        User user = getIntent().getParcelableExtra("user");                if (user != null) {            TextView nameText = findViewById(R.id.nameText);            TextView ageText = findViewById(R.id.ageText);            TextView emailText = findViewById(R.id.emailText);                        nameText.setText(user.getName());            ageText.setText("Age: " + user.getAge());            emailText.setText(user.getEmail());        }    }}
```Sending Lists of Objects
```java


# Page 17

public class ListSenderActivity extends AppCompatActivity {        private void sendUserList() {        ArrayList<User> users = new ArrayList<>();        users.add(new User("Alice", 25, "alice@example.com"));        users.add(new User("Bob", 30, "bob@example.com"));        users.add(new User("Charlie", 28, "charlie@example.com"));                Intent intent = new Intent(this, UserListActivity.class);        intent.putParcelableArrayListExtra("users", users);        startActivity(intent);    }}public class UserListActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_user_list);                // Retrieve list of Parcelable objects        ArrayList<User> users = getIntent().getParcelableArrayListExtra("users");                if (users != null) {            displayUsers(users);        }    }        private void displayUsers(ArrayList<User> users) {        StringBuilder display = new StringBuilder();        for (User user : users) {            display.append(user.getName())                   .append(" - ")                   .append(user.getAge())                   .append("\n");        }                TextView usersText = findViewById(R.id.usersText);        usersText.setText(display.toString());    }}


# Page 18

```Using Bundle for Complex Data
```javapublic class BundleExample extends AppCompatActivity {        private void sendComplexData() {        // Create Bundle        Bundle userData = new Bundle();        userData.putString("name", "John Doe");        userData.putInt("age", 25);        userData.putBoolean("premium", true);                Bundle addressData = new Bundle();        addressData.putString("street", "123 Main St");        addressData.putString("city", "New York");                // Add nested bundle        userData.putBundle("address", addressData);                Intent intent = new Intent(this, DetailActivity.class);        intent.putExtras(userData);        startActivity(intent);    }}public class DetailActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_detail);                // Get entire Bundle        Bundle bundle = getIntent().getExtras();                if (bundle != null) {            String name = bundle.getString("name");            int age = bundle.getInt("age");            boolean premium = bundle.getBoolean("premium");            


# Page 19

            // Get nested bundle            Bundle address = bundle.getBundle("address");            if (address != null) {                String street = address.getString("street");                String city = address.getString("city");            }        }    }}
```
**Challenge Exercise: ** Create a Product class with name, price, and image URL. Make it Parcelable and send it between activities. Can you send a shopping cart (list of products)?Activity ResultsThe Modern Approach: Activity Result APIAs of recent Android versions, the recommended way to get results from activities is the Activity Result API.
```javapublic class ModernResultActivity extends AppCompatActivity {        // Register for activity result    private ActivityResultLauncher<Intent> selectContactLauncher =         registerForActivityResult(            new ActivityResultContracts.StartActivityForResult(),            result -> {                if (result.getResultCode() == RESULT_OK) {                    Intent data = result.getData();                    if (data != null) {                        String contactName = data.getStringExtra("name");                        String contactPhone = data.getStringExtra("phone");                                                // Use the result                        displayContact(contactName, contactPhone);                    }


# Page 20

                }            });        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                Button selectButton = findViewById(R.id.selectButton);        selectButton.setOnClickListener(v -> selectContact());    }        private void selectContact() {        Intent intent = new Intent(this, ContactSelectionActivity.class);        selectContactLauncher.launch(intent);    }        private void displayContact(String name, String phone) {        TextView resultText = findViewById(R.id.resultText);        resultText.setText("Selected: " + name + " - " + phone);    }}// The activity that returns a resultpublic class ContactSelectionActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_contact_selection);                // Simulate contact selection        Button contact1Button = findViewById(R.id.contact1Button);        contact1Button.setOnClickListener(v -> returnContact("Alice", "123-456-7890"));                Button contact2Button = findViewById(R.id.contact2Button);        contact2Button.setOnClickListener(v -> returnContact("Bob", "234-567-8901"));    }        private void returnContact(String name, String phone) {        Intent resultIntent = new Intent();


# Page 21

        resultIntent.putExtra("name", name);        resultIntent.putExtra("phone", phone);                setResult(RESULT_OK, resultIntent);        finish();    }}
```Built-in Activity Result ContractsAndroid provides many pre-built contracts for common tasks:
```javapublic class ContractsExample extends AppCompatActivity {        // Pick an image from gallery    private ActivityResultLauncher<String> pickImageLauncher =         registerForActivityResult(            new ActivityResultContracts.GetContent(),            uri -> {                if (uri != null) {                    ImageView imageView = findViewById(R.id.imageView);                    imageView.setImageURI(uri);                }            });        // Take a photo with camera    private ActivityResultLauncher<Uri> takePictureLauncher =         registerForActivityResult(            new ActivityResultContracts.TakePicture(),            success -> {                if (success) {                    // Photo saved to the provided URI                    Toast.makeText(this, "Photo captured!", Toast.LENGTH_SHORT).show();                }            });        // Request permission    private ActivityResultLauncher<String> requestPermissionLauncher =         registerForActivityResult(


# Page 22

            new ActivityResultContracts.RequestPermission(),            isGranted -> {                if (isGranted) {                    openCamera();                } else {                    Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();                }            });        // Request multiple permissions    private ActivityResultLauncher<String[]> requestMultiplePermissionsLauncher =         registerForActivityResult(            new ActivityResultContracts.RequestMultiplePermissions(),            permissions -> {                boolean allGranted = true;                for (Boolean granted : permissions.values()) {                    if (!granted) {                        allGranted = false;                        break;                    }                }                                if (allGranted) {                    // All permissions granted                    proceedWithFeature();                } else {                    // Some permissions denied                    showPermissionError();                }            });        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                findViewById(R.id.pickImageButton).setOnClickListener(v ->             pickImageLauncher.launch("image/*"));                findViewById(R.id.takePictureButton).setOnClickListener(v ->             takePicture());


# Page 23

                findViewById(R.id.requestCameraButton).setOnClickListener(v ->             requestPermissionLauncher.launch(Manifest.permission.CAMERA));                findViewById(R.id.requestMultipleButton).setOnClickListener(v ->             requestMultiplePermissionsLauncher.launch(new String[]{                Manifest.permission.CAMERA,                Manifest.permission.WRITE_EXTERNAL_STORAGE            }));    }        private void takePicture() {        // Create URI for photo        File photoFile = new File(getExternalFilesDir(null), "photo.jpg");        Uri photoUri = FileProvider.getUriForFile(this,             getPackageName() + ".provider", photoFile);                takePictureLauncher.launch(photoUri);    }        private void openCamera() {        // Camera logic    }        private void proceedWithFeature() {        // Feature logic    }        private void showPermissionError() {        // Error handling    }}
```Legacy Approach (For Reference)You might see this in older code:
```javapublic class LegacyResultActivity extends AppCompatActivity {    private static final int REQUEST_CODE_SELECT_CONTACT = 100;    


# Page 24

    private void selectContact() {        Intent intent = new Intent(this, ContactSelectionActivity.class);        startActivityForResult(intent, REQUEST_CODE_SELECT_CONTACT);    }        @Override    protected void onActivityResult(int requestCode, int resultCode, Intent data) {        super.onActivityResult(requestCode, resultCode, data);                if (requestCode == REQUEST_CODE_SELECT_CONTACT) {            if (resultCode == RESULT_OK && data != null) {                String name = data.getStringExtra("name");                String phone = data.getStringExtra("phone");                displayContact(name, phone);            } else if (resultCode == RESULT_CANCELED) {                Toast.makeText(this, "Selection cancelled", Toast.LENGTH_SHORT).show();            }        }    }        private void displayContact(String name, String phone) {        // Display logic    }}
```
**Note: ** While this works, the modern Activity Result API is preferred for new code.Activity Launch ModesUnderstanding Launch ModesLaunch modes control how activities are instantiated and organized in tasks.
**Question to Ponder: ** When you tap a notification, should it create a new instance of your app's main activity, or bring the existing one to the front?


# Page 25

The Four Launch Modes1. Standard (Default)
```xml<activity     android:name=".StandardActivity"    android:launchMode="standard" />
```
```java// Behavior: New instance created every time// Stack example:// Start A → Start A → Start A// Stack: [A] [A] [A]  (3 instances!)
```
**Use Case: ** Most activities - each instance is independent2. SingleTop
```xml<activity     android:name=".SingleTopActivity"    android:launchMode="singleTop" />
```
```javapublic class SingleTopActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        Log.d("Lifecycle", "onCreate called");        handleIntent(getIntent());    }        // Called when activity is already on top and started again    @Override


# Page 26

    protected void onNewIntent(Intent intent) {        super.onNewIntent(intent);        Log.d("Lifecycle", "onNewIntent called - reusing existing instance");        setIntent(intent);  // Update the intent        handleIntent(intent);    }        private void handleIntent(Intent intent) {        String data = intent.getStringExtra("data");        // Process data    }}// Behavior:// Stack: [A] [B] [C]// Start C again → onNewIntent called on existing C// Stack: [A] [B] [C]  (same instance reused!)// But if C is not on top:// Stack: [A] [C] [B]// Start C → new instance created// Stack: [A] [C] [B] [C]
```
**Use Case: ** Notification targets, search results - avoid duplicate screens3. SingleTask
```xml<activity     android:name=".SingleTaskActivity"    android:launchMode="singleTask" />
```
```java// Behavior: Only one instance in the system// If already exists, brings it to front and clears activities above it// Example:// Stack: [A] [B] [C] [D]// Start B (singleTask) → B comes to front, C and D destroyed// Stack: [A] [B]  (onNewIntent called on B)


# Page 27

```
**Use Case: ** Main screen, home screen - only one instance needed4. SingleInstance
```xml<activity     android:name=".SingleInstanceActivity"    android:launchMode="singleInstance" />
```
```java// Behavior: Only one instance, lives in its own task// No other activities can be in the same task// Example:// Task 1: [A] [B]// Start C (singleInstance)// Task 1: [A] [B]// Task 2: [C]  (separate task!)// From C, start D:// Task 1: [A] [B] [D]  (D goes to calling task!)// Task 2: [C]  (C remains alone)
```
**Use Case: ** Rarely used - launcher app, lock screenPractical Launch Mode Example
```java// MainActivity - Main entry point (singleTask)public class MainActivity extends AppCompatActivity {    // Only one instance, always bottom of stack        @Override    protected void onNewIntent(Intent intent) {        super.onNewIntent(intent);        


# Page 28

        // Handle deep links        Uri data = intent.getData();        if (data != null) {            handleDeepLink(data);        }    }        private void handleDeepLink(Uri uri) {        // Process deep link    }}// NotificationActivity - From notifications (singleTop)public class NotificationActivity extends AppCompatActivity {    // Avoid stacking multiple instances from notifications        @Override    protected void onNewIntent(Intent intent) {        super.onNewIntent(intent);                // Update UI with new notification data        int notificationId = intent.getIntExtra("notification_id", -1);        updateContent(notificationId);    }        private void updateContent(int notificationId) {        // Update content    }}
```Launch Modes via Intent FlagsYou can also control launch mode programmatically:
```javapublic class IntentFlagsExample extends AppCompatActivity {        // Equivalent to singleTop    private void startWithSingleTop() {        Intent intent = new Intent(this, TargetActivity.class);        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);


# Page 29

        startActivity(intent);    }        // Equivalent to singleTask    private void startWithClearTop() {        Intent intent = new Intent(this, MainActivity.class);        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);        startActivity(intent);    }        // Start new task    private void startNewTask() {        Intent intent = new Intent(this, TargetActivity.class);        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);        startActivity(intent);    }        // Multiple flags combined    private void resetToHome() {        Intent intent = new Intent(this, MainActivity.class);        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |                        Intent.FLAG_ACTIVITY_CLEAR_TASK);        startActivity(intent);        // Clears entire back stack, starts fresh    }}
```
**Challenge: ** Design the launch modes for a shopping app with: Home, Product List, Product Detail, Cart, and Checkout screens. Which launch mode should each use?Task ManagementWhat is a Task?A task is a collection of activities that users interact with when performing a certain job.
```


# Page 30

Task = Stack of ActivitiesExample - Email App Task:┌─────────────────┐│  Compose Email  │ ← Top (current)├─────────────────┤│  View Email     │├─────────────────┤│  Email List     │├─────────────────┤│  Main Activity  │ ← Bottom (root)└─────────────────┘
```Managing Tasks
```javapublic class TaskManagementActivity extends AppCompatActivity {        // Get current task information    private void inspectCurrentTask() {        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);        List<ActivityManager.AppTask> tasks = am.getAppTasks();                for (ActivityManager.AppTask task : tasks) {            ActivityManager.RecentTaskInfo taskInfo = task.getTaskInfo();            Log.d("Task", "Task ID: " + taskInfo.id);            Log.d("Task", "Num Activities: " + taskInfo.numActivities);        }    }        // Move task to background    private void moveTaskToBackground() {        moveTaskToBack(true);        // Activity and its task moved to background        // Same effect as pressing Home button    }        // Finish all activities in this task    private void clearTask() {        finishAffinity();


# Page 31

        // All activities in this task are finished        // Useful for logout functionality    }}
```Task AffinityTask affinity indicates which task an activity prefers to belong to.
```xml<!-- Default: Package name is the affinity --><activity android:name=".MainActivity" /><!-- Custom affinity --><activity     android:name=".DetailActivity"    android:taskAffinity="com.example.details" /><!-- Empty affinity - don't belong to any task --><activity     android:name=".FloatingActivity"    android:taskAffinity="" />
```
```java// Practical use: Starting activity in new task with affinityIntent intent = new Intent(this, DetailActivity.class);intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(intent);
```Back Stack Manipulation
```javapublic class BackStackManagement extends AppCompatActivity {        // Clear back stack and start fresh    private void clearBackStackAndNavigate() {        Intent intent = new Intent(this, MainActivity.class);


# Page 32

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);        startActivity(intent);                // All previous activities destroyed        // Back button will now exit app    }        // Keep only MainActivity in stack    private void returnToMainActivity() {        Intent intent = new Intent(this, MainActivity.class);        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);        startActivity(intent);                // All activities above MainActivity destroyed        // MainActivity reused (onNewIntent called)    }        // Navigate without adding to back stack    private void navigateTemporarily() {        Intent intent = new Intent(this, TemporaryActivity.class);        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);        startActivity(intent);                // TemporaryActivity won't be in back stack        // Pressing back from next activity skips it    }}
```Multi-Window Mode (Split Screen)
```javapublic class MultiWindowActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                // Check if in multi-window mode


# Page 33

        if (isInMultiWindowMode()) {            handleMultiWindowLayout();        }    }        @Override    public void onMultiWindowModeChanged(boolean isInMultiWindowMode,                                          Configuration newConfig) {        super.onMultiWindowModeChanged(isInMultiWindowMode, newConfig);                if (isInMultiWindowMode) {            // Entered multi-window mode            Toast.makeText(this, "Multi-window mode", Toast.LENGTH_SHORT).show();            handleMultiWindowLayout();        } else {            // Exited multi-window mode            handleFullScreenLayout();        }    }        private void handleMultiWindowLayout() {        // Adjust UI for split screen        // Hide less important elements        // Reduce image sizes    }        private void handleFullScreenLayout() {        // Restore full screen layout    }}
```
**Discussion: ** How would you handle task management in an app with authentication? What happens when the user logs out?Activity Transitions


# Page 34

Basic Transitions
```javapublic class TransitionsActivity extends AppCompatActivity {        private void navigateWithTransition() {        Intent intent = new Intent(this, DetailActivity.class);                // Start with transition        ActivityOptions options = ActivityOptions            .makeCustomAnimation(this,                 R.anim.slide_in_right,  // Enter animation                R.anim.slide_out_left);  // Exit animation                startActivity(intent, options.toBundle());    }        // Override default transitions    private void navigateWithFadeTransition() {        Intent intent = new Intent(this, DetailActivity.class);        startActivity(intent);                // Apply transition after startActivity        overridePendingTransition(            R.anim.fade_in,   // Enter animation            R.anim.fade_out);  // Exit animation    }        @Override    public void finish() {        super.finish();                // Custom transition when finishing        overridePendingTransition(            R.anim.slide_in_left,            R.anim.slide_out_right);    }}
```Animation Resources


# Page 35

**res/anim/slide_in_right.xml: **
```xml<?xml version="1.0" encoding="utf-8"?><set xmlns:android="http://schemas.android.com/apk/res/android">    <translate        android:fromXDelta="100%"        android:toXDelta="0%"        android:duration="300" /></set>
```
**res/anim/slide_out_left.xml: **
```xml<?xml version="1.0" encoding="utf-8"?><set xmlns:android="http://schemas.android.com/apk/res/android">    <translate        android:fromXDelta="0%"        android:toXDelta="-100%"        android:duration="300" /></set>
```
**res/anim/fade_in.xml: **
```xml<?xml version="1.0" encoding="utf-8"?><alpha xmlns:android="http://schemas.android.com/apk/res/android"    android:fromAlpha="0.0"    android:toAlpha="1.0"    android:duration="300" />
```Shared Element Transitions
```javapublic class SharedElementActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);        


# Page 36

        ImageView imageView = findViewById(R.id.imageView);        TextView titleView = findViewById(R.id.titleView);                imageView.setOnClickListener(v -> openDetailWithSharedElement());    }        private void openDetailWithSharedElement() {        Intent intent = new Intent(this, DetailActivity.class);                ImageView imageView = findViewById(R.id.imageView);        TextView titleView = findViewById(R.id.titleView);                // Create shared element transitions        ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation(            this,            Pair.create(imageView, "imageTransition"),            Pair.create(titleView, "titleTransition")        );                startActivity(intent, options.toBundle());    }}public class DetailActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_detail);                // Match transition names in layout        ImageView imageView = findViewById(R.id.detailImage);        TextView titleView = findViewById(R.id.detailTitle);                imageView.setTransitionName("imageTransition");        titleView.setTransitionName("titleTransition");    }}
```
**In layout XML: **
```xml


# Page 37

<!-- MainActivity Layout --><ImageView    android:id="@+id/imageView"    android:layout_width="100dp"    android:layout_height="100dp"    android:transitionName="imageTransition" /><TextView    android:id="@+id/titleView"    android:layout_width="wrap_content"    android:layout_height="wrap_content"    android:transitionName="titleTransition" /><!-- DetailActivity Layout --><ImageView    android:id="@+id/detailImage"    android:layout_width="match_parent"    android:layout_height="300dp"    android:transitionName="imageTransition" /><TextView    android:id="@+id/detailTitle"    android:layout_width="match_parent"    android:layout_height="wrap_content"    android:transitionName="titleTransition" />
```Material Motion Transitions
```javapublic class MaterialMotionActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);                // Enable window content transitions        getWindow().requestFeature(Window.FEATURE_CONTENT_TRANSITIONS);                // Set transition animations        Explode explode = new Explode();        explode.setDuration(300);


# Page 38

        getWindow().setEnterTransition(explode);        getWindow().setExitTransition(explode);                setContentView(R.layout.activity_main);    }        private void navigateWithMaterialMotion() {        Intent intent = new Intent(this, TargetActivity.class);                ActivityOptions options = ActivityOptions            .makeSceneTransitionAnimation(this);                startActivity(intent, options.toBundle());    }}
```
**Try This: ** Create a photo gallery app where clicking a thumbnail image transitions smoothly to a full-screen view using shared element transitions.SummaryKey Concepts Mastered1. **Activity Lifecycle **onCreate → onStart → onResume → onPause → onStop → onDestroyUnderstanding when each method is calledProper resource management in lifecycle methodsSaving and restoring state2. **Navigation **Starting activities with IntentUsing Intent flags for navigation controlFinishing activitiesNavigation patterns


# Page 39

3. **Data Passing **Primitive types via putExtraObjects using ParcelableLists of objectsComplex data with Bundle4. **Activity Results **Modern Activity Result APIBuilt-in contracts for common tasksCustom result contracts5. **Launch Modes **standard, singleTop, singleTask, singleInstanceWhen to use each modeIntent flags as alternative6. **Task Management **Understanding tasks and back stackTask affinityBack stack manipulationMulti-window support7. **Transitions **Basic transitionsShared element transitionsMaterial motionBest Practices Checklist
```java// ✓ Always call super in lifecycle methods@Overrideprotected void onCreate(Bundle savedInstanceState) {    super.onCreate(savedInstanceState);  // FIRST!    // Your code}// ✓ Save state for configuration changes


# Page 40

@Overrideprotected void onSaveInstanceState(Bundle outState) {    super.onSaveInstanceState(outState);    outState.putString("key", data);}// ✓ Use Activity Result API for modern Androidprivate ActivityResultLauncher<Intent> launcher =     registerForActivityResult(/*...*/);// ✓ Use appropriate launch mode// singleTop for notifications// singleTask for main activity// ✓ Clean up resources in onDestroy@Overrideprotected void onDestroy() {    super.onDestroy();    if (mediaPlayer != null) {        mediaPlayer.release();    }}// ✓ Handle configuration changesif (savedInstanceState != null) {    // Restore state}
```Common Mistakes to Avoid1. **Not calling super in lifecycle methods ** → Crash2. **Forgetting to save state ** → Data loss on rotation3. **Memory leaks ** → Not releasing resources in onDestroy4. **Heavy work in onCreate ** → Slow app startup5. **Wrong launch mode ** → Confusing back stack behavior6. **Not declaring activities in manifest ** → CrashDebugging Activities


# Page 41

```java// Add logging to track lifecycle@Overrideprotected void onCreate(Bundle savedInstanceState) {    super.onCreate(savedInstanceState);    Log.d("Lifecycle", "onCreate called");}// Check back stack in logcatadb shell dumpsys activity activities// Monitor activity transitionsSettings > Developer Options > Drawing > Animation Scale
```Practice Projects1. **Multi-Screen Form **Create 3-step registration with state preservationPass data between stepsHandle back navigation properly2. **Image Viewer **Grid of thumbnailsClick opens full-screen detailShared element transitionShare image to other apps3. **Task Manager App **Main list of tasksDetail/edit screenDifferent launch modes for different screensProper back stack management4. **Social Media Feed **List of postsClick opens detailComment activityProper lifecycle handling when returning


# Page 42

Self-Check QuestionsBefore moving to the next section, can you answer these?1. What's the difference between onPause() and onStop()?2. When would you use singleTop vs singleTask?3. How do you prevent an activity from being recreated on rotation?4. What's the difference between finish() and finishAffinity()?5. How do you pass a list of custom objects between activities?6. What happens to Activity A when you start Activity B?7. Why should you use Activity Result API instead of startActivityForResult?
**End of Session 4: Android Activities **Next Session PreviewIn **Android Fragments **, we'll explore:Fragment lifecycle and relationship to Activity lifecycleCreating and managing fragmentsFragment transactionsCommunication between fragmentsViewPager with fragmentsNavigation Component