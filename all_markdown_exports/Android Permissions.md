# Android Permissions


# Page 1

Android PermissionsTable of Contents1. [Understanding Android Permissions ]()2. [Permission Types ]()3. [Declaring Permissions ]()4. [Runtime Permissions ]()5. [Permission Request Flow ]()6. [Handling Permission Results ]()7. [Common Permissions ]()8. [Best Practices ]()9. [Summary ]()Understanding Android PermissionsThe Security Model
**Scenario: ** Your app wants to access the user's camera to take a profile photo.
**Question: ** Should the app be able to access the camera automatically, or should the user have control?<details><summary>Think about privacy and security...</summary>
**What could go wrong without permissions? **Malicious apps could spy on usersApps could access sensitive data (contacts, location, photos)Privacy violationsData theft


# Page 2

Unauthorized surveillance
**Android's Solution: Permissions **Apps must declare what they want to accessUsers must grant permission before accessUsers can revoke permissions anytimeTransparency and control
**This protects users while allowing legitimate app functionality. **</details>Permission Model Evolution
**Before Android 6.0 (API 23): **
```Install-time permissions↓User sees all permissions during installation↓Accept ALL or don't install
```
**Problem: ** Users had to grant everything upfront, even if they didn't use those features.
**Android 6.0+ (API 23): **
```Runtime permissions↓Request permission when feature is needed↓User decides for each permission↓Can revoke anytime in settings
```
**Better! ** Users understand context and can make informed decisions.


# Page 3

Permission TypesNormal Permissions
**Automatically granted ** - pose minimal risk to user privacy.
**Examples: **
```xml<uses-permission android:name="android.permission.INTERNET" /><uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" /><uses-permission android:name="android.permission.VIBRATE" /><uses-permission android:name="android.permission.WAKE_LOCK" />
```
**Characteristics: **Granted at install timeUser doesn't see a promptCan't be revoked by userLow privacy/security riskDangerous Permissions
**Require runtime request ** - access sensitive user data or device features.
**Examples: **
```xml<!-- Camera and Microphone --><uses-permission android:name="android.permission.CAMERA" /><uses-permission android:name="android.permission.RECORD_AUDIO" /><!-- Location --><uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" /><uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" /><!-- Storage --><uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" /><uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" /><!-- Contacts -->


# Page 4

<uses-permission android:name="android.permission.READ_CONTACTS" /><uses-permission android:name="android.permission.WRITE_CONTACTS" />
```
**Characteristics: **Must request at runtimeUser sees a dialogCan be deniedCan be revoked in settingsPermission GroupsRelated permissions are grouped together:Permission GroupPermissionsCAMERACAMERALOCATIONACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION, ACCESS_BACKGROUND_LOCATIONMICROPHONERECORD_AUDIOPHONEREAD_PHONE_STATE, CALL_PHONE, READ_CALL_LOG, WRITE_CALL_LOGSENSORSBODY_SENSORSSMSSEND_SMS, RECEIVE_SMS, READ_SMS, RECEIVE_MMSSTORAGEREAD_EXTERNAL_STORAGE, WRITE_EXTERNAL_STORAGECALENDARREAD_CALENDAR, WRITE_CALENDARCONTACTSREAD_CONTACTS, WRITE_CONTACTS, GET_ACCOUNTS
**Important: ** Granting one permission in a group may automatically grant others in that group (Android behavior, not guaranteed).


# Page 5

Declaring PermissionsAndroidManifest.xmlAll permissions must be declared in the manifest, even if they require runtime request.
```xml<?xml version="1.0" encoding="utf-8"?><manifest xmlns:android="http://schemas.android.com/apk/res/android"    package="com.example.myapp">    <!-- Normal permissions -->    <uses-permission android:name="android.permission.INTERNET" />    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />        <!-- Dangerous permissions -->    <uses-permission android:name="android.permission.CAMERA" />    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />    <uses-permission android:name="android.permission.READ_CONTACTS" />    <uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />        <application>        ...    </application></manifest>
```Permission Attributes
```xml<!-- Only required for certain Android versions --><uses-permission     android:name="android.permission.WRITE_EXTERNAL_STORAGE"    android:maxSdkVersion="28" /><!-- Not needed on Android 10+ (API 29+) with Scoped Storage --><!-- Optional permission (won't prevent installation if hardware missing) --><uses-permission 


# Page 6

    android:name="android.permission.CAMERA"    android:required="false" />
```Runtime PermissionsCheck if Permission is Granted
```java// Check single permissionif (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)        == PackageManager.PERMISSION_GRANTED) {    // Permission already granted    openCamera();} else {    // Permission not granted - need to request    requestCameraPermission();}
```Request Permission
**Old Way (Deprecated): **
```java// Using request codeprivate static final int CAMERA_PERMISSION_CODE = 100;requestPermissions(new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);@Overridepublic void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {    if (requestCode == CAMERA_PERMISSION_CODE) {        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {            openCamera();        }


# Page 7

    }}
```
**Modern Way (Activity Result API): **
```javapublic class MainActivity extends AppCompatActivity {        // Register permission launcher    private final ActivityResultLauncher<String> requestPermissionLauncher =        registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {            if (isGranted) {                // Permission granted                openCamera();            } else {                // Permission denied                Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show();            }        });        private void checkAndRequestCameraPermission() {        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)                == PackageManager.PERMISSION_GRANTED) {            // Already have permission            openCamera();        } else {            // Request permission            requestPermissionLauncher.launch(Manifest.permission.CAMERA);        }    }        private void openCamera() {        // Camera code here    }}
```Request Multiple Permissions


# Page 8

```javaprivate final ActivityResultLauncher<String[]> requestMultiplePermissionsLauncher =    registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), permissions -> {        boolean allGranted = true;                for (Map.Entry<String, Boolean> entry : permissions.entrySet()) {            if (!entry.getValue()) {                allGranted = false;                break;            }        }                if (allGranted) {            // All permissions granted            proceedWithFeature();        } else {            // Some permissions denied            showPermissionError();        }    });private void requestPermissions() {    requestMultiplePermissionsLauncher.launch(new String[]{        Manifest.permission.CAMERA,        Manifest.permission.RECORD_AUDIO    });}
```Permission Request FlowComplete Permission Flow
```javapublic class PermissionActivity extends AppCompatActivity {        private final ActivityResultLauncher<String> permissionLauncher =


# Page 9

        registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {            if (isGranted) {                // Permission granted - proceed                accessCamera();            } else {                // Permission denied                handlePermissionDenied();            }        });        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                Button cameraButton = findViewById(R.id.cameraButton);        cameraButton.setOnClickListener(v -> checkCameraPermission());    }        private void checkCameraPermission() {        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)                == PackageManager.PERMISSION_GRANTED) {            // Already have permission            accessCamera();                    } else if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {            // Show explanation before requesting            showPermissionRationale();                    } else {            // Request permission            permissionLauncher.launch(Manifest.permission.CAMERA);        }    }        private void showPermissionRationale() {        new AlertDialog.Builder(this)            .setTitle("Camera Permission Needed")            .setMessage("This app needs camera access to take photos for your profile.")


# Page 10

            .setPositiveButton("OK", (dialog, which) -> {                permissionLauncher.launch(Manifest.permission.CAMERA);            })            .setNegativeButton("Cancel", (dialog, which) -> {                dialog.dismiss();            })            .create()            .show();    }        private void handlePermissionDenied() {        if (!shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {            // User selected "Don't ask again" - direct to settings            showSettingsDialog();        } else {            // User denied, but can ask again            Toast.makeText(this,                 "Camera permission is required for this feature",                 Toast.LENGTH_LONG).show();        }    }        private void showSettingsDialog() {        new AlertDialog.Builder(this)            .setTitle("Permission Required")            .setMessage("Camera permission was denied. Please enable it in app settings.")            .setPositiveButton("Open Settings", (dialog, which) -> {                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);                Uri uri = Uri.fromParts("package", getPackageName(), null);                intent.setData(uri);                startActivity(intent);            })            .setNegativeButton("Cancel", (dialog, which) -> {                dialog.dismiss();            })            .create()            .show();    }        private void accessCamera() {


# Page 11

        // Camera access code        Toast.makeText(this, "Opening camera...", Toast.LENGTH_SHORT).show();    }}
```Understanding shouldShowRequestPermissionRationale()
**Question: ** When does `shouldShowRequestPermissionRationale() ` return true?<details><summary>Think about user behavior...</summary>
**Returns TRUE when: **User denied permission previouslyUser hasn't selected "Don't ask again"Good time to show explanation
**Returns FALSE when: **Never requested before (no denial yet)User selected "Don't ask again"Permission is already granted
**Use case: ** Show rationale explaining why you need the permission.</details>Handling Permission ResultsPattern 1: Simple Check and Request
```javapublic class SimplePermissionActivity extends AppCompatActivity {        private final ActivityResultLauncher<String> requestPermission =        registerForActivityResult(new 


# Page 12

ActivityResultContracts.RequestPermission(), granted -> {            if (granted) {                performAction();            } else {                showError("Permission denied");            }        });        private void checkPermission() {        String permission = Manifest.permission.ACCESS_FINE_LOCATION;                if (ContextCompat.checkSelfPermission(this, permission)                 == PackageManager.PERMISSION_GRANTED) {            performAction();        } else {            requestPermission.launch(permission);        }    }        private void performAction() {        // Use the permission    }}
```Pattern 2: Multiple Permissions with Individual Handling
```javaprivate final ActivityResultLauncher<String[]> requestPermissionsLauncher =    registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {                Boolean cameraGranted = result.get(Manifest.permission.CAMERA);        Boolean audioGranted = result.get(Manifest.permission.RECORD_AUDIO);                if (cameraGranted != null && cameraGranted) {            if (audioGranted != null && audioGranted) {                // Both granted                startVideoRecording();            } else {                // Only camera granted                startPhotoCapture();


# Page 13

            }        } else {            // Camera denied            Toast.makeText(this,                 "Camera permission is required",                 Toast.LENGTH_SHORT).show();        }    });
```Pattern 3: Permission Helper Class
```javapublic class PermissionHelper {        public interface PermissionCallback {        void onPermissionGranted();        void onPermissionDenied();        void onPermissionDeniedPermanently();    }        private final Activity activity;    private final ActivityResultLauncher<String> launcher;    private PermissionCallback callback;        public PermissionHelper(ComponentActivity activity) {        this.activity = activity;                this.launcher = activity.registerForActivityResult(            new ActivityResultContracts.RequestPermission(),            granted -> {                if (granted) {                    callback.onPermissionGranted();                } else {                    handleDenied();                }            }        );    }        public void request(String permission, PermissionCallback callback) {        this.callback = callback;


# Page 14

                if (ContextCompat.checkSelfPermission(activity, permission)                 == PackageManager.PERMISSION_GRANTED) {            callback.onPermissionGranted();        } else {            launcher.launch(permission);        }    }        private void handleDenied() {        // Check if user selected "Don't ask again"        // Implementation depends on specific permission        callback.onPermissionDenied();    }}// UsagePermissionHelper permissionHelper = new PermissionHelper(this);permissionHelper.request(Manifest.permission.CAMERA, new PermissionHelper.PermissionCallback() {    @Override    public void onPermissionGranted() {        openCamera();    }        @Override    public void onPermissionDenied() {        Toast.makeText(MainActivity.this,             "Permission denied",             Toast.LENGTH_SHORT).show();    }        @Override    public void onPermissionDeniedPermanently() {        // Show settings dialog    }});
```


# Page 15

Common PermissionsCamera Permission
```java// Manifest<uses-permission android:name="android.permission.CAMERA" /><uses-feature android:name="android.hardware.camera" android:required="false" />// Requestprivate final ActivityResultLauncher<String> cameraPermission =    registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {        if (granted) {            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);            if (takePictureIntent.resolveActivity(getPackageManager()) != null) {                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);            }        }    });cameraPermission.launch(Manifest.permission.CAMERA);
```Location Permission
```java// Manifest<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" /><uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />// Android 10+ (API 29+) - Background location<uses-permission android:name="android.permission.ACCESS_BACKGROUND_LOCATION" />// Requestprivate final ActivityResultLauncher<String[]> locationPermissions =


# Page 16

    registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {        Boolean fineLocation = result.get(Manifest.permission.ACCESS_FINE_LOCATION);        Boolean coarseLocation = result.get(Manifest.permission.ACCESS_COARSE_LOCATION);                if (fineLocation != null && fineLocation) {            // Precise location granted            getCurrentLocation();        } else if (coarseLocation != null && coarseLocation) {            // Approximate location granted            getApproximateLocation();        } else {            // No location permission            showError("Location permission denied");        }    });locationPermissions.launch(new String[]{    Manifest.permission.ACCESS_FINE_LOCATION,    Manifest.permission.ACCESS_COARSE_LOCATION});
```Storage Permission (Pre-Android 10)
```java// Manifest (only needed for Android 9 and below)<uses-permission     android:name="android.permission.READ_EXTERNAL_STORAGE"    android:maxSdkVersion="28" /><uses-permission     android:name="android.permission.WRITE_EXTERNAL_STORAGE"    android:maxSdkVersion="28" />// Android 10+ uses Scoped Storage - no permission needed for app-specific directories// Request (for older Android versions)if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {    storagePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);


# Page 17

} else {    // Use Scoped Storage APIs    saveFileWithScopedStorage();}
```Contacts Permission
```java// Manifest<uses-permission android:name="android.permission.READ_CONTACTS" /><uses-permission android:name="android.permission.WRITE_CONTACTS" />// Requestprivate final ActivityResultLauncher<String> contactsPermission =    registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {        if (granted) {            readContacts();        }    });contactsPermission.launch(Manifest.permission.READ_CONTACTS);// Read contactsprivate void readContacts() {    ContentResolver cr = getContentResolver();    Cursor cursor = cr.query(ContactsContract.Contacts.CONTENT_URI, null, null, null, null);        if (cursor != null && cursor.getCount() > 0) {        while (cursor.moveToNext()) {            String id = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts._ID));            String name = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME));            // Process contact        }        cursor.close();    }}


# Page 18

```Phone Permission
```java// Manifest<uses-permission android:name="android.permission.CALL_PHONE" />// Request and useprivate final ActivityResultLauncher<String> phonePermission =    registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {        if (granted) {            makePhoneCall("1234567890");        }    });private void checkAndCall() {    if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)            == PackageManager.PERMISSION_GRANTED) {        makePhoneCall("1234567890");    } else {        phonePermission.launch(Manifest.permission.CALL_PHONE);    }}private void makePhoneCall(String phoneNumber) {    Intent callIntent = new Intent(Intent.ACTION_CALL);    callIntent.setData(Uri.parse("tel:" + phoneNumber));    startActivity(callIntent);}
```Notification Permission (Android 13+)
```java// Manifest (Android 13+ / API 33+)<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />// Request


# Page 19

if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {    private final ActivityResultLauncher<String> notificationPermission =        registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {            if (granted) {                sendNotification();            } else {                // Notifications won't be shown            }        });        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);}
```Best Practices1. Request at the Right Time
```java// 
✅
 GOOD - Request when user triggers featurecameraButton.setOnClickListener(v -> {    checkCameraPermission();  // Request only when needed});// 
❌
 BAD - Request all permissions at startup@Overrideprotected void onCreate(Bundle savedInstanceState) {    super.onCreate(savedInstanceState);    requestAllPermissions();  // Overwhelming and confusing}
```2. Explain Why You Need Permission
```java// 
✅
 GOOD - Show rationale


# Page 20

if (shouldShowRequestPermissionRationale(Manifest.permission.LOCATION)) {    new AlertDialog.Builder(this)        .setMessage("We need location access to show nearby restaurants")        .setPositiveButton("OK", (d, w) -> requestPermission())        .show();} else {    requestPermission();}// 
❌
 BAD - Request without explanationrequestPermission();  // User doesn't understand why
```3. Handle Denial Gracefully
```java// 
✅
 GOOD - Degrade gracefullyif (!locationPermissionGranted) {    // Offer alternative: manual location entry    showManualLocationDialog();}// 
❌
 BAD - Block all functionalityif (!locationPermissionGranted) {    finish();  // App becomes unusable}
```4. Don't Request Unnecessary Permissions
```java// 
✅
 GOOD - Only request what you need<uses-permission android:name="android.permission.CAMERA" />// 
❌
 BAD - Request permissions you don't use<uses-permission android:name="android.permission.CAMERA" /><uses-permission android:name="android.permission.READ_CONTACTS" /><uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" /><uses-permission android:name="android.permission.RECORD_AUDIO" />// But app only takes photos!
```


# Page 21

5. Check Permission Before Each Use
```java// 
✅
 GOOD - Check every timeprivate void accessCamera() {    if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)            == PackageManager.PERMISSION_GRANTED) {        openCamera();    } else {        requestCameraPermission();    }}// 
❌
 BAD - Assume permission is still grantedprivate void accessCamera() {    openCamera();  // Might crash if revoked}
```6. Use Least Privilege
```java// 
✅
 GOOD - Request coarse location if that's enough<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />// 
❌
 BAD - Request fine location when not needed<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />// But only showing weather by city
```7. Test Permission Scenarios
```java// Test these scenarios:// 1. Permission granted// 2. Permission denied// 3. Permission denied with "Don't ask again"// 4. Permission revoked during app use// 5. Multiple permissions (some granted, some denied)


# Page 22

```8. Direct to Settings When Appropriate
```java// 
✅
 GOOD - When permanently deniedif (permanentlyDenied) {    new AlertDialog.Builder(this)        .setMessage("Permission denied. Enable in Settings.")        .setPositiveButton("Settings", (d, w) -> {            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);            intent.setData(Uri.parse("package:" + getPackageName()));            startActivity(intent);        })        .show();}
```9. Consider Permission Alternatives
```java// Instead of requesting storage permission:// 
✅
 Use Scoped Storage (Android 10+)// 
✅
 Use SAF (Storage Access Framework)// 
✅
 Use app-specific directories// Instead of requesting location permission:// 
✅
 Let user enter location manually// 
✅
 Use IP-based location (less accurate but no permission)// Instead of requesting contacts:// 
✅
 Use Contact Picker (no permission needed)Intent pickContactIntent = new Intent(Intent.ACTION_PICK);pickContactIntent.setType(ContactsContract.Contacts.CONTENT_TYPE);
```10. Background Location Special Handling


# Page 23

```java// Android 10+ requires two-step process for background location// Step 1: Request foreground location firstforegroundLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);// Step 2: After foreground granted, request backgroundif (foregroundLocationGranted) {    new AlertDialog.Builder(this)        .setMessage("This app needs background location to track your runs")        .setPositiveButton("Allow", (d, w) -> {            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {                backgroundLocationLauncher.launch(                    Manifest.permission.ACCESS_BACKGROUND_LOCATION                );            }        })        .show();}
```SummaryCore Concepts Mastered1. **Permission Types **Normal (auto-granted)Dangerous (runtime request)Permission groups2. **Permission Flow **Declare in manifestCheck if grantedRequest if neededHandle result3. **Modern API **


# Page 24

Activity Result APIRequestPermission contractRequestMultiplePermissions contract4. **Best Practices **Request at right timeExplain whyHandle denial gracefullyCheck before each useQuick Reference
**Basic Permission Request: **
```java// 1. Declare in manifest<uses-permission android:name="android.permission.CAMERA" />// 2. Register launcherprivate final ActivityResultLauncher<String> permissionLauncher =    registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {        if (granted) {            // Use permission        } else {            // Handle denial        }    });// 3. Check and requestif (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)        == PackageManager.PERMISSION_GRANTED) {    // Already granted    useCamera();} else {    // Request permission    permissionLauncher.launch(Manifest.permission.CAMERA);}
```Common Permissions Quick List


# Page 25

PermissionPurposeDangerous?INTERNETNetwork accessNoCAMERATake photos/videosYesACCESS_FINE_LOCATIONPrecise locationYesACCESS_COARSE_LOCATIONApproximate locationYesREAD_CONTACTSRead contactsYesWRITE_CONTACTSModify contactsYesREAD_EXTERNAL_STORAGERead filesYes (API ≤28)WRITE_EXTERNAL_STORAGEWrite filesYes (API ≤28)RECORD_AUDIOMicrophone accessYesCALL_PHONEMake callsYesSEND_SMSSend text messagesYesPOST_NOTIFICATIONSShow notificationsYes (API ≥33)Decision Tree
```Need permission?    ↓Is it dangerous?    ↓ YesDeclared in manifest?    ↓ YesCheck if granted?    ↓ NoShould show rationale?    ↓ Maybe (if denied before)Show explanation    ↓Request permission


# Page 26

    ↓Granted?    ↓ YesUse feature
```Common Mistakes1. 
❌
 Not declaring permission in manifest2. 
❌
 Requesting all permissions at startup3. 
❌
 Not checking permission before use4. 
❌
 Assuming permission stays granted5. 
❌
 Not handling permission denial6. 
❌
 Requesting unnecessary permissions7. 
❌
 Not explaining why permission is needed8. 
❌
 Blocking app when permission denied
**End of Android Permissions Section **