# Java Basics for Android Development


# Page 1

Java Basics for Android Development
**Course Duration: ** 3 hours  
**Target Audience: ** Students with Java background, new to AndroidTable of Contents1. [Introduction ]()2. [Essential Java Refresher ]()3. [Important Java Concepts for Android ]()4. [Key Java Features Used in Android ]()5. [Summary ]()IntroductionWhy Revisit Java for Android?While you already know Java, Android development uses Java in specific ways:
**Android SDK ** provides specialized classes (Activity, Fragment, View, etc.)
**Lifecycle management ** requires understanding of callbacks and state
**UI interactions ** heavily rely on listeners and event handling
**Memory constraints ** on mobile devices demand efficient code
**Threading ** is critical - UI updates must happen on the main threadKey Differences: Standard Java vs Android JavaStandard JavaAndroid JavaRuns on JVMRuns on Android Runtime (ART)Desktop/server applicationsMobile applications


# Page 2

Fewer memory constraintsLimited device memoryLess focus on lifecycleStrict lifecycle managementStandard Java librariesAndroid SDK + subset of Java librariesEssential Java RefresherClasses, Objects, and ConstructorsIn Android, almost everything is an object. Understanding object creation is fundamental.Basic Class Structure
```javapublic class User {    // Instance variables (fields)    private String name;    private int age;    private String email;        // Constructor    public User(String name, int age, String email) {        this.name = name;        this.age = age;        this.email = email;    }        // Default constructor    public User() {        this.name = "Unknown";        this.age = 0;        this.email = "";    }        // Getter methods    public String getName() {


# Page 3

        return name;    }        public int getAge() {        return age;    }        // Setter methods    public void setName(String name) {        this.name = name;    }}
```Android Example: Creating a Data Model
```javapublic class Contact {    private String name;    private String phoneNumber;    private String email;    private boolean isFavorite;        public Contact(String name, String phoneNumber, String email) {        this.name = name;        this.phoneNumber = phoneNumber;        this.email = email;        this.isFavorite = false;    }        // Getters and setters    public String getName() { return name; }    public void setName(String name) { this.name = name; }        public String getPhoneNumber() { return phoneNumber; }    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }        public boolean isFavorite() { return isFavorite; }    public void setFavorite(boolean favorite) { isFavorite = favorite; }}
```


# Page 4

**Usage in Android Activity: **
```javapublic class ContactActivity extends AppCompatActivity {    @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_contact);                // Creating objects        Contact contact = new Contact("John Doe", "123-456-7890", "john@example.com");                // Using the object        TextView nameView = findViewById(R.id.nameTextView);        nameView.setText(contact.getName());    }}
```Access Modifiers and EncapsulationAccess modifiers control visibility and access to classes, methods, and variables.Access Modifier SummaryModifierClassPackageSubclassWorld
`public `✓✓✓✓
`protected `✓✓✓✗
*default *✓✓✗✗
`private `✓✗✗✗


# Page 5

Example in Android Context
```javapublic class UserProfile {    // Private - only accessible within this class    private String password;        // Protected - accessible in subclasses    protected String userId;        // Public - accessible everywhere    public String username;        // Private method - internal logic    private boolean validatePassword(String pass) {        return pass != null && pass.length() >= 8;    }        // Public method - external interface    public boolean login(String user, String pass) {        if (validatePassword(pass)) {            this.username = user;            return true;        }        return false;    }}
```
**Why Encapsulation Matters in Android: **
```javapublic class MainActivity extends AppCompatActivity {    // BAD: Public access to UI elements    public TextView statusText;    public Button submitButton;        // GOOD: Private with controlled access    private TextView statusText;    private Button submitButton;        private void updateStatus(String message) {


# Page 6

        if (statusText != null) {            statusText.setText(message);        }    }}
```Methods and Method OverloadingMethods define behavior. Android heavily uses method overriding and overloading.Method Basics
```java// Method structurepublic returnType methodName(parameters) {    // method body    return value; // if not void}
```Method OverloadingSame method name, different parameters.
```javapublic class Calculator {    // Overloaded methods    public int add(int a, int b) {        return a + b;    }        public double add(double a, double b) {        return a + b;    }        public int add(int a, int b, int c) {        return a + b + c;


# Page 7

    }}
```Android Example: Toast Messages
```javapublic class ToastHelper {    private Context context;        public ToastHelper(Context context) {        this.context = context;    }        // Simple toast    public void showToast(String message) {        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();    }        // Toast with custom duration    public void showToast(String message, int duration) {        Toast.makeText(context, message, duration).show();    }        // Toast with icon (custom implementation)    public void showToast(String message, int duration, int iconResId) {        // Custom toast implementation with icon        Toast toast = Toast.makeText(context, message, duration);        toast.show();    }}// Usage in ActivityToastHelper helper = new ToastHelper(this);helper.showToast("Hello World");helper.showToast("Success!", Toast.LENGTH_LONG);
```Static vs Instance Members


# Page 8

Understanding static vs instance is crucial for Android development.Static MembersStatic members belong to the class, not to any specific instance.
```javapublic class AppConfig {    // Static variable - shared across all instances    public static final String APP_NAME = "MyApp";    public static final int VERSION_CODE = 1;        // Static variable - mutable    private static int userCount = 0;        // Static method    public static String getAppInfo() {        return APP_NAME + " v" + VERSION_CODE;    }        // Static method accessing static variable    public static void incrementUserCount() {        userCount++;    }        public static int getUserCount() {        return userCount;    }}// Usage - no object neededString appName = AppConfig.APP_NAME;String info = AppConfig.getAppInfo();
```Instance MembersInstance members belong to specific objects.
```java


# Page 9

public class User {    // Instance variables - unique per object    private String name;    private int loginCount;        public User(String name) {        this.name = name;        this.loginCount = 0;    }        // Instance method - operates on specific object    public void login() {        loginCount++;    }        public String getStatus() {        return name + " has logged in " + loginCount + " times";    }}// Each object has its own dataUser user1 = new User("Alice");User user2 = new User("Bob");user1.login();user1.login();user2.login();System.out.println(user1.getStatus()); // Alice has logged in 2 timesSystem.out.println(user2.getStatus()); // Bob has logged in 1 times
```Android Example: Utility Class
```javapublic class StringUtils {    // Static utility methods    public static boolean isEmpty(String str) {        return str == null || str.trim().isEmpty();    }        public static String capitalize(String str) {        if (isEmpty(str)) return str;        return str.substring(0, 1).toUpperCase() + 


# Page 10

str.substring(1).toLowerCase();    }        public static String formatPhoneNumber(String phone) {        if (isEmpty(phone) || phone.length() != 10) {            return phone;        }        return String.format("(%s) %s-%s",             phone.substring(0, 3),            phone.substring(3, 6),            phone.substring(6));    }}// Usage in Activitypublic class MainActivity extends AppCompatActivity {    @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                EditText nameInput = findViewById(R.id.nameInput);        String name = nameInput.getText().toString();                if (!StringUtils.isEmpty(name)) {            name = StringUtils.capitalize(name);            nameInput.setText(name);        }    }}
```The `this ` KeywordThe `this ` keyword refers to the current object instance.Common Uses of `this `
```java


# Page 11

public class Person {    private String name;    private int age;        // 1. Distinguish instance variables from parameters    public Person(String name, int age) {        this.name = name;  // this.name is instance variable        this.age = age;    // age on right is parameter    }        // 2. Call another constructor    public Person(String name) {        this(name, 0);  // Calls Person(String, int)    }        // 3. Pass current object as parameter    public void registerUser(UserManager manager) {        manager.addUser(this);  // Pass this Person object    }        // 4. Return current object for method chaining    public Person setName(String name) {        this.name = name;        return this;  // Return current object    }        public Person setAge(int age) {        this.age = age;        return this;  // Return current object    }}// Method chaining examplePerson person = new Person("John")    .setAge(25)    .setName("John Doe");
```Android Example: Using `this ` in Listeners
```javapublic class MainActivity extends AppCompatActivity {    private TextView resultText;


# Page 12

        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                resultText = findViewById(R.id.resultText);        Button button = findViewById(R.id.button);                // 'this' refers to MainActivity (Context)        button.setOnClickListener(new View.OnClickListener() {            @Override            public void onClick(View v) {                // Need to use MainActivity.this to access outer class                showToast("Button clicked!");            }        });    }        private void showToast(String message) {        // 'this' here refers to MainActivity        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();    }        // Using 'this' as Context    private void startNewActivity() {        Intent intent = new Intent(this, SecondActivity.class);        startActivity(intent);    }}
```Important Java Concepts for AndroidNull Safety and NullPointerExceptionNullPointerException (NPE) is one of the most common crashes in Android apps.


# Page 13

Understanding Null
```javapublic class NullExample {    private String name;        // null by default    private int age;           // 0 by default    private boolean active;    // false by default        public void demonstrateNull() {        String str = null;     // Explicitly null                // These will cause NullPointerException:        // int length = str.length();        // NPE!        // char first = str.charAt(0);       // NPE!        // String upper = str.toUpperCase(); // NPE!    }}
```Preventing NPE: Best Practices
```javapublic class SafeStringHandler {        // Method 1: Check for null before using    public int getLength(String str) {        if (str != null) {            return str.length();        }        return 0;  // Default value    }        // Method 2: Use ternary operator    public String getDisplayText(String text) {        return (text != null) ? text : "No text available";    }        // Method 3: Use Objects.requireNonNull() (API 19+)    public void processText(String text) {        Objects.requireNonNull(text, "Text cannot be null");        // Now safe to use text        System.out.println(text.toUpperCase());


# Page 14

    }        // Method 4: Provide default values    public String formatUsername(String username) {        if (username == null || username.isEmpty()) {            return "Anonymous";        }        return username.trim();    }}
```Android Example: Safe UI Updates
```javapublic class MainActivity extends AppCompatActivity {    private TextView nameText;    private ImageView profileImage;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                nameText = findViewById(R.id.nameText);        profileImage = findViewById(R.id.profileImage);                loadUserData();    }        private void loadUserData() {        // Simulating data that might be null        User user = getUserFromDatabase();                // BAD: Can cause NPE        // nameText.setText(user.getName());                // GOOD: Check for null        if (user != null) {            String name = user.getName();            if (name != null && !name.isEmpty()) {                nameText.setText(name);            } else {


# Page 15

                nameText.setText("Unknown User");            }        }                // BETTER: Multiple checks        if (nameText != null) {  // View might be null            String displayName = (user != null && user.getName() != null)                 ? user.getName()                 : "Guest";            nameText.setText(displayName);        }    }        // Safe Intent data retrieval    private void getIntentData() {        Intent intent = getIntent();        if (intent != null) {            String data = intent.getStringExtra("key");            if (data != null) {                // Use data safely                processData(data);            }        }    }        private void processData(String data) {        // Process data    }        private User getUserFromDatabase() {        // Simulated method        return null;    }}class User {    private String name;        public String getName() {        return name;    }}
```


# Page 16

String ManipulationStrings are immutable in Java and heavily used in Android UIs.String Basics
```javapublic class StringExample {    public void stringBasics() {        // String creation        String str1 = "Hello";           // String literal        String str2 = new String("Hello"); // String object                // String is immutable        String original = "Hello";        String modified = original.concat(" World");        System.out.println(original);  // Still "Hello"        System.out.println(modified);  // "Hello World"    }}
```Common String Operations
```javapublic class StringOperations {        public void commonOperations() {        String text = "  Android Development  ";                // Length        int length = text.length();  // 23                // Trim whitespace        String trimmed = text.trim();  // "Android Development"                // Case conversion        String upper = text.toUpperCase();  // "  ANDROID DEVELOPMENT  "


# Page 17

        String lower = text.toLowerCase();  // "  android development  "                // Substring        String sub = trimmed.substring(0, 7);  // "Android"                // Contains        boolean hasAndroid = trimmed.contains("Android");  // true                // Replace        String replaced = trimmed.replace("Android", "Mobile");  // "Mobile Development"                // Split        String[] words = trimmed.split(" ");  // ["Android", "Development"]                // Starts with / Ends with        boolean starts = trimmed.startsWith("Android");  // true        boolean ends = trimmed.endsWith("Development");  // true                // Character at index        char firstChar = trimmed.charAt(0);  // 'A'                // Index of        int index = trimmed.indexOf("Dev");  // 8    }}
```String Comparison
```javapublic class StringComparison {        public void compareStrings() {        String str1 = "Android";        String str2 = "Android";        String str3 = new String("Android");                // == compares references        System.out.println(str1 == str2);   // true (same reference in string pool)        System.out.println(str1 == str3);   // false (different objects)        


# Page 18

        // equals() compares content        System.out.println(str1.equals(str2));  // true        System.out.println(str1.equals(str3));  // true                // equalsIgnoreCase() - case insensitive        System.out.println("Android".equalsIgnoreCase("ANDROID"));  // true                // compareTo() - lexicographic comparison        System.out.println("Apple".compareTo("Banana"));  // negative (Apple < Banana)        System.out.println("Banana".compareTo("Apple"));  // positive (Banana > Apple)        System.out.println("Apple".compareTo("Apple"));   // 0 (equal)    }}
```StringBuilder for Efficient String Building
```javapublic class StringBuilderExample {        // BAD: Creates many intermediate String objects    public String concatenateStrings(List<String> items) {        String result = "";        for (String item : items) {            result = result + item + ", ";  // Creates new String each iteration        }        return result;    }        // GOOD: Uses StringBuilder    public String concatenateStringsEfficiently(List<String> items) {        StringBuilder sb = new StringBuilder();        for (String item : items) {            sb.append(item);            sb.append(", ");        }        return sb.toString();    }        // StringBuilder methods


# Page 19

    public void stringBuilderOperations() {        StringBuilder sb = new StringBuilder();                sb.append("Hello");           // Add to end        sb.append(" ");        sb.append("World");                sb.insert(5, ",");           // Insert at position: "Hello, World"        sb.delete(5, 6);             // Delete characters: "Hello World"        sb.reverse();                // Reverse: "dlroW olleH"                String result = sb.toString(); // Convert to String    }}
```Android Example: String Resources and Formatting
```javapublic class MainActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                TextView messageText = findViewById(R.id.messageText);                // Using string resources (strings.xml)        String appName = getString(R.string.app_name);                // String formatting with resources        // In strings.xml: <string name="welcome_message">Welcome, %s!</string>        String username = "John";        String welcomeMsg = getString(R.string.welcome_message, username);        messageText.setText(welcomeMsg);                // String formatting with multiple parameters        // In strings.xml: <string name="score_message">Score: %1$d/%2$d</string>        int score = 85;        int total = 100;


# Page 20

        String scoreMsg = getString(R.string.score_message, score, total);                // Manual string formatting        String formatted = String.format("User: %s, Age: %d, Score: %.2f",             "Alice", 25, 95.5);    }        // Validating user input    private boolean validateInput(EditText editText) {        String input = editText.getText().toString().trim();                if (input.isEmpty()) {            editText.setError("This field is required");            return false;        }                if (input.length() < 3) {            editText.setError("Minimum 3 characters required");            return false;        }                return true;    }        // Building dynamic text    private void displayUserInfo(User user) {        StringBuilder info = new StringBuilder();        info.append("Name: ").append(user.getName()).append("\n");        info.append("Email: ").append(user.getEmail()).append("\n");        info.append("Phone: ").append(user.getPhone());                TextView infoText = findViewById(R.id.infoText);        infoText.setText(info.toString());    }}
```Collections: List and ArrayListCollections are fundamental for managing data in Android apps.


# Page 21

List Interface
```javaimport java.util.List;import java.util.ArrayList;public class ListExample {    public void listBasics() {        // List is an interface, ArrayList is an implementation        List<String> names = new ArrayList<>();                // Cannot instantiate interface directly:        // List<String> names = new List<>();  // ERROR!    }}
```ArrayList Operations
```javaimport java.util.ArrayList;import java.util.List;public class ArrayListExample {        public void arrayListOperations() {        // Creating ArrayList        ArrayList<String> fruits = new ArrayList<>();                // Adding elements        fruits.add("Apple");        fruits.add("Banana");        fruits.add("Orange");        fruits.add(1, "Mango");  // Insert at specific index                // Getting elements        String first = fruits.get(0);  // "Apple"        int size = fruits.size();      // 4                // Checking existence        boolean hasApple = fruits.contains("Apple");  // true


# Page 22

        boolean isEmpty = fruits.isEmpty();           // false                // Finding index        int index = fruits.indexOf("Banana");  // 2                // Removing elements        fruits.remove("Orange");        // Remove by value        fruits.remove(0);              // Remove by index                // Updating elements        fruits.set(0, "Strawberry");   // Replace element at index                // Clearing all elements        fruits.clear();                // Creating with initial capacity        ArrayList<Integer> numbers = new ArrayList<>(100);  // Capacity 100    }        // Iterating through ArrayList    public void iterateArrayList() {        ArrayList<String> items = new ArrayList<>();        items.add("Item 1");        items.add("Item 2");        items.add("Item 3");                // Method 1: For-each loop (preferred)        for (String item : items) {            System.out.println(item);        }                // Method 2: Traditional for loop        for (int i = 0; i < items.size(); i++) {            String item = items.get(i);            System.out.println(item);        }                // Method 3: Iterator        java.util.Iterator<String> iterator = items.iterator();        while (iterator.hasNext()) {            String item = iterator.next();            System.out.println(item);        }


# Page 23

    }}
```Generic Types with Collections
```javapublic class GenericCollections {        public void typeSafety() {        // Without generics (old way - avoid)        ArrayList list = new ArrayList();        list.add("String");        list.add(123);        // Can add any type        String str = (String) list.get(0);  // Need casting                // With generics (type-safe)        ArrayList<String> strings = new ArrayList<>();        strings.add("Hello");        // strings.add(123);  // Compile error - type safety!        String str2 = strings.get(0);  // No casting needed                // Custom objects        ArrayList<User> users = new ArrayList<>();        users.add(new User("Alice", 25));        users.add(new User("Bob", 30));                User firstUser = users.get(0);        System.out.println(firstUser.getName());    }}class User {    private String name;    private int age;        public User(String name, int age) {        this.name = name;        this.age = age;    }        public String getName() {        return name;


# Page 24

    }}
```Android Example: Managing Lists
```javapublic class ContactsActivity extends AppCompatActivity {    private ArrayList<Contact> contacts;    private TextView countText;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_contacts);                countText = findViewById(R.id.countText);                // Initialize contacts list        contacts = new ArrayList<>();        loadContacts();        displayContacts();    }        private void loadContacts() {        // Adding contacts        contacts.add(new Contact("Alice", "123-456-7890"));        contacts.add(new Contact("Bob", "234-567-8901"));        contacts.add(new Contact("Charlie", "345-678-9012"));    }        private void displayContacts() {        // Update count        countText.setText("Total Contacts: " + contacts.size());                // Display all contacts        StringBuilder display = new StringBuilder();        for (Contact contact : contacts) {            display.append(contact.getName())                   .append(": ")                   .append(contact.getPhone())                   .append("\n");        }


# Page 25

    }        private void addContact(String name, String phone) {        Contact newContact = new Contact(name, phone);        contacts.add(newContact);                // Update UI        countText.setText("Total Contacts: " + contacts.size());                Toast.makeText(this, "Contact added!", Toast.LENGTH_SHORT).show();    }        private void removeContact(int position) {        if (position >= 0 && position < contacts.size()) {            Contact removed = contacts.remove(position);            Toast.makeText(this, removed.getName() + " removed",                 Toast.LENGTH_SHORT).show();                        // Update UI            countText.setText("Total Contacts: " + contacts.size());        }    }        private Contact findContactByName(String name) {        for (Contact contact : contacts) {            if (contact.getName().equalsIgnoreCase(name)) {                return contact;            }        }        return null;  // Not found    }        private ArrayList<Contact> searchContacts(String query) {        ArrayList<Contact> results = new ArrayList<>();                for (Contact contact : contacts) {            if (contact.getName().toLowerCase().contains(query.toLowerCase())) {                results.add(contact);            }        }                return results;


# Page 26

    }}class Contact {    private String name;    private String phone;        public Contact(String name, String phone) {        this.name = name;        this.phone = phone;    }        public String getName() {        return name;    }        public String getPhone() {        return phone;    }}
```List vs ArrayList
```javapublic class ListVsArrayList {        // Good: Program to interface    public List<String> getNames() {        List<String> names = new ArrayList<>();        names.add("Alice");        names.add("Bob");        return names;  // Can change implementation later    }        // Less flexible: Returns specific implementation    public ArrayList<String> getNamesArrayList() {        ArrayList<String> names = new ArrayList<>();        names.add("Alice");        names.add("Bob");        return names;  // Locked to ArrayList    }    


# Page 27

    // Best practice in Android    private void displayItems(List<String> items) {        // Works with any List implementation        for (String item : items) {            System.out.println(item);        }    }}
```Interfaces and CallbacksInterfaces define contracts. Android extensively uses interfaces for event handling.Interface Basics
```java// Define an interfacepublic interface Clickable {    void onClick();  // Abstract method (implicitly public abstract)}// Implement the interfacepublic class Button implements Clickable {    @Override    public void onClick() {        System.out.println("Button clicked!");    }}// Using the interfacepublic class InterfaceExample {    public void handleClick(Clickable clickable) {        clickable.onClick();  // Call interface method    }        public void demo() {        Button button = new Button();        handleClick(button);  // Pass object that implements interface


# Page 28

    }}
```Multiple Interface Implementation
```javapublic interface Clickable {    void onClick();}public interface LongClickable {    void onLongClick();}// A class can implement multiple interfacespublic class CustomButton implements Clickable, LongClickable {        @Override    public void onClick() {        System.out.println("Click!");    }        @Override    public void onLongClick() {        System.out.println("Long click!");    }}
```Callback Pattern
```java// Define callback interfacepublic interface DataLoadCallback {    void onDataLoaded(String data);    void onError(String error);}// Class that uses the callbackpublic class DataLoader {    


# Page 29

    public void loadData(DataLoadCallback callback) {        // Simulate loading data        try {            Thread.sleep(1000);            String data = "Loaded data";            callback.onDataLoaded(data);  // Success callback        } catch (Exception e) {            callback.onError(e.getMessage());  // Error callback        }    }}// Using the callbackpublic class CallbackExample {    public void demo() {        DataLoader loader = new DataLoader();                loader.loadData(new DataLoadCallback() {            @Override            public void onDataLoaded(String data) {                System.out.println("Success: " + data);            }                        @Override            public void onError(String error) {                System.out.println("Error: " + error);            }        });    }}
```Android Example: Click Listeners
```javapublic class MainActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                Button button = findViewById(R.id.button);


# Page 30

        TextView textView = findViewById(R.id.textView);                // Method 1: Anonymous inner class implementing interface        button.setOnClickListener(new View.OnClickListener() {            @Override            public void onClick(View v) {                textView.setText("Button clicked!");            }        });                // Method 2: Lambda expression (Java 8+)        button.setOnClickListener(v -> {            textView.setText("Button clicked!");        });                // Method 3: Method reference        button.setOnClickListener(this::handleButtonClick);                // Method 4: Activity implements interface        // See example below    }        private void handleButtonClick(View view) {        TextView textView = findViewById(R.id.textView);        textView.setText("Button clicked!");    }}// Activity implementing interfacepublic class SecondActivity extends AppCompatActivity implements View.OnClickListener {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_second);                Button button1 = findViewById(R.id.button1);        Button button2 = findViewById(R.id.button2);                // Set this activity as listener        button1.setOnClickListener(this);        button2.setOnClickListener(this);


# Page 31

    }        @Override    public void onClick(View v) {        // Handle clicks for multiple buttons        if (v.getId() == R.id.button1) {            handleButton1Click();        } else if (v.getId() == R.id.button2) {            handleButton2Click();        }    }        private void handleButton1Click() {        Toast.makeText(this, "Button 1 clicked", Toast.LENGTH_SHORT).show();    }        private void handleButton2Click() {        Toast.makeText(this, "Button 2 clicked", Toast.LENGTH_SHORT).show();    }}
```Android Example: Custom Callbacks
```java// Define custom callback interfacepublic interface LoginCallback {    void onLoginSuccess(User user);    void onLoginFailure(String error);}// Class using the callbackpublic class AuthManager {        public void login(String username, String password, LoginCallback callback) {        // Simulate authentication        new Thread(() -> {            try {                Thread.sleep(2000);  // Simulate network delay                                // Check credentials                if (username.equals("admin") && password.equals("password")) {


# Page 32

                    User user = new User(username, "admin@example.com");                    callback.onLoginSuccess(user);                } else {                    callback.onLoginFailure("Invalid credentials");                }            } catch (Exception e) {                callback.onLoginFailure(e.getMessage());            }        }).start();    }}// Activity using the AuthManagerpublic class LoginActivity extends AppCompatActivity {    private EditText usernameInput;    private EditText passwordInput;    private Button loginButton;    private ProgressBar progressBar;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_login);                usernameInput = findViewById(R.id.usernameInput);        passwordInput = findViewById(R.id.passwordInput);        loginButton = findViewById(R.id.loginButton);        progressBar = findViewById(R.id.progressBar);                loginButton.setOnClickListener(v -> performLogin());    }        private void performLogin() {        String username = usernameInput.getText().toString();        String password = passwordInput.getText().toString();                progressBar.setVisibility(View.VISIBLE);        loginButton.setEnabled(false);                AuthManager authManager = new AuthManager();        authManager.login(username, password, new LoginCallback() {            @Override            public void onLoginSuccess(User user) {


# Page 33

                // Must update UI on main thread                runOnUiThread(() -> {                    progressBar.setVisibility(View.GONE);                    loginButton.setEnabled(true);                    Toast.makeText(LoginActivity.this,                         "Welcome " + user.getName(),                         Toast.LENGTH_SHORT).show();                    // Navigate to main activity                    startMainActivity();                });            }                        @Override            public void onLoginFailure(String error) {                runOnUiThread(() -> {                    progressBar.setVisibility(View.GONE);                    loginButton.setEnabled(true);                    Toast.makeText(LoginActivity.this,                         "Login failed: " + error,                         Toast.LENGTH_LONG).show();                });            }        });    }        private void startMainActivity() {        Intent intent = new Intent(this, MainActivity.class);        startActivity(intent);        finish();    }}
```Key Java Features Used in AndroidAnonymous ClassesAnonymous classes are unnamed classes defined and instantiated in a single expression.


# Page 34

Basic Anonymous Class
```java// Regular class implementationclass MyClickListener implements View.OnClickListener {    @Override    public void onClick(View v) {        System.out.println("Clicked!");    }}// Using the regular classbutton.setOnClickListener(new MyClickListener());// Anonymous class - defines and creates instance in one expressionbutton.setOnClickListener(new View.OnClickListener() {    @Override    public void onClick(View v) {        System.out.println("Clicked!");    }});
```Anonymous Classes with Custom Logic
```javapublic class AnonymousExample {        public void demonstrateAnonymous() {        // Anonymous class with state        Button button = findViewById(R.id.button);        final int[] clickCount = {0};  // Must be final or effectively final                button.setOnClickListener(new View.OnClickListener() {            @Override            public void onClick(View v) {                clickCount[0]++;                System.out.println("Clicked " + clickCount[0] + " times");            }        });    }}


# Page 35

```Android Example: Multiple Listeners
```javapublic class MainActivity extends AppCompatActivity {    private TextView statusText;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                statusText = findViewById(R.id.statusText);        Button button = findViewById(R.id.button);                // Anonymous class for click listener        button.setOnClickListener(new View.OnClickListener() {            @Override            public void onClick(View v) {                statusText.setText("Button clicked");            }        });                // Anonymous class for long click listener        button.setOnLongClickListener(new View.OnLongClickListener() {            @Override            public boolean onLongClick(View v) {                statusText.setText("Button long clicked");                return true;  // Consume the event            }        });                // Anonymous class for touch listener        button.setOnTouchListener(new View.OnTouchListener() {            @Override            public boolean onTouch(View v, MotionEvent event) {                if (event.getAction() == MotionEvent.ACTION_DOWN) {                    statusText.setText("Button pressed");                } else if (event.getAction() == MotionEvent.ACTION_UP) {                    statusText.setText("Button released");                }                return false;  // Don't consume, let other listeners work


# Page 36

            }        });    }}
```Accessing Outer Class from Anonymous Class
```javapublic class OuterClass extends AppCompatActivity {    private int outerVariable = 10;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                Button button = findViewById(R.id.button);                button.setOnClickListener(new View.OnClickListener() {            @Override            public void onClick(View v) {                // Access outer class variable                System.out.println(outerVariable);                                // Access outer class method                outerMethod();                                // Access outer class instance (this)                // 'this' refers to anonymous class, use OuterClass.this                showToast("Clicked");            }        });    }        private void outerMethod() {        System.out.println("Outer method called");    }        private void showToast(String message) {        // OuterClass.this refers to the Activity        Toast.makeText(OuterClass.this, message, Toast.LENGTH_SHORT).show();    }


# Page 37

}
```Lambda Expressions (Java 8+)Lambda expressions provide a cleaner syntax for anonymous classes with single abstract methods.Lambda Syntax
```java// Anonymous classbutton.setOnClickListener(new View.OnClickListener() {    @Override    public void onClick(View v) {        System.out.println("Clicked");    }});// Lambda expression - much shorter!button.setOnClickListener(v -> System.out.println("Clicked"));// Lambda with multiple statementsbutton.setOnClickListener(v -> {    System.out.println("Clicked");    v.setEnabled(false);});
```Lambda Syntax Variations
```javapublic class LambdaExample {        public void lambdaSyntax() {        Button button = findViewById(R.id.button);                // Full syntax with type        button.setOnClickListener((View v) -> {


# Page 38

            System.out.println("Clicked");        });                // Without parameter type (inferred)        button.setOnClickListener(v -> {            System.out.println("Clicked");        });                // Without braces for single statement        button.setOnClickListener(v -> System.out.println("Clicked"));                // Multiple parameters        button.setOnTouchListener((v, event) -> {            System.out.println("Touch event");            return false;        });                // No parameters        Runnable runnable = () -> System.out.println("Running");                // Return statement        button.setOnLongClickListener(v -> {            System.out.println("Long clicked");            return true;        });                // Single expression with return (no return keyword needed)        button.setOnLongClickListener(v -> true);    }}
```Android Example: Lambda Expressions
```javapublic class MainActivity extends AppCompatActivity {    private TextView resultText;    private int counter = 0;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);


# Page 39

                resultText = findViewById(R.id.resultText);        Button incrementButton = findViewById(R.id.incrementButton);        Button decrementButton = findViewById(R.id.decrementButton);        Button resetButton = findViewById(R.id.resetButton);                // Lambda expressions for click listeners        incrementButton.setOnClickListener(v -> {            counter++;            updateDisplay();        });                decrementButton.setOnClickListener(v -> {            counter--;            updateDisplay();        });                resetButton.setOnClickListener(v -> {            counter = 0;            updateDisplay();            Toast.makeText(this, "Counter reset", Toast.LENGTH_SHORT).show();        });                // Long click with lambda        resetButton.setOnLongClickListener(v -> {            if (counter != 0) {                counter = 0;                updateDisplay();                Toast.makeText(this, "Reset via long click", Toast.LENGTH_SHORT).show();            }            return true;  // Consume the event        });    }        private void updateDisplay() {        resultText.setText("Count: " + counter);    }}
```Lambda with Collections


# Page 40

```javapublic class LambdaCollections {        public void filterAndSort() {        ArrayList<String> names = new ArrayList<>();        names.add("Alice");        names.add("Bob");        names.add("Charlie");        names.add("David");                // Sort with lambda        names.sort((a, b) -> a.compareTo(b));                // Sort reversed        names.sort((a, b) -> b.compareTo(a));                // forEach with lambda        names.forEach(name -> System.out.println(name));                // removeIf with lambda        names.removeIf(name -> name.length() < 4);    }        // Android example: filtering contacts    private ArrayList<Contact> filterContacts(ArrayList<Contact> contacts, String query) {        ArrayList<Contact> filtered = new ArrayList<>();                contacts.forEach(contact -> {            if (contact.getName().toLowerCase().contains(query.toLowerCase())) {                filtered.add(contact);            }        });                return filtered;    }}
```When to Use Lambda vs Anonymous Class
```java


# Page 41

public class LambdaVsAnonymous {        public void comparison() {        Button button = findViewById(R.id.button);                // Use Lambda: Simple, single method interface        button.setOnClickListener(v -> handleClick());                // Use Anonymous Class: Need to access 'this' of the class itself        button.setOnClickListener(new View.OnClickListener() {            @Override            public void onClick(View v) {                // 'this' refers to the OnClickListener instance                registerListener(this);            }        });                // Use Anonymous Class: Need instance variables        button.setOnClickListener(new View.OnClickListener() {            private int clickCount = 0;                        @Override            public void onClick(View v) {                clickCount++;                System.out.println("Clicked " + clickCount + " times");            }        });                // Use Lambda: Cleaner and more readable        ArrayList<String> items = new ArrayList<>();        items.forEach(item -> System.out.println(item));    }        private void handleClick() {        System.out.println("Handled");    }        private void registerListener(View.OnClickListener listener) {        // Register listener    }}
```


# Page 42

The `final ` KeywordThe `final ` keyword has different meanings depending on where it's used.Final Variables
```javapublic class FinalVariables {        public void demonstrateFinal() {        // Final primitive - value cannot change        final int MAX_VALUE = 100;        // MAX_VALUE = 200;  // Compile error!                // Final reference - reference cannot change, but object can        final ArrayList<String> names = new ArrayList<>();        names.add("Alice");  // OK - modifying object        names.add("Bob");    // OK        // names = new ArrayList<>();  // Compile error! Cannot reassign                // Effectively final (Java 8+)        int count = 0;        // Variable is effectively final if not modified after initialization                Button button = findViewById(R.id.button);        button.setOnClickListener(v -> {            // Can use count in lambda because it's effectively final            System.out.println("Count: " + count);            // count++;  // This would make it NOT effectively final        });    }}
```Final in Anonymous Classes and Lambdas
```javapublic class FinalInAnonymous {    


# Page 43

    public void demonstrateFinalRequirement() {        Button button = findViewById(R.id.button);                // Before Java 8: Variables must be explicitly final        final String message = "Hello";        button.setOnClickListener(new View.OnClickListener() {            @Override            public void onClick(View v) {                System.out.println(message);  // OK - message is final            }        });                // Java 8+: Variables must be effectively final        String greeting = "Hi";        button.setOnClickListener(v -> {            System.out.println(greeting);  // OK - greeting is effectively final        });                // This won't work:        int counter = 0;        button.setOnClickListener(v -> {            // counter++;  // Compile error! counter is not effectively final        });                // Workaround: Use array or wrapper class        final int[] counterArray = {0};        button.setOnClickListener(v -> {            counterArray[0]++;  // OK - array reference is final            System.out.println("Count: " + counterArray[0]);        });    }}
```Final Methods
```javapublic class Parent {    // Final method - cannot be overridden    public final void finalMethod() {        System.out.println("This cannot be overridden");    }


# Page 44

        // Regular method - can be overridden    public void regularMethod() {        System.out.println("This can be overridden");    }}public class Child extends Parent {    // Compile error: Cannot override final method    // @Override    // public void finalMethod() { }        @Override    public void regularMethod() {        System.out.println("Overridden!");    }}
```Final Classes
```java// Final class - cannot be extendedpublic final class ImmutableConfig {    private final String apiKey;    private final int timeout;        public ImmutableConfig(String apiKey, int timeout) {        this.apiKey = apiKey;        this.timeout = timeout;    }        public String getApiKey() {        return apiKey;    }        public int getTimeout() {        return timeout;    }}// Compile error: Cannot extend final class// public class ExtendedConfig extends ImmutableConfig { }


# Page 45

```Android Example: Final in Practice
```javapublic class MainActivity extends AppCompatActivity {        // Final fields - assigned in constructor/initialization    private final String APP_NAME = "MyApp";    private final DatabaseHelper dbHelper;        public MainActivity() {        dbHelper = new DatabaseHelper(this);    }        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                // Final local variable        final TextView statusText = findViewById(R.id.statusText);        Button loadButton = findViewById(R.id.loadButton);                // Using final variable in anonymous class        loadButton.setOnClickListener(new View.OnClickListener() {            @Override            public void onClick(View v) {                statusText.setText("Loading...");                loadData(new DataCallback() {                    @Override                    public void onSuccess(String data) {                        statusText.setText("Loaded: " + data);                    }                                        @Override                    public void onError(String error) {                        statusText.setText("Error: " + error);                    }                });            }        });        


# Page 46

        // Effectively final with lambda        String username = "User123";        Button submitButton = findViewById(R.id.submitButton);        submitButton.setOnClickListener(v -> {            // Can use username because it's effectively final            submitData(username);        });    }        private void loadData(DataCallback callback) {        // Simulate data loading    }        private void submitData(String username) {        // Submit data    }}interface DataCallback {    void onSuccess(String data);    void onError(String error);}
```Constants with Final
```javapublic class Constants {    // Public static final - constants    public static final String BASE_URL = "https://api.example.com";    public static final int MAX_RETRY = 3;    public static final long TIMEOUT_MS = 5000;        // Private constructor - prevent instantiation    private Constants() {        throw new AssertionError("Cannot instantiate Constants class");    }}// Usagepublic class ApiClient {    public void makeRequest() {        String url = Constants.BASE_URL + "/users";


# Page 47

        int retries = Constants.MAX_RETRY;        long timeout = Constants.TIMEOUT_MS;    }}
```SummaryKey Takeaways1. **Java Fundamentals for Android: **Classes and objects form the foundation of Android componentsAccess modifiers control visibility and encapsulationStatic vs instance members affect memory and usage patterns2. **Essential Concepts: **
**Null safety ** is critical - always check for null to prevent NPE crashes
**String manipulation ** is frequent in UI operations
**Collections (List/ArrayList) ** manage data in adapters and throughout apps
**Interfaces and callbacks ** enable event handling and asynchronous operations3. **Modern Java Features: **
**Anonymous classes ** implement interfaces inline for listeners
**Lambda expressions ** provide cleaner syntax for functional interfaces
**Final keyword ** ensures immutability and enables usage in closuresCommon Android Patterns
```java// Pattern 1: Safe null checkingif (object != null && object.getValue() != null) {    // Use object safely}// Pattern 2: Callbacks for async operations


# Page 48

interface Callback {    void onSuccess(Result result);    void onError(Error error);}// Pattern 3: Click listeners with lambdasbutton.setOnClickListener(v -> handleClick());// Pattern 4: Building listsArrayList<Item> items = new ArrayList<>();items.add(new Item("Name", "Value"));
```Best Practices1. **Always check for null ** before using objects2. **Use interfaces ** for abstraction and callbacks3. **Prefer StringBuilder ** for building strings in loops4. **Use generics ** with collections for type safety5. **Make variables final ** when they won't change6. **Program to interfaces ** (List instead of ArrayList)7. **Use lambdas ** for cleaner, more readable codeNext StepsIn the next session, we'll cover:
**Java Advanced: ** Inheritance, polymorphism, abstract classes, packages, and exception handlingThese concepts build on today's fundamentals and are essential for understanding Android architecturePractice Exercises1. Create a `Student ` class with fields for name, ID, and grade. Include getters, setters, and a method to display student info.


# Page 49

2. Write a method that safely checks if a string is empty or null without causing NPE.3. Create an ArrayList of your custom objects and implement methods to add, remove, and search items.4. Implement a callback interface for a simulated network request with success and failure callbacks.5. Convert an anonymous class implementation to a lambda expression.
**End of Session 1: Java Basics **