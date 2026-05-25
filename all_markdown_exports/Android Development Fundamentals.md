# Android Development Fundamentals


# Page 1

Android Development FundamentalsTable of Contents1. [Android Architecture Overview ]()2. [Android Application Components ]()3. [The Application Class ]()4. [Understanding Context ]()5. [Android Manifest Deep Dive ]()6. [Resources and Assets ]()7. [Application Lifecycle ]()8. [Summary ]()Android Architecture OverviewThe Android Software StackBefore we dive into development, let's understand what Android actually is.
**Question to Consider: ** When you run an app on your phone, what layers of software are involved between your code and the hardware?
```┌─────────────────────────────────────┐│    System Apps (Phone, SMS, etc.)  │├─────────────────────────────────────┤│         Your Applications           │├─────────────────────────────────────┤│       Android Framework             ││   (Activity Manager, View System)   │├─────────────────────────────────────┤│   Android Runtime (ART) & Libraries │├─────────────────────────────────────┤


# Page 2

│      Hardware Abstraction Layer     │├─────────────────────────────────────┤│          Linux Kernel               │└─────────────────────────────────────┘
```Android Architecture Layers
**1. Linux Kernel **Foundation of Android platformHardware drivers (camera, display, WiFi)Memory managementProcess managementSecurity
**2. Hardware Abstraction Layer (HAL) **Interface between hardware drivers and Android frameworkAllows framework to work with different hardware
**3. Android Runtime (ART) **Executes Android appsConverts bytecode to native instructionsGarbage collectionImproved from older Dalvik VM
**4. Native Libraries **C/C++ librariesGraphics (OpenGL ES), SQLite, WebKit, SSLMedia codecs
**5. Android Framework **Java/Kotlin APIs we useActivity Manager, Window Manager, View SystemContent Providers, Package ManagerLocation Manager, Notification Manager
**6. Applications Layer **


# Page 3

System apps and your appsAll run on the same frameworkUnderstanding the Runtime
```java// Your Java/Kotlin codepublic class MainActivity extends AppCompatActivity {    @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);    }}// What happens:// 1. Code compiled to Java bytecode (.class files)// 2. Converted to DEX (Dalvik Executable) bytecode// 3. ART compiles DEX to native machine code// 4. Native code executes on device processor
```
**Think About: ** Why does Android use this multi-step compilation process instead of running Java directly?Android Application ComponentsAndroid apps are built from four fundamental component types. Understanding these is critical to Android development.The Four Components1. **Activities ** - UI screens2. **Services ** - Background operations3. **Broadcast Receivers ** - System-wide event listeners4. **Content Providers ** - Shared data access


# Page 4

**Key Concept: ** Components are loosely coupled. They can be started independently and interact through well-defined interfaces.1. ActivitiesAn Activity represents a single screen with a user interface.
```javapublic class MainActivity extends AppCompatActivity {    @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                // Initialize UI components        Button button = findViewById(R.id.button);        button.setOnClickListener(v -> {            // Navigate to another activity            Intent intent = new Intent(this, SecondActivity.class);            startActivity(intent);        });    }}
```
**Activities are: **Entry points for user interactionHave a lifecycle (onCreate, onStart, onResume, etc.)Can be started by other apps (if configured)Stack-based navigation (back button pops the stack)
**Real-World Analogy: ** Think of activities as different pages in a book. Each page (activity) shows different content, and you can flip between them.2. ServicesServices perform long-running operations in the background without UI.


# Page 5

```java// Started Service - runs until it stops itselfpublic class MusicPlayerService extends Service {        @Override    public int onStartCommand(Intent intent, int flags, int startId) {        // Play music in background        playMusic();                // Return START_STICKY to restart if killed by system        return START_STICKY;    }        @Override    public IBinder onBind(Intent intent) {        return null; // Not a bound service    }        private void playMusic() {        // Music playback logic    }        @Override    public void onDestroy() {        super.onDestroy();        // Stop music    }}// Starting the service from an ActivityIntent serviceIntent = new Intent(this, MusicPlayerService.class);startService(serviceIntent);
```
**Service Types: **
**Started Service: ** Runs indefinitely (e.g., music player)
**Bound Service: ** Client-server interface (e.g., location updates)
**Foreground Service: ** High priority, shows notification (e.g., navigation)
**Use Cases: **Playing musicDownloading files


# Page 6

Syncing dataPerforming network operations
**Question: ** Why can't we just use a Thread in an Activity for background work?3. Broadcast ReceiversBroadcast Receivers respond to system-wide broadcast announcements.
```javapublic class BatteryReceiver extends BroadcastReceiver {    @Override    public void onReceive(Context context, Intent intent) {        String action = intent.getAction();                if (Intent.ACTION_BATTERY_LOW.equals(action)) {            // Battery is low            Toast.makeText(context, "Battery low!", Toast.LENGTH_SHORT).show();                        // Maybe stop sync operations            stopBackgroundSync(context);        }    }        private void stopBackgroundSync(Context context) {        // Stop sync logic    }}// Registering receiver in AndroidManifest.xml/*<receiver android:name=".BatteryReceiver">    <intent-filter>        <action android:name="android.intent.action.BATTERY_LOW" />    </intent-filter></receiver>*/// Or register dynamically in Activity@Override


# Page 7

protected void onStart() {    super.onStart();        BatteryReceiver receiver = new BatteryReceiver();    IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_LOW);    registerReceiver(receiver, filter);}
```
**Common System Broadcasts: **Battery low/okayScreen on/offBoot completedNetwork connectivity changedAirplane mode changed
**Custom Broadcasts: **
```java// Sending custom broadcastIntent intent = new Intent("com.example.CUSTOM_ACTION");intent.putExtra("data", "some data");sendBroadcast(intent);// Receiving custom broadcastpublic class CustomReceiver extends BroadcastReceiver {    @Override    public void onReceive(Context context, Intent intent) {        String data = intent.getStringExtra("data");        // Process data    }}
```4. Content ProvidersContent Providers manage access to structured data and enable data sharing between apps.
```java// Content Provider for sharing contactspublic class ContactsProvider extends ContentProvider {


# Page 8

    private DatabaseHelper dbHelper;        @Override    public boolean onCreate() {        dbHelper = new DatabaseHelper(getContext());        return true;    }        @Override    public Cursor query(Uri uri, String[] projection, String selection,                       String[] selectionArgs, String sortOrder) {        SQLiteDatabase db = dbHelper.getReadableDatabase();        return db.query("contacts", projection, selection,                        selectionArgs, null, null, sortOrder);    }        @Override    public Uri insert(Uri uri, ContentValues values) {        SQLiteDatabase db = dbHelper.getWritableDatabase();        long id = db.insert("contacts", null, values);        return ContentUris.withAppendedId(uri, id);    }        @Override    public int update(Uri uri, ContentValues values, String selection,                     String[] selectionArgs) {        SQLiteDatabase db = dbHelper.getWritableDatabase();        return db.update("contacts", values, selection, selectionArgs);    }        @Override    public int delete(Uri uri, String selection, String[] selectionArgs) {        SQLiteDatabase db = dbHelper.getWritableDatabase();        return db.delete("contacts", selection, selectionArgs);    }        @Override    public String getType(Uri uri) {        return "vnd.android.cursor.dir/vnd.example.contacts";    }}// Accessing content provider from another app


# Page 9

ContentResolver resolver = getContentResolver();Uri uri = Uri.parse("content://com.example.contacts/contacts");Cursor cursor = resolver.query(uri, null, null, null, null);if (cursor != null) {    while (cursor.moveToNext()) {        String name = cursor.getString(cursor.getColumnIndex("name"));        String phone = cursor.getString(cursor.getColumnIndex("phone"));    }    cursor.close();}
```
**When to Use Content Providers: **Sharing data with other appsWorking with system data (contacts, calendar, media)Complex data queriesData synchronization
**Examples in Android: **Contacts ProviderCalendar ProviderMedia StoreSettings ProviderComponent Communication: IntentsIntents are messaging objects used to request actions from other components.
**Two Types of Intents: **
**1. Explicit Intents ** - Specify exact component
```java// Navigate to specific activityIntent intent = new Intent(this, SecondActivity.class);intent.putExtra("user_id", 123);intent.putExtra("username", "John");startActivity(intent);


# Page 10

// Retrieve data in SecondActivityIntent intent = getIntent();int userId = intent.getIntExtra("user_id", -1);String username = intent.getStringExtra("username");
```
**2. Implicit Intents ** - Specify action, let system find component
```java// Open web browserIntent browserIntent = new Intent(Intent.ACTION_VIEW,                                   Uri.parse("https://www.google.com"));startActivity(browserIntent);// Send emailIntent emailIntent = new Intent(Intent.ACTION_SEND);emailIntent.setType("text/plain");emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{"recipient@example.com"});emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Subject");emailIntent.putExtra(Intent.EXTRA_TEXT, "Email body");startActivity(Intent.createChooser(emailIntent, "Send email via:"));// Make phone callIntent callIntent = new Intent(Intent.ACTION_DIAL);callIntent.setData(Uri.parse("tel:1234567890"));startActivity(callIntent);// Share contentIntent shareIntent = new Intent(Intent.ACTION_SEND);shareIntent.setType("text/plain");shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out this content!");startActivity(Intent.createChooser(shareIntent, "Share via"));
```
**Discussion Point: ** What happens if no app can handle an implicit intent? How should we handle this case?The Application Class


# Page 11

What is the Application Class?The Application class is the base class for maintaining global application state. It's created before any activities, services, or receivers.
**Lifecycle: **1. Application object created (first thing)2. Components (Activities, Services) created3. Components destroyed4. Application object destroyed (when app process killed)Custom Application Class
```javapublic class MyApplication extends Application {    private static MyApplication instance;    private SharedPreferences preferences;    private DatabaseHelper databaseHelper;        @Override    public void onCreate() {        super.onCreate();                instance = this;                // Initialize app-wide components        preferences = getSharedPreferences("app_prefs", MODE_PRIVATE);        databaseHelper = new DatabaseHelper(this);                // Initialize third-party libraries        // Timber.plant(new Timber.DebugTree());                Log.d("MyApplication", "Application created");    }        public static MyApplication getInstance() {        return instance;    }        public SharedPreferences getPreferences() {        return preferences;


# Page 12

    }        public DatabaseHelper getDatabaseHelper() {        return databaseHelper;    }        @Override    public void onTerminate() {        super.onTerminate();        // This is never called on a real device!        // Only called in emulated process environments    }        @Override    public void onLowMemory() {        super.onLowMemory();        // Release resources, clear caches        Log.w("MyApplication", "Low memory warning");    }        @Override    public void onTrimMemory(int level) {        super.onTrimMemory(level);        // Called when system needs memory                switch (level) {            case TRIM_MEMORY_UI_HIDDEN:                // UI is hidden, release UI resources                break;            case TRIM_MEMORY_RUNNING_MODERATE:            case TRIM_MEMORY_RUNNING_LOW:            case TRIM_MEMORY_RUNNING_CRITICAL:                // App is running but system needs memory                // Release non-critical resources                break;            case TRIM_MEMORY_BACKGROUND:            case TRIM_MEMORY_MODERATE:            case TRIM_MEMORY_COMPLETE:                // App is in background                // Release as much as possible                break;        }    }


# Page 13

}
```Registering Custom Application ClassIn AndroidManifest.xml:
```xml<manifest>    <application        android:name=".MyApplication"        android:icon="@mipmap/ic_launcher"        android:label="@string/app_name"        android:theme="@style/AppTheme">                <!-- Activities, Services, etc. -->            </application></manifest>
```Using Application Class
```javapublic class MainActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                // Access application instance        MyApplication app = (MyApplication) getApplication();                // Or using static method        MyApplication app2 = MyApplication.getInstance();                // Use app-wide resources        SharedPreferences prefs = app.getPreferences();        DatabaseHelper db = app.getDatabaseHelper();                String username = prefs.getString("username", "Guest");


# Page 14

        TextView welcomeText = findViewById(R.id.welcomeText);        welcomeText.setText("Welcome, " + username);    }}
```Best Practices for Application Class
**DO: **Initialize libraries (analytics, crash reporting)Create singleton instancesSet up global exception handlersInitialize app-wide resources
**DON'T: **Perform heavy operations (blocks app startup)Store activity-related data (leads to memory leaks)Reference Activities or Views (causes memory leaks)Rely on it being destroyed (onTerminate never called)
```java// GOOD: Lightweight initializationpublic class MyApplication extends Application {    @Override    public void onCreate() {        super.onCreate();                // Initialize crash reporting        // Crashlytics.start(this);                // Set global exception handler        Thread.setDefaultUncaughtExceptionHandler(new GlobalExceptionHandler());    }}// BAD: Heavy operationspublic class BadApplication extends Application {    @Override    public void onCreate() {


# Page 15

        super.onCreate();                // BAD: Blocks app startup        downloadLargeFile();                // BAD: Heavy database operation        migrateEntireDatabase();    }}
```
**Reflection: ** Why is the Application class a good place for singleton objects but not for activity-specific data?Understanding ContextWhat is Context?Context is one of the most important concepts in Android. It's the bridge between your code and the Android system.
**Definition: ** Context is an abstract class that provides access to application-specific resources and classes, as well as system services.
**Think of Context as: ** An interface to access everything about your application environment.Types of Context
```                Context (abstract)                    |        ┌───────────┴───────────┐        |                       |    ContextWrapper         ContextImpl        |    ┌───┴─────┐


# Page 16

    |         |Application  Activity             Service
```
**Two Main Context Types: **1. **Application Context **Lives as long as the applicationUse for app-level operationsSingleton per application2. **Activity Context **Lives as long as the activityUse for UI-related operationsNew instance for each activityGetting Context
```javapublic class ContextExamples extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                // 1. Activity context - 'this'        Context activityContext = this;                // 2. Application context        Context appContext = getApplicationContext();                // 3. Via View        Button button = findViewById(R.id.button);        Context contextFromView = button.getContext();                demonstrateContextUsage();    }    


# Page 17

    private void demonstrateContextUsage() {        // Using Activity context        Toast.makeText(this, "Hello", Toast.LENGTH_SHORT).show();                // Using Application context        SharedPreferences prefs = getApplicationContext()            .getSharedPreferences("prefs", MODE_PRIVATE);    }}
```What Can You Do with Context?
```javapublic class ContextUsage {    private Context context;        public ContextUsage(Context context) {        this.context = context;    }        public void demonstrateContextCapabilities() {        // 1. Access Resources        String appName = context.getString(R.string.app_name);        int color = context.getColor(R.color.primary);        Drawable icon = context.getDrawable(R.drawable.ic_launcher);                // 2. Access Assets        AssetManager assets = context.getAssets();                // 3. Access Package Manager        PackageManager pm = context.getPackageManager();                // 4. Start Activities        Intent intent = new Intent(context, SecondActivity.class);        context.startActivity(intent);                // 5. Access System Services        LayoutInflater inflater = (LayoutInflater)             context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);                ConnectivityManager connectivityManager = (ConnectivityManager)


# Page 18

            context.getSystemService(Context.CONNECTIVITY_SERVICE);                NotificationManager notificationManager = (NotificationManager)            context.getSystemService(Context.NOTIFICATION_SERVICE);                // 6. Access Shared Preferences        SharedPreferences prefs = context.getSharedPreferences("prefs", Context.MODE_PRIVATE);                // 7. Access Files        File filesDir = context.getFilesDir();        File cacheDir = context.getCacheDir();                // 8. Database operations        DatabaseHelper dbHelper = new DatabaseHelper(context);    }}
```When to Use Application Context vs Activity Context
**Use Application Context when: **Creating singleton objectsAccessing preferencesDatabase operationsService operationsOperations that outlive an activity
**Use Activity Context when: **Inflating layoutsCreating dialogsStarting activitiesAccessing theme attributesAny UI-related operations
```javapublic class ContextChoice {        // GOOD: Using Application Context for singleton    public class DatabaseHelper {


# Page 19

        private static DatabaseHelper instance;        private Context context;                private DatabaseHelper(Context context) {            // Use Application context to avoid memory leaks            this.context = context.getApplicationContext();        }                public static DatabaseHelper getInstance(Context context) {            if (instance == null) {                instance = new DatabaseHelper(context);            }            return instance;        }    }        // GOOD: Using Activity Context for UI    public void showDialog(Context context) {        // Must use Activity context for dialogs        AlertDialog dialog = new AlertDialog.Builder(context)            .setTitle("Warning")            .setMessage("Are you sure?")            .setPositiveButton("Yes", null)            .setNegativeButton("No", null)            .create();        dialog.show();    }        // BAD: Using Activity Context for long-lived object    public class BadSingleton {        private static BadSingleton instance;        private Context context;                private BadSingleton(Context context) {            this.context = context; // Memory leak if context is Activity!        }    }}
```Context in Custom Classes


# Page 20

```java// Passing context to utility classpublic class NetworkUtils {    private Context context;        public NetworkUtils(Context context) {        // Use Application context        this.context = context.getApplicationContext();    }        public boolean isNetworkAvailable() {        ConnectivityManager cm = (ConnectivityManager)            context.getSystemService(Context.CONNECTIVITY_SERVICE);                NetworkInfo activeNetwork = cm.getActiveNetworkInfo();        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();    }}// Usage in Activitypublic class MainActivity extends AppCompatActivity {    private NetworkUtils networkUtils;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                // Pass context to utility        networkUtils = new NetworkUtils(this);                if (networkUtils.isNetworkAvailable()) {            loadData();        } else {            showNoConnectionMessage();        }    }}
```Memory Leaks with Context


# Page 21

**Problem: ** Holding a reference to Activity context in a long-lived object prevents the activity from being garbage collected.
```java// BAD: Memory leakpublic class DataLoader {    private Context context;  // Holds Activity reference        public void loadData(Context context) {        this.context = context;  // Leak!                new Thread(() -> {            // Long-running operation            // Activity might be destroyed but can't be GC'd        }).start();    }}// GOOD: Use Application Context or WeakReferencepublic class DataLoader {    private Context context;        public void loadData(Context context) {        // Use Application context        this.context = context.getApplicationContext();                new Thread(() -> {            // Safe - Application context lives as long as app        }).start();    }}// ALTERNATIVE: Use WeakReferencepublic class DataLoader {    private WeakReference<Context> contextRef;        public void loadData(Context context) {        this.contextRef = new WeakReference<>(context);                new Thread(() -> {            Context ctx = contextRef.get();


# Page 22

            if (ctx != null) {                // Use context            }        }).start();    }}
```
**Key Question: ** Can you explain why holding an Activity context in a background thread can cause a memory leak?Android Manifest Deep DiveWhat is AndroidManifest.xml?The manifest file describes essential information about your app to the Android build tools, the Android operating system, and Google Play.
**Location: ** `app/src/main/AndroidManifest.xml `Basic Manifest Structure
```xml<?xml version="1.0" encoding="utf-8"?><manifest xmlns:android="http://schemas.android.com/apk/res/android"    package="com.example.myapp">        <!-- Permissions -->    <uses-permission android:name="android.permission.INTERNET" />        <!-- Application declaration -->    <application        android:name=".MyApplication"        android:allowBackup="true"        android:icon="@mipmap/ic_launcher"        android:label="@string/app_name"        android:theme="@style/AppTheme">


# Page 23

                <!-- Activities -->        <activity android:name=".MainActivity">            <intent-filter>                <action android:name="android.intent.action.MAIN" />                <category android:name="android.intent.category.LAUNCHER" />            </intent-filter>        </activity>                <!-- Services -->        <service android:name=".MyService" />                <!-- Receivers -->        <receiver android:name=".MyReceiver" />                <!-- Providers -->        <provider android:name=".MyProvider" />            </application>    </manifest>
```PermissionsPermissions protect user privacy by controlling access to sensitive features.
**Permission Categories: **1. **Normal Permissions ** - Granted automatically2. **Dangerous Permissions ** - Require user approval (runtime)3. **Signature Permissions ** - Only for apps signed with same certificate4. **Special Permissions ** - Require specific settings page
```xml<!-- Normal Permissions (automatically granted) --><uses-permission android:name="android.permission.INTERNET" /><uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" /><uses-permission android:name="android.permission.VIBRATE" /><uses-permission android:name="android.permission.WAKE_LOCK" />


# Page 24

<!-- Dangerous Permissions (require runtime request on API 23+) --><uses-permission android:name="android.permission.CAMERA" /><uses-permission android:name="android.permission.READ_CONTACTS" /><uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" /><uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" /><uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" /><uses-permission android:name="android.permission.RECORD_AUDIO" /><uses-permission android:name="android.permission.READ_SMS" /><uses-permission android:name="android.permission.CALL_PHONE" />
```
**Requesting Runtime Permissions (API 23+): **
```javapublic class MainActivity extends AppCompatActivity {    private static final int PERMISSION_REQUEST_CAMERA = 100;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                Button cameraButton = findViewById(R.id.cameraButton);        cameraButton.setOnClickListener(v -> openCamera());    }        private void openCamera() {        // Check if permission is granted        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)                != PackageManager.PERMISSION_GRANTED) {                        // Should we show explanation?            if (ActivityCompat.shouldShowRequestPermissionRationale(this,                    Manifest.permission.CAMERA)) {                // Show explanation to user                new AlertDialog.Builder(this)                    .setTitle("Camera Permission Needed")                    .setMessage("This app needs camera access to take photos")                    .setPositiveButton("OK", (dialog, which) -> {                        requestCameraPermission();                    })                    .setNegativeButton("Cancel", null)


# Page 25

                    .show();            } else {                // No explanation needed, request permission                requestCameraPermission();            }        } else {            // Permission already granted            launchCamera();        }    }        private void requestCameraPermission() {        ActivityCompat.requestPermissions(this,            new String[]{Manifest.permission.CAMERA},            PERMISSION_REQUEST_CAMERA);    }        @Override    public void onRequestPermissionsResult(int requestCode, String[] permissions,                                          int[] grantResults) {        super.onRequestPermissionsResult(requestCode, permissions, grantResults);                if (requestCode == PERMISSION_REQUEST_CAMERA) {            if (grantResults.length > 0                     && grantResults[0] == PackageManager.PERMISSION_GRANTED) {                // Permission granted                launchCamera();            } else {                // Permission denied                Toast.makeText(this, "Camera permission denied",                     Toast.LENGTH_SHORT).show();            }        }    }        private void launchCamera() {        // Launch camera        Toast.makeText(this, "Opening camera", Toast.LENGTH_SHORT).show();    }}
```


# Page 26

Application Element Attributes
```xml<application    <!-- Custom Application class -->    android:name=".MyApplication"        <!-- App icon -->    android:icon="@mipmap/ic_launcher"    android:roundIcon="@mipmap/ic_launcher_round"        <!-- App name displayed to users -->    android:label="@string/app_name"        <!-- Default theme for all activities -->    android:theme="@style/AppTheme"        <!-- Allow backup -->    android:allowBackup="true"        <!-- Support RTL layouts -->    android:supportsRtl="true"        <!-- Use legacy Apache HTTP client -->    android:usesCleartextTraffic="true"        <!-- Hardware acceleration -->    android:hardwareAccelerated="true"        <!-- Large heap -->    android:largeHeap="true">    </application>
```Activity Declaration
```xml<activity    android:name=".MainActivity"


# Page 27

    android:label="@string/app_name"    android:theme="@style/AppTheme.NoActionBar"    android:screenOrientation="portrait"    android:launchMode="singleTop"    android:exported="true"    android:windowSoftInputMode="adjustResize">        <!-- Intent filters -->    <intent-filter>        <action android:name="android.intent.action.MAIN" />        <category android:name="android.intent.category.LAUNCHER" />    </intent-filter>        <!-- Deep linking -->    <intent-filter>        <action android:name="android.intent.action.VIEW" />        <category android:name="android.intent.category.DEFAULT" />        <category android:name="android.intent.category.BROWSABLE" />        <data            android:scheme="https"            android:host="www.example.com"            android:pathPrefix="/products" />    </intent-filter></activity>
```
**Activity Attributes Explained: **
`android:name ` - Activity class name
`android:label ` - Title shown in action bar
`android:theme ` - Custom theme for this activity
`android:screenOrientation ` - Lock orientation (portrait, landscape, sensor)
`android:launchMode ` - How activity instances are handled
`android:exported ` - Can be started by other apps (true/false)
`android:windowSoftInputMode ` - Keyboard behavior
**Launch Modes: **
```xml<!-- standard: New instance every time (default) --><activity android:launchMode="standard" />


# Page 28

<!-- singleTop: Reuse if already on top --><activity android:launchMode="singleTop" /><!-- singleTask: Only one instance in the system --><activity android:launchMode="singleTask" /><!-- singleInstance: Only one instance, in its own task --><activity android:launchMode="singleInstance" />
```Service Declaration
```xml<service    android:name=".MyService"    android:enabled="true"    android:exported="false"    android:foregroundServiceType="location"></service>
```Broadcast Receiver Declaration
```xml<receiver    android:name=".BootReceiver"    android:enabled="true"    android:exported="false">    <intent-filter>        <action android:name="android.intent.action.BOOT_COMPLETED" />    </intent-filter></receiver>
```Content Provider Declaration
```xml<provider    android:name=".MyContentProvider"


# Page 29

    android:authorities="com.example.myapp.provider"    android:exported="false"    android:grantUriPermissions="true"></provider>
```Feature Requirements
```xml<!-- Declare required features --><uses-feature    android:name="android.hardware.camera"    android:required="true" /><uses-feature    android:name="android.hardware.location.gps"    android:required="false" /><!-- App won't show in Play Store for devices without camera -->
```SDK Version Requirements
```xml<!-- In app/build.gradle, but conceptually related: -->android {    compileSdkVersion 33        defaultConfig {        minSdkVersion 21      // Minimum Android version        targetSdkVersion 33   // Version you've tested on    }}
```
**Discussion: ** Why is it important to set the correct minSdkVersion and targetSdkVersion?


# Page 30

Resources and AssetsUnderstanding ResourcesResources are additional files and static content that your code uses, such as layouts, images, strings, and colors.
**Why Use Resources? **Separate content from codeSupport multiple configurations (languages, screen sizes, orientations)Easy to update without changing codeBetter maintainabilityResource Directory Structure
```app/src/main/res/├── drawable/          # Images (PNG, JPEG, XML)├── drawable-hdpi/     # High density images├── drawable-mdpi/     # Medium density images├── drawable-xhdpi/    # Extra high density images├── drawable-xxhdpi/   # Extra extra high density images├── drawable-xxxhdpi/  # Extra extra extra high density images├── layout/            # XML layout files├── layout-land/       # Landscape layouts├── layout-sw600dp/    # Layouts for tablets├── mipmap/            # Launcher icons├── values/            # XML files with simple values│   ├── strings.xml    # String resources│   ├── colors.xml     # Color definitions│   ├── dimens.xml     # Dimension values│   └── styles.xml     # Style definitions├── values-es/         # Spanish strings├── values-night/      # Dark theme values├── menu/              # Menu XML files├── raw/               # Raw files (audio, video)└── xml/               # Arbitrary XML files
```


# Page 31

String Resources
**res/values/strings.xml: **
```xml<?xml version="1.0" encoding="utf-8"?><resources>    <!-- Simple string -->    <string name="app_name">My Application</string>        <!-- String with parameter -->    <string name="welcome_message">Welcome, %s!</string>        <!-- Multiple parameters -->    <string name="score_display">Score: %1$d / %2$d</string>        <!-- Plurals -->    <plurals name="items_found">        <item quantity="one">Found %d item</item>        <item quantity="other">Found %d items</item>    </plurals>        <!-- String array -->    <string-array name="planets">        <item>Mercury</item>        <item>Venus</item>        <item>Earth</item>        <item>Mars</item>    </string-array></resources>
```
**Using String Resources in Code: **
```javapublic class StringResourcesDemo extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                TextView textView = findViewById(R.id.textView);        


# Page 32

        // 1. Simple string        String appName = getString(R.string.app_name);        textView.setText(appName);                // 2. String with parameter        String welcome = getString(R.string.welcome_message, "John");        // Result: "Welcome, John!"                // 3. Multiple parameters        String score = getString(R.string.score_display, 85, 100);        // Result: "Score: 85 / 100"                // 4. Plurals        int count = 5;        String itemsText = getResources().getQuantityString(            R.plurals.items_found, count, count);        // Result: "Found 5 items"                // 5. String array        String[] planets = getResources().getStringArray(R.array.planets);    }}
```
**Using String Resources in XML: **
```xml<TextView    android:layout_width="wrap_content"    android:layout_height="wrap_content"    android:text="@string/app_name" />
```Color Resources
**res/values/colors.xml: **
```xml<?xml version="1.0" encoding="utf-8"?><resources>    <!-- Material Design colors -->    <color name="primary">#6200EE</color>    <color name="primary_dark">#3700B3</color>    <color name="accent">#03DAC5</color>


# Page 33

        <!-- Text colors -->    <color name="text_primary">#000000</color>    <color name="text_secondary">#666666</color>        <!-- Background colors -->    <color name="background">#FFFFFF</color>    <color name="background_dark">#121212</color>        <!-- With alpha -->    <color name="overlay">#80000000</color>  <!-- 50% black --></resources>
```
**Using Colors: **
```java// In codeint color = ContextCompat.getColor(this, R.color.primary);textView.setTextColor(color);// OrtextView.setTextColor(getResources().getColor(R.color.primary, null));
```
```xml<!-- In XML --><View    android:layout_width="match_parent"    android:layout_height="50dp"    android:background="@color/primary" />
```Dimension Resources
**res/values/dimens.xml: **
```xml<?xml version="1.0" encoding="utf-8"?><resources>    <!-- Font sizes -->    <dimen name="text_size_small">12sp</dimen>    <dimen name="text_size_medium">16sp</dimen>


# Page 34

    <dimen name="text_size_large">20sp</dimen>        <!-- Spacing -->    <dimen name="spacing_small">8dp</dimen>    <dimen name="spacing_medium">16dp</dimen>    <dimen name="spacing_large">24dp</dimen>        <!-- Sizes -->    <dimen name="button_height">48dp</dimen>    <dimen name="icon_size">24dp</dimen></resources>
```
**Using Dimensions: **
```java// In codefloat textSize = getResources().getDimension(R.dimen.text_size_large);textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize);int padding = getResources().getDimensionPixelSize(R.dimen.spacing_medium);view.setPadding(padding, padding, padding, padding);
```
```xml<!-- In XML --><TextView    android:layout_width="wrap_content"    android:layout_height="wrap_content"    android:textSize="@dimen/text_size_large"    android:padding="@dimen/spacing_medium" />
```Drawable Resources
**Types of Drawables: **1. Bitmap images (PNG, JPEG, WebP)2. Vector drawables (XML)3. Shape drawables (XML)4. State list drawables5. Layer list drawables


# Page 35

**Vector Drawable (res/drawable/ic_heart.xml): **
```xml<vector xmlns:android="http://schemas.android.com/apk/res/android"    android:width="24dp"    android:height="24dp"    android:viewportWidth="24"    android:viewportHeight="24">    <path        android:fillColor="#FF0000"        android:pathData="M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0.81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19.58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8.55,11.54L12,21.35z"/></vector>
```
**Shape Drawable (res/drawable/rounded_button.xml): **
```xml<?xml version="1.0" encoding="utf-8"?><shape xmlns:android="http://schemas.android.com/apk/res/android"    android:shape="rectangle">        <solid android:color="@color/primary" />        <corners android:radius="8dp" />        <stroke        android:width="2dp"        android:color="@color/primary_dark" />        <padding        android:left="16dp"        android:right="16dp"        android:top="8dp"        android:bottom="8dp" /></shape>
```
**State List Drawable (res/drawable/button_selector.xml): **
```xml<?xml version="1.0" encoding="utf-8"?><selector xmlns:android="http://schemas.android.com/apk/res/android">


# Page 36

    <item android:state_pressed="true" android:drawable="@color/primary_dark" />    <item android:state_enabled="false" android:drawable="@color/gray" />    <item android:drawable="@color/primary" /></selector>
```
**Using Drawables: **
```java// In codeDrawable drawable = ContextCompat.getDrawable(this, R.drawable.ic_heart);imageView.setImageDrawable(drawable);// Set as backgroundview.setBackground(drawable);
```
```xml<!-- In XML --><ImageView    android:layout_width="wrap_content"    android:layout_height="wrap_content"    android:src="@drawable/ic_heart" /><Button    android:layout_width="wrap_content"    android:layout_height="wrap_content"    android:background="@drawable/button_selector" />
```Configuration QualifiersAndroid automatically selects appropriate resources based on device configuration.
**Common Qualifiers: **
```res/├── layout/              # Default├── layout-land/         # Landscape├── layout-port/         # Portrait


# Page 37

├── layout-sw600dp/      # Tablets (smallest width 600dp)├── layout-large/        # Large screens├── values/              # Default├── values-es/           # Spanish├── values-fr/           # French├── values-night/        # Dark mode├── drawable-mdpi/       # Medium density (~160dpi)├── drawable-hdpi/       # High density (~240dpi)├── drawable-xhdpi/      # Extra high density (~320dpi)└── drawable-xxhdpi/     # Extra extra high density (~480dpi)
```
**Example: Supporting Multiple Languages **
**res/values/strings.xml (English): **
```xml<resources>    <string name="welcome">Welcome</string>    <string name="settings">Settings</string></resources>
```
**res/values-es/strings.xml (Spanish): **
```xml<resources>    <string name="welcome">Bienvenido</string>    <string name="settings">Configuración</string></resources>
```
**res/values-fr/strings.xml (French): **
```xml<resources>    <string name="welcome">Bienvenue</string>    <string name="settings">Paramètres</string></resources>
```Android automatically picks the right strings based on device language!


# Page 38

AssetsAssets are raw files stored in `app/src/main/assets/ ` directory.
**Difference from Resources: **No auto-generated R.java IDsAccessed by file pathNo automatic density or configuration handlingUseful for: databases, fonts, large data files
**Accessing Assets: **
```javapublic class AssetsDemo extends AppCompatActivity {        private String readTextFromAssets(String filename) {        try {            AssetManager assetManager = getAssets();            InputStream inputStream = assetManager.open(filename);                        BufferedReader reader = new BufferedReader(                new InputStreamReader(inputStream));                        StringBuilder text = new StringBuilder();            String line;            while ((line = reader.readLine()) != null) {                text.append(line).append('\n');            }                        inputStream.close();            return text.toString();                    } catch (IOException e) {            e.printStackTrace();            return null;        }    }        private void loadDatabase() {        try {            AssetManager assetManager = getAssets();            InputStream inputStream = assetManager.open("database.db");


# Page 39

                        // Copy to device storage            File dbFile = new File(getDatabasePath("mydb.db").getPath());            OutputStream outputStream = new FileOutputStream(dbFile);                        byte[] buffer = new byte[1024];            int length;            while ((length = inputStream.read(buffer)) > 0) {                outputStream.write(buffer, 0, length);            }                        outputStream.flush();            outputStream.close();            inputStream.close();                    } catch (IOException e) {            e.printStackTrace();        }    }}
```
**Reflection: ** When would you use assets instead of resources? What are the trade-offs?Application LifecycleProcess LifecycleAndroid manages app processes based on their importance and system resources.
**Process Priority (Highest to Lowest): **1. **Foreground Process **Activity in foreground (user is interacting)Service executing onStartCommand(), onCreate(), or onDestroy()BroadcastReceiver executing onReceive()


# Page 40

2. **Visible Process **Activity visible but not in foreground (dialog on top)Foreground service3. **Service Process **Service running (started with startService())4. **Cached Process **Not currently neededKept in LRU cacheKilled when system needs memory
**Process Lifecycle Example: **
```javapublic class MyApplication extends Application {        @Override    public void onCreate() {        super.onCreate();        Log.d("Lifecycle", "Application Created - Process Started");    }        @Override    public void onLowMemory() {        super.onLowMemory();        Log.w("Lifecycle", "Low Memory - Clear Caches");        // Release memory    }        @Override    public void onTrimMemory(int level) {        super.onTrimMemory(level);                switch (level) {            case TRIM_MEMORY_RUNNING_CRITICAL:                Log.w("Lifecycle", "Memory Critical - Release Everything Possible");                break;            case TRIM_MEMORY_BACKGROUND:                Log.w("Lifecycle", "App in Background - System Needs Memory");                break;


# Page 41

            case TRIM_MEMORY_COMPLETE:                Log.w("Lifecycle", "App Being Killed Soon");                break;        }    }}
```Task and Back Stack
**Task: ** A collection of activities users interact with when performing a certain job.
**Back Stack: ** LIFO stack of activities in a task.
```User navigates through activities:Task 1:┌──────────────┐│  Activity D  │  ← Current (Top)├──────────────┤│  Activity C  │├──────────────┤│  Activity B  │├──────────────┤│  Activity A  │  ← Base└──────────────┘Back button pressed:┌──────────────┐│  Activity C  │  ← Now on top├──────────────┤│  Activity B  │├──────────────┤│  Activity A  │  ← Base└──────────────┘
```
**Example: **
```java// Activity A


# Page 42

public class ActivityA extends AppCompatActivity {    @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_a);                findViewById(R.id.nextButton).setOnClickListener(v -> {            startActivity(new Intent(this, ActivityB.class));            // ActivityB pushed onto stack        });    }}// Activity Bpublic class ActivityB extends AppCompatActivity {    @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_b);                // Back button will pop this activity        // Returns to Activity A    }}
```Configuration ChangesConfiguration changes (rotation, language change) destroy and recreate activities.
**Handling Configuration Changes: **
```javapublic class ConfigChangeActivity extends AppCompatActivity {    private String data;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                // Restore state


# Page 43

        if (savedInstanceState != null) {            data = savedInstanceState.getString("data");            Log.d("Lifecycle", "State restored: " + data);        } else {            data = "Initial data";        }                TextView textView = findViewById(R.id.textView);        textView.setText(data);    }        @Override    protected void onSaveInstanceState(Bundle outState) {        super.onSaveInstanceState(outState);                // Save state before destruction        outState.putString("data", data);        Log.d("Lifecycle", "State saved: " + data);    }        @Override    protected void onRestoreInstanceState(Bundle savedInstanceState) {        super.onRestoreInstanceState(savedInstanceState);                // Restore state after onCreate        data = savedInstanceState.getString("data");        Log.d("Lifecycle", "State restored in onRestoreInstanceState: " + data);    }}
```
**Preventing Recreation (Use Sparingly): **
```xml<!-- In AndroidManifest.xml --><activity    android:name=".MainActivity"    android:configChanges="orientation|screenSize|keyboardHidden"></activity>
```
```java


# Page 44

@Overridepublic void onConfigurationChanged(Configuration newConfig) {    super.onConfigurationChanged(newConfig);        // Handle configuration change manually    if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {        Log.d("Config", "Landscape");    } else {        Log.d("Config", "Portrait");    }}
```
**Critical Question: ** When should you prevent activity recreation vs. properly saving/restoring state?SummaryKey Concepts Covered1. **Android Architecture **Layered architecture from Linux kernel to appsAndroid Runtime (ART) executes appsFramework provides APIs for development2. **Application Components **Activities: UI screensServices: Background operationsBroadcast Receivers: System event listenersContent Providers: Data sharingIntents: Component communication3. **Application Class **Global application stateCreated first, destroyed lastInitialize app-wide resourcesHandle memory warnings


# Page 45

4. **Context **Bridge to Android systemApplication vs Activity contextAvoid memory leaks with proper usage5. **Android Manifest **App configuration fileDeclare componentsRequest permissionsSet app metadata6. **Resources **Separate content from codeSupport multiple configurationsStrings, colors, dimensions, drawablesAssets for raw files7. **Application Lifecycle **Process prioritiesTask and back stackConfiguration changesBest Practices Summary
```java// ✓ Use Application context for singletonspublic class MyManager {    private Context context;        public MyManager(Context context) {        this.context = context.getApplicationContext();    }}// ✓ Declare all components in manifest<activity android:name=".MainActivity" /><service android:name=".MyService" />


# Page 46

// ✓ Use resources for all user-facing textgetString(R.string.welcome_message);// ✓ Save state in onSaveInstanceState@Overrideprotected void onSaveInstanceState(Bundle outState) {    super.onSaveInstanceState(outState);    outState.putString("key", data);}// ✓ Request dangerous permissions at runtimeif (ContextCompat.checkSelfPermission(this, permission)        != PackageManager.PERMISSION_GRANTED) {    ActivityCompat.requestPermissions(this,         new String[]{permission}, REQUEST_CODE);}
```Common Pitfalls to Avoid1. **Memory Leaks **Don't hold Activity context in long-lived objectsUse Application context or WeakReference2. **Missing Manifest Declarations **All components must be declaredDon't forget permissions3. **Hardcoded Strings **Always use string resourcesSupport internationalization4. **Not Saving State **Always implement onSaveInstanceStateHandle configuration changes properly5. **Wrong Context Usage **Use Activity context for UI operations


# Page 47

Use Application context for app-level operationsPractice Exercises1. Create a custom Application class that initializes a database helper2. Implement a Service that performs background music playback3. Create a BroadcastReceiver that responds to battery level changes4. Set up string resources for multiple languages (English, Spanish)5. Implement proper state saving/restoration for a form with multiple fieldsLooking AheadIn the next session ( **Android Activities **), we'll dive deep into:Activity lifecycle in detailStarting activities and passing dataActivity resultsActivity launch modesTask managementTransitions and animations
**End of Session 3: Android Development Fundamentals **