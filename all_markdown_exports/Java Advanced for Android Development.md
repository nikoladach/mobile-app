# Java Advanced for Android Development


# Page 1

Java Advanced for Android DevelopmentTable of Contents1. [Inheritance ]()2. [Polymorphism ]()3. [Abstract Classes ]()4. [Packages and Imports ]()5. [Exception Handling ]()6. [Advanced OOP Concepts ]()7. [Summary ]()InheritanceWhat is Inheritance?Inheritance allows a class to inherit fields and methods from another class, promoting code reuse and establishing relationships between classes.
**Key Concepts: **
**Superclass (Parent) **: The class being inherited from
**Subclass (Child) **: The class that inheritsUses the `extends ` keywordBasic Inheritance Syntax
```java// Superclasspublic class Animal {    protected String name;    protected int age;    


# Page 2

    public Animal(String name, int age) {        this.name = name;        this.age = age;    }        public void eat() {        System.out.println(name + " is eating");    }        public void sleep() {        System.out.println(name + " is sleeping");    }        public String getName() {        return name;    }}// Subclasspublic class Dog extends Animal {    private String breed;        public Dog(String name, int age, String breed) {        super(name, age);  // Call parent constructor        this.breed = breed;    }        // Add new method specific to Dog    public void bark() {        System.out.println(name + " says: Woof!");    }        public String getBreed() {        return breed;    }}// UsageDog myDog = new Dog("Max", 3, "Golden Retriever");myDog.eat();    // Inherited from AnimalmyDog.sleep();  // Inherited from AnimalmyDog.bark();   // Specific to Dog
```


# Page 3

The `super ` KeywordThe `super ` keyword refers to the parent class and has multiple uses:
```javapublic class Vehicle {    protected String brand;    protected int year;        public Vehicle(String brand, int year) {        this.brand = brand;        this.year = year;    }        public void start() {        System.out.println("Vehicle is starting");    }        public String getInfo() {        return brand + " (" + year + ")";    }}public class Car extends Vehicle {    private int numberOfDoors;        public Car(String brand, int year, int numberOfDoors) {        // 1. Call parent constructor        super(brand, year);        this.numberOfDoors = numberOfDoors;    }        @Override    public void start() {        // 2. Call parent method        super.start();        System.out.println("Car engine started");    }        @Override    public String getInfo() {


# Page 4

        // 3. Use parent method in overridden method        return super.getInfo() + " - Doors: " + numberOfDoors;    }}// UsageCar myCar = new Car("Toyota", 2023, 4);myCar.start();// Output:// Vehicle is starting// Car engine startedSystem.out.println(myCar.getInfo());// Output: Toyota (2023) - Doors: 4
```Android Example: Activity Inheritance
**Think about this: ** Every Activity you create in Android extends from another class. Why do you think Android is designed this way?
```java// Android's AppCompatActivity is already a subclasspublic class MainActivity extends AppCompatActivity {    // We inherit all Activity lifecycle methods        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);  // MUST call parent onCreate        setContentView(R.layout.activity_main);                // Our custom code        initializeViews();    }        @Override    protected void onStart() {        super.onStart();  // MUST call parent onStart        // Our custom code    }        @Override


# Page 5

    protected void onResume() {        super.onResume();  // MUST call parent onResume        // Our custom code    }        private void initializeViews() {        // Custom initialization    }}// We can create our own base Activitypublic class BaseActivity extends AppCompatActivity {    protected void showToast(String message) {        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();    }        protected void logEvent(String event) {        Log.d("BaseActivity", event);    }        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        logEvent("Activity Created");    }}// All activities can now extend BaseActivitypublic class LoginActivity extends BaseActivity {    @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_login);                // Can use inherited methods        showToast("Welcome to Login");        logEvent("Login Activity Started");    }        private void handleLogin() {        // Login logic        showToast("Login successful");  // Using inherited method    }


# Page 6

}public class HomeActivity extends BaseActivity {    @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_home);                // Can use inherited methods        showToast("Welcome Home");    }}
```Method OverridingMethod overriding allows a subclass to provide a specific implementation of a method defined in its superclass.
**Rules for Overriding: **1. Method must have the same name2. Method must have the same parameters3. Return type must be the same (or a subtype)4. Access modifier cannot be more restrictive5. Cannot override `final ` methods6. Cannot override `static ` methods (but can hide them)
```javapublic class Shape {    protected String color;        public Shape(String color) {        this.color = color;    }        // Method to be overridden    public double calculateArea() {        return 0;    }    


# Page 7

    public void display() {        System.out.println("Shape with color: " + color);    }}public class Circle extends Shape {    private double radius;        public Circle(String color, double radius) {        super(color);        this.radius = radius;    }        @Override  // Annotation indicates we're overriding    public double calculateArea() {        return Math.PI * radius * radius;    }        @Override    public void display() {        super.display();  // Call parent method        System.out.println("Circle with radius: " + radius);    }}public class Rectangle extends Shape {    private double width;    private double height;        public Rectangle(String color, double width, double height) {        super(color);        this.width = width;        this.height = height;    }        @Override    public double calculateArea() {        return width * height;    }        @Override    public void display() {        super.display();


# Page 8

        System.out.println("Rectangle: " + width + " x " + height);    }}
```Android Example: Custom Views with Inheritance
```java// Custom Button that extends AppCompatButtonpublic class RoundedButton extends androidx.appcompat.widget.AppCompatButton {        // Required constructors    public RoundedButton(Context context) {        super(context);        init();    }        public RoundedButton(Context context, AttributeSet attrs) {        super(context, attrs);        init();    }        public RoundedButton(Context context, AttributeSet attrs, int defStyleAttr) {        super(context, attrs, defStyleAttr);        init();    }        private void init() {        // Custom initialization        setAllCaps(false);        setPadding(40, 20, 40, 20);    }        @Override    protected void onDraw(Canvas canvas) {        // Custom drawing logic        // Draw rounded corners        super.onDraw(canvas);    }}


# Page 9

// Usage in Activitypublic class MainActivity extends AppCompatActivity {    @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                RoundedButton button = findViewById(R.id.roundedButton);        button.setOnClickListener(v -> {            // Handle click        });    }}
```Inheritance Hierarchy
```java// Level 1: Base classpublic class User {    protected String username;    protected String email;        public User(String username, String email) {        this.username = username;        this.email = email;    }        public void displayInfo() {        System.out.println("User: " + username);    }}// Level 2: Intermediate classpublic class Member extends User {    protected String membershipLevel;        public Member(String username, String email, String membershipLevel) {        super(username, email);        this.membershipLevel = membershipLevel;    }    


# Page 10

    @Override    public void displayInfo() {        super.displayInfo();        System.out.println("Membership: " + membershipLevel);    }}// Level 3: Specialized classpublic class PremiumMember extends Member {    private int loyaltyPoints;        public PremiumMember(String username, String email, int loyaltyPoints) {        super(username, email, "Premium");        this.loyaltyPoints = loyaltyPoints;    }        @Override    public void displayInfo() {        super.displayInfo();        System.out.println("Loyalty Points: " + loyaltyPoints);    }        public void redeemPoints(int points) {        if (points <= loyaltyPoints) {            loyaltyPoints -= points;            System.out.println("Redeemed " + points + " points");        }    }}
```
**Reflection Question: ** In the hierarchy above, what advantages do we gain by having three levels instead of just two? What are potential drawbacks?PolymorphismWhat is Polymorphism?


# Page 11

**Polymorphism ** means "many forms" - the ability of an object to take on multiple forms. In Java, this means a parent class reference can refer to a child class object.Types of Polymorphism1. **Compile-time Polymorphism ** (Method Overloading) - covered in Java Basics2. **Runtime Polymorphism ** (Method Overriding) - focus of this sectionRuntime Polymorphism Example
```javapublic class Animal {    public void makeSound() {        System.out.println("Animal makes a sound");    }}public class Dog extends Animal {    @Override    public void makeSound() {        System.out.println("Dog barks: Woof!");    }}public class Cat extends Animal {    @Override    public void makeSound() {        System.out.println("Cat meows: Meow!");    }}public class Bird extends Animal {    @Override    public void makeSound() {        System.out.println("Bird chirps: Tweet!");    }}// Demonstrating polymorphismpublic class PolymorphismDemo {    public void demonstratePolymorphism() {


# Page 12

        // Parent reference, child objects        Animal animal1 = new Dog();        Animal animal2 = new Cat();        Animal animal3 = new Bird();                // The actual method called depends on the object type        animal1.makeSound();  // Output: Dog barks: Woof!        animal2.makeSound();  // Output: Cat meows: Meow!        animal3.makeSound();  // Output: Bird chirps: Tweet!                // Array of Animals        Animal[] animals = {            new Dog(),            new Cat(),            new Bird(),            new Dog()        };                // Process all animals uniformly        for (Animal animal : animals) {            animal.makeSound();  // Correct method called for each type        }    }}
```
**Think About It: ** Why is this powerful? Imagine you need to add a new animal type. What would you need to change in the code above?Polymorphism Benefits
```java// Without polymorphism - rigid, hard to extendpublic class PaymentProcessor {    public void processCreditCard(CreditCard card) {        // Process credit card    }        public void processPayPal(PayPal paypal) {        // Process PayPal    }    


# Page 13

    public void processBankTransfer(BankTransfer transfer) {        // Process bank transfer    }}// With polymorphism - flexible, easy to extendpublic interface PaymentMethod {    void processPayment(double amount);}public class CreditCard implements PaymentMethod {    @Override    public void processPayment(double amount) {        System.out.println("Processing credit card payment: $" + amount);    }}public class PayPal implements PaymentMethod {    @Override    public void processPayment(double amount) {        System.out.println("Processing PayPal payment: $" + amount);    }}public class BankTransfer implements PaymentMethod {    @Override    public void processPayment(double amount) {        System.out.println("Processing bank transfer: $" + amount);    }}// Now we can process any payment method uniformlypublic class PaymentProcessor {    public void processPayment(PaymentMethod method, double amount) {        method.processPayment(amount);    }        // Or process multiple payments    public void processBatch(List<PaymentMethod> payments, double amount) {        for (PaymentMethod payment : payments) {            payment.processPayment(amount);        }    }


# Page 14

}
```Upcasting and Downcasting
```javapublic class Vehicle {    public void start() {        System.out.println("Vehicle starting");    }}public class Car extends Vehicle {    @Override    public void start() {        System.out.println("Car starting with ignition");    }        public void openTrunk() {        System.out.println("Trunk opened");    }}public class CastingExample {    public void demonstrateCasting() {        // Upcasting - automatic, safe        Car car = new Car();        Vehicle vehicle = car;  // Car is automatically cast to Vehicle        vehicle.start();  // Calls Car's start method                // Downcasting - must be explicit, can be risky        Vehicle vehicle2 = new Car();        Car car2 = (Car) vehicle2;  // Explicit cast required        car2.openTrunk();  // Now we can call Car-specific methods                // Dangerous downcasting        Vehicle vehicle3 = new Vehicle();        // Car car3 = (Car) vehicle3;  // ClassCastException at runtime!                // Safe downcasting with instanceof        Vehicle vehicle4 = new Car();        if (vehicle4 instanceof Car) {


# Page 15

            Car car4 = (Car) vehicle4;            car4.openTrunk();  // Safe!        }    }}
```Android Example: Polymorphism with Views
```javapublic class ViewManipulator {        // Polymorphic method - accepts any View    public void hideView(View view) {        view.setVisibility(View.GONE);    }        public void showView(View view) {        view.setVisibility(View.VISIBLE);    }        // Works with any View subclass    public void setupViews() {        Button button = findViewById(R.id.button);        TextView textView = findViewById(R.id.textView);        ImageView imageView = findViewById(R.id.imageView);        EditText editText = findViewById(R.id.editText);                // All are Views, so we can treat them uniformly        hideView(button);        hideView(textView);        showView(imageView);        showView(editText);                // Or in a loop        View[] views = {button, textView, imageView, editText};        for (View view : views) {            view.setEnabled(true);  // Works for all View types        }    }        // Polymorphic method with click listener


# Page 16

    public void setupClickListeners(View... views) {        for (View view : views) {            view.setOnClickListener(v -> {                Toast.makeText(v.getContext(),                     "Clicked: " + v.getClass().getSimpleName(),                     Toast.LENGTH_SHORT).show();            });        }    }}// Using instanceof for type-specific behaviorpublic class SmartViewHandler {    public void handleView(View view) {        // Common behavior for all views        view.setEnabled(true);                // Type-specific behavior        if (view instanceof Button) {            Button button = (Button) view;            button.setAllCaps(false);        } else if (view instanceof TextView) {            TextView textView = (TextView) view;            textView.setTextSize(16);        } else if (view instanceof EditText) {            EditText editText = (EditText) view;            editText.setHint("Enter text");        }    }}
```Android Example: RecyclerView Adapter with Multiple View Types
```javapublic class Message {    public static final int TYPE_TEXT = 0;    public static final int TYPE_IMAGE = 1;        private int type;    private String content;    


# Page 17

    public Message(int type, String content) {        this.type = type;        this.content = content;    }        public int getType() { return type; }    public String getContent() { return content; }}// Base ViewHolderpublic abstract class BaseMessageViewHolder extends RecyclerView.ViewHolder {    public BaseMessageViewHolder(View itemView) {        super(itemView);    }        public abstract void bind(Message message);}// Text message ViewHolderpublic class TextMessageViewHolder extends BaseMessageViewHolder {    private TextView messageText;        public TextMessageViewHolder(View itemView) {        super(itemView);        messageText = itemView.findViewById(R.id.messageText);    }        @Override    public void bind(Message message) {        messageText.setText(message.getContent());    }}// Image message ViewHolderpublic class ImageMessageViewHolder extends BaseMessageViewHolder {    private ImageView messageImage;        public ImageMessageViewHolder(View itemView) {        super(itemView);        messageImage = itemView.findViewById(R.id.messageImage);    }        @Override


# Page 18

    public void bind(Message message) {        // Load image from URL in message content        // Glide.with(itemView).load(message.getContent()).into(messageImage);    }}// Adapter using polymorphismpublic class MessageAdapter extends RecyclerView.Adapter<BaseMessageViewHolder> {    private List<Message> messages;        public MessageAdapter(List<Message> messages) {        this.messages = messages;    }        @Override    public int getItemViewType(int position) {        return messages.get(position).getType();    }        @Override    public BaseMessageViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {        LayoutInflater inflater = LayoutInflater.from(parent.getContext());                if (viewType == Message.TYPE_TEXT) {            View view = inflater.inflate(R.layout.item_text_message, parent, false);            return new TextMessageViewHolder(view);        } else {            View view = inflater.inflate(R.layout.item_image_message, parent, false);            return new ImageMessageViewHolder(view);        }    }        @Override    public void onBindViewHolder(BaseMessageViewHolder holder, int position) {        // Polymorphism! The correct bind method is called        holder.bind(messages.get(position));    }        @Override


# Page 19

    public int getItemCount() {        return messages.size();    }}
```
**Reflection: ** How does polymorphism make the MessageAdapter code cleaner and more maintainable?Abstract ClassesWhat are Abstract Classes?An **abstract class ** is a class that cannot be instantiated and may contain abstract methods (methods without implementation).
**Key Characteristics: **Cannot create objects directlyMay have abstract methods (without body)May have concrete methods (with body)Can have constructorsCan have fieldsUses `abstract ` keywordAbstract Class Syntax
```javapublic abstract class Shape {    protected String color;        // Constructor    public Shape(String color) {        this.color = color;    }        // Abstract method - must be implemented by subclasses


# Page 20

    public abstract double calculateArea();        // Abstract method    public abstract double calculatePerimeter();        // Concrete method - has implementation    public void display() {        System.out.println("Shape with color: " + color);        System.out.println("Area: " + calculateArea());    }        // Getter    public String getColor() {        return color;    }}// Concrete class must implement all abstract methodspublic class Circle extends Shape {    private double radius;        public Circle(String color, double radius) {        super(color);        this.radius = radius;    }        @Override    public double calculateArea() {        return Math.PI * radius * radius;    }        @Override    public double calculatePerimeter() {        return 2 * Math.PI * radius;    }}public class Rectangle extends Shape {    private double width;    private double height;        public Rectangle(String color, double width, double height) {        super(color);


# Page 21

        this.width = width;        this.height = height;    }        @Override    public double calculateArea() {        return width * height;    }        @Override    public double calculatePerimeter() {        return 2 * (width + height);    }}// Usagepublic class AbstractDemo {    public void useShapes() {        // Cannot do: Shape shape = new Shape("red");  // Error!                // Can create concrete subclass objects        Shape circle = new Circle("blue", 5);        Shape rectangle = new Rectangle("green", 4, 6);                // Polymorphism with abstract class        Shape[] shapes = {circle, rectangle};        for (Shape shape : shapes) {            shape.display();  // Calls overridden methods        }    }}
```Abstract Class vs Interface
**When to use Abstract Class: **Share code among related classesHave fields that aren't static or finalNeed constructorsHave a mix of implemented and abstract methodsEstablish an "is-a" relationship


# Page 22

**When to use Interface: **Unrelated classes implementing same behaviorSpecify behavior without implementationSupport multiple inheritance of typeEstablish a "can-do" relationship
```java// Abstract class - shared implementationpublic abstract class Animal {    protected String name;    protected int age;        public Animal(String name, int age) {        this.name = name;        this.age = age;    }        // Concrete method - shared by all animals    public void sleep() {        System.out.println(name + " is sleeping");    }        // Abstract method - each animal sounds different    public abstract void makeSound();}// Interface - capabilitypublic interface Swimmable {    void swim();}// Class can extend abstract class AND implement interfacepublic class Duck extends Animal implements Swimmable {        public Duck(String name, int age) {        super(name, age);    }        @Override    public void makeSound() {        System.out.println(name + " says: Quack!");


# Page 23

    }        @Override    public void swim() {        System.out.println(name + " is swimming");    }}
```Android Example: Abstract Base Activity
```java// Abstract base activity with common functionalitypublic abstract class BaseActivity extends AppCompatActivity {    protected ProgressBar progressBar;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(getLayoutResId());  // Abstract method                initializeViews();        setupToolbar();        initializeData();  // Abstract method    }        // Abstract method - each activity provides its layout    protected abstract int getLayoutResId();        // Abstract method - each activity initializes its own data    protected abstract void initializeData();        // Concrete method - shared functionality    protected void initializeViews() {        progressBar = findViewById(R.id.progressBar);        if (progressBar != null) {            hideProgress();        }    }        // Concrete method - shared functionality    protected void setupToolbar() {


# Page 24

        Toolbar toolbar = findViewById(R.id.toolbar);        if (toolbar != null) {            setSupportActionBar(toolbar);            if (getSupportActionBar() != null) {                getSupportActionBar().setDisplayHomeAsUpEnabled(true);            }        }    }        // Utility methods - shared by all activities    protected void showProgress() {        if (progressBar != null) {            progressBar.setVisibility(View.VISIBLE);        }    }        protected void hideProgress() {        if (progressBar != null) {            progressBar.setVisibility(View.GONE);        }    }        protected void showToast(String message) {        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();    }        protected void showError(String error) {        new AlertDialog.Builder(this)            .setTitle("Error")            .setMessage(error)            .setPositiveButton("OK", null)            .show();    }}// Concrete activity extending basepublic class LoginActivity extends BaseActivity {    private EditText emailInput;    private EditText passwordInput;    private Button loginButton;        @Override    protected int getLayoutResId() {


# Page 25

        return R.layout.activity_login;  // Provide layout    }        @Override    protected void initializeData() {        // Initialize login-specific data        emailInput = findViewById(R.id.emailInput);        passwordInput = findViewById(R.id.passwordInput);        loginButton = findViewById(R.id.loginButton);                loginButton.setOnClickListener(v -> handleLogin());    }        private void handleLogin() {        showProgress();  // Using inherited method                String email = emailInput.getText().toString();        String password = passwordInput.getText().toString();                // Simulate login        new Handler().postDelayed(() -> {            hideProgress();  // Using inherited method            showToast("Login successful");  // Using inherited method        }, 2000);    }}public class ProfileActivity extends BaseActivity {    private TextView nameText;    private TextView emailText;        @Override    protected int getLayoutResId() {        return R.layout.activity_profile;    }        @Override    protected void initializeData() {        nameText = findViewById(R.id.nameText);        emailText = findViewById(R.id.emailText);                loadProfileData();    }


# Page 26

        private void loadProfileData() {        showProgress();  // Using inherited method                // Load data        new Handler().postDelayed(() -> {            nameText.setText("John Doe");            emailText.setText("john@example.com");            hideProgress();  // Using inherited method        }, 1000);    }}
```Android Example: Abstract Data Loader
```javapublic abstract class DataLoader<T> {    protected Context context;    protected DataCallback<T> callback;        public DataLoader(Context context) {        this.context = context;    }        // Abstract method - subclasses define how to load data    protected abstract T loadDataFromSource();        // Abstract method - subclasses define how to validate data    protected abstract boolean validateData(T data);        // Concrete method - shared loading logic    public void loadData(DataCallback<T> callback) {        this.callback = callback;                new Thread(() -> {            try {                // Common loading logic                T data = loadDataFromSource();  // Calls abstract method                                if (validateData(data)) {  // Calls abstract method                    notifySuccess(data);


# Page 27

                } else {                    notifyError("Invalid data");                }            } catch (Exception e) {                notifyError(e.getMessage());            }        }).start();    }        // Utility methods    protected void notifySuccess(T data) {        if (callback != null) {            callback.onSuccess(data);        }    }        protected void notifyError(String error) {        if (callback != null) {            callback.onError(error);        }    }        // Callback interface    public interface DataCallback<T> {        void onSuccess(T data);        void onError(String error);    }}// Concrete implementation for loading userspublic class UserDataLoader extends DataLoader<List<User>> {        public UserDataLoader(Context context) {        super(context);    }        @Override    protected List<User> loadDataFromSource() {        // Load from API, database, etc.        List<User> users = new ArrayList<>();        // Simulate data loading        users.add(new User("Alice", "alice@example.com"));        users.add(new User("Bob", "bob@example.com"));


# Page 28

        return users;    }        @Override    protected boolean validateData(List<User> data) {        return data != null && !data.isEmpty();    }}// Concrete implementation for loading productspublic class ProductDataLoader extends DataLoader<List<Product>> {        public ProductDataLoader(Context context) {        super(context);    }        @Override    protected List<Product> loadDataFromSource() {        // Load products        List<Product> products = new ArrayList<>();        // Load from source        return products;    }        @Override    protected boolean validateData(List<Product> data) {        return data != null && !data.isEmpty();    }}// Usage in Activitypublic class MainActivity extends AppCompatActivity {    @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                UserDataLoader userLoader = new UserDataLoader(this);        userLoader.loadData(new DataLoader.DataCallback<List<User>>() {            @Override            public void onSuccess(List<User> users) {                // Update UI with users            }


# Page 29

                        @Override            public void onError(String error) {                Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();            }        });    }}
```
**Question to Consider: ** In the DataLoader example, what are the advantages of having the loading logic in the abstract class rather than having each subclass implement everything?Packages and ImportsWhat are Packages?Packages are containers for classes, preventing naming conflicts and controlling access.
**Benefits: **Organize related classesAvoid naming conflictsControl access with package-private visibilityMake code more maintainablePackage Declaration and Structure
```java// File: com/example/myapp/models/User.javapackage com.example.myapp.models;public class User {    private String name;    private String email;    


# Page 30

    // Class implementation}// File: com/example/myapp/models/Product.javapackage com.example.myapp.models;public class Product {    private String name;    private double price;        // Class implementation}// File: com/example/myapp/activities/MainActivity.javapackage com.example.myapp.activities;// Import classes from other packagesimport com.example.myapp.models.User;import com.example.myapp.models.Product;public class MainActivity extends AppCompatActivity {    private User currentUser;    private List<Product> products;        // Activity implementation}
```Types of Imports
```javapackage com.example.myapp.activities;// 1. Import specific classimport com.example.myapp.models.User;// 2. Import all classes from package (wildcard)import com.example.myapp.models.*;// 3. Import static membersimport static java.lang.Math.PI;import static java.lang.Math.sqrt;


# Page 31

// 4. Android framework importsimport android.os.Bundle;import android.widget.Button;import android.widget.TextView;import androidx.appcompat.app.AppCompatActivity;// 5. Java standard library importsimport java.util.ArrayList;import java.util.List;public class MainActivity extends AppCompatActivity {        public void demonstrateImports() {        // Using imported classes        User user = new User("John", "john@example.com");                // Using static import        double radius = 5;        double area = PI * radius * radius;  // No need for Math.PI        double value = sqrt(16);  // No need for Math.sqrt                // Using ArrayList from java.util        List<String> items = new ArrayList<>();    }}
```Android Package Structure (Best Practices)
```com.example.myapp/├── activities/│   ├── MainActivity.java│   ├── LoginActivity.java│   └── ProfileActivity.java│├── fragments/│   ├── HomeFragment.java│   └── SettingsFragment.java│├── adapters/


# Page 32

│   ├── UserAdapter.java│   └── ProductAdapter.java│├── models/│   ├── User.java│   ├── Product.java│   └── Order.java│├── utils/│   ├── StringUtils.java│   ├── DateUtils.java│   └── NetworkUtils.java│├── database/│   ├── AppDatabase.java│   ├── UserDao.java│   └── ProductDao.java│└── network/    ├── ApiService.java    └── ApiClient.java
```Package Example
```java// File: com/example/myapp/models/User.javapackage com.example.myapp.models;public class User {    private String id;    private String name;    private String email;        public User(String id, String name, String email) {        this.id = id;        this.name = name;        this.email = email;    }        // Getters    public String getId() { return id; }


# Page 33

    public String getName() { return name; }    public String getEmail() { return email; }}// File: com/example/myapp/utils/Validator.javapackage com.example.myapp.utils;public class Validator {    public static boolean isValidEmail(String email) {        return email != null && email.contains("@");    }        public static boolean isValidName(String name) {        return name != null && !name.trim().isEmpty();    }}// File: com/example/myapp/activities/MainActivity.javapackage com.example.myapp.activities;import android.os.Bundle;import android.widget.Button;import android.widget.EditText;import android.widget.Toast;import androidx.appcompat.app.AppCompatActivity;import com.example.myapp.models.User;import com.example.myapp.utils.Validator;import java.util.ArrayList;import java.util.List;public class MainActivity extends AppCompatActivity {    private List<User> users;    private EditText nameInput;    private EditText emailInput;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                users = new ArrayList<>();


# Page 34

                nameInput = findViewById(R.id.nameInput);        emailInput = findViewById(R.id.emailInput);        Button addButton = findViewById(R.id.addButton);                addButton.setOnClickListener(v -> addUser());    }        private void addUser() {        String name = nameInput.getText().toString();        String email = emailInput.getText().toString();                // Using Validator from utils package        if (!Validator.isValidName(name)) {            Toast.makeText(this, "Invalid name", Toast.LENGTH_SHORT).show();            return;        }                if (!Validator.isValidEmail(email)) {            Toast.makeText(this, "Invalid email", Toast.LENGTH_SHORT).show();            return;        }                // Create User from models package        User user = new User(            String.valueOf(users.size() + 1),            name,            email        );                users.add(user);        Toast.makeText(this, "User added!", Toast.LENGTH_SHORT).show();    }}
```Access Modifiers with Packages
```java// File: com/example/myapp/models/User.javapackage com.example.myapp.models;


# Page 35

public class User {    // Public - accessible from anywhere    public String name;        // Protected - accessible in same package and subclasses    protected String email;        // Package-private (no modifier) - accessible only in same package    String phone;        // Private - accessible only within this class    private String password;        // Public method - accessible from anywhere    public void setName(String name) {        this.name = name;    }        // Package-private method - accessible only in same package    void updatePhone(String phone) {        this.phone = phone;    }}// File: com/example/myapp/models/Admin.javapackage com.example.myapp.models;public class Admin extends User {    public void demonstrateAccess() {        name = "Admin";      // OK - public        email = "admin@";    // OK - protected (subclass)        phone = "123-456";   // OK - package-private (same package)        // password = "pass"; // ERROR - private    }}// File: com/example/myapp/activities/MainActivity.javapackage com.example.myapp.activities;import com.example.myapp.models.User;public class MainActivity extends AppCompatActivity {    public void testAccess() {


# Page 36

        User user = new User();        user.name = "John";       // OK - public        // user.email = "...";    // ERROR - protected (different package)        // user.phone = "...";    // ERROR - package-private        // user.password = "..."; // ERROR - private                user.setName("John");     // OK - public method        // user.updatePhone("..."); // ERROR - package-private method    }}
```Exception HandlingWhat are Exceptions?Exceptions are events that disrupt the normal flow of a program. Java provides mechanisms to handle these errors gracefully.
**Exception Hierarchy: **
```Throwable├── Error (serious problems, usually not handled)└── Exception    ├── RuntimeException (unchecked)    │   ├── NullPointerException    │   ├── ArrayIndexOutOfBoundsException    │   ├── IllegalArgumentException    │   └── ...    └── IOException (checked)        ├── FileNotFoundException        ├── SQLException        └── ...
```Try-Catch-Finally


# Page 37

```javapublic class ExceptionHandling {        public void basicTryCatch() {        try {            // Code that might throw an exception            int result = 10 / 0;  // ArithmeticException            System.out.println(result);        } catch (ArithmeticException e) {            // Handle the exception            System.out.println("Cannot divide by zero!");            e.printStackTrace();        }                System.out.println("Program continues...");    }        public void multipleCatchBlocks() {        String text = null;        String[] numbers = {"1", "2", "abc"};                try {            System.out.println(text.length());  // NullPointerException            int num = Integer.parseInt(numbers[2]);  // NumberFormatException        } catch (NullPointerException e) {            System.out.println("Null pointer error: " + e.getMessage());        } catch (NumberFormatException e) {            System.out.println("Number format error: " + e.getMessage());        } catch (Exception e) {            // Catch all other exceptions            System.out.println("General error: " + e.getMessage());        }    }        public void tryWithFinally() {        try {            // Code that might throw exception            int result = 10 / 2;            System.out.println("Result: " + result);        } catch (ArithmeticException e) {            System.out.println("Error: " + e.getMessage());        } finally {            // Always executes, even if there's a return statement


# Page 38

            System.out.println("Finally block executed");            // Useful for cleanup: closing files, connections, etc.        }    }}
```Throwing Exceptions
```javapublic class ThrowingExceptions {        public void validateAge(int age) {        if (age < 0) {            // Throw an exception            throw new IllegalArgumentException("Age cannot be negative");        }                if (age < 18) {            throw new IllegalArgumentException("Must be 18 or older");        }                System.out.println("Age is valid: " + age);    }        // Method that throws checked exception    public void readFile(String filename) throws IOException {        // Caller must handle IOException        FileReader reader = new FileReader(filename);        // Read file        reader.close();    }        // Custom exception throwing    public User findUser(String id) throws UserNotFoundException {        // Search for user        User user = searchInDatabase(id);                if (user == null) {            throw new UserNotFoundException("User not found: " + id);        }        


# Page 39

        return user;    }        private User searchInDatabase(String id) {        return null;  // Simulate not found    }}// Custom exception classclass UserNotFoundException extends Exception {    public UserNotFoundException(String message) {        super(message);    }}
```Android Example: Exception Handling
```javapublic class MainActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                Button calculateButton = findViewById(R.id.calculateButton);        EditText numberInput = findViewById(R.id.numberInput);        TextView resultText = findViewById(R.id.resultText);                calculateButton.setOnClickListener(v -> {            try {                // Get input - might be empty or invalid                String input = numberInput.getText().toString();                                if (input.isEmpty()) {                    throw new IllegalArgumentException("Input cannot be empty");                }                                // Parse number - might throw NumberFormatException                int number = Integer.parseInt(input);


# Page 40

                                // Perform calculation                int result = 100 / number;  // Might throw ArithmeticException                                resultText.setText("Result: " + result);                            } catch (NumberFormatException e) {                resultText.setText("Error: Invalid number format");                showErrorDialog("Please enter a valid number");            } catch (ArithmeticException e) {                resultText.setText("Error: Cannot divide by zero");                showErrorDialog("Number cannot be zero");            } catch (IllegalArgumentException e) {                resultText.setText("Error: " + e.getMessage());                showErrorDialog(e.getMessage());            } catch (Exception e) {                resultText.setText("Error: Unexpected error");                showErrorDialog("An unexpected error occurred");                Log.e("MainActivity", "Error", e);            }        });    }        private void showErrorDialog(String message) {        new AlertDialog.Builder(this)            .setTitle("Error")            .setMessage(message)            .setPositiveButton("OK", null)            .show();    }}
```Android Example: Network Request with Exception Handling
```javapublic class NetworkHelper {        public void fetchUserData(String userId, DataCallback callback) {        new Thread(() -> {            try {                // Simulate network request


# Page 41

                if (userId == null || userId.isEmpty()) {                    throw new IllegalArgumentException("User ID cannot be empty");                }                                // Simulate network call that might fail                String data = makeNetworkRequest(userId);                                // Simulate JSON parsing that might fail                User user = parseUser(data);                                // Success - call callback on main thread                runOnUiThread(() -> callback.onSuccess(user));                            } catch (IOException e) {                // Network error                runOnUiThread(() ->                     callback.onError("Network error: " + e.getMessage()));            } catch (JSONException e) {                // Parsing error                runOnUiThread(() ->                     callback.onError("Data parsing error: " + e.getMessage()));            } catch (IllegalArgumentException e) {                // Validation error                runOnUiThread(() ->                     callback.onError("Validation error: " + e.getMessage()));            } catch (Exception e) {                // Unexpected error                runOnUiThread(() ->                     callback.onError("Unexpected error: " + e.getMessage()));                Log.e("NetworkHelper", "Unexpected error", e);            } finally {                // Cleanup code - always executes                Log.d("NetworkHelper", "Request completed");            }        }).start();    }        private String makeNetworkRequest(String userId) throws IOException {        // Simulate network call        if (Math.random() < 0.1) {            throw new IOException("Network timeout");


# Page 42

        }        return "{\"name\":\"John\",\"email\":\"john@example.com\"}";    }        private User parseUser(String jsonData) throws JSONException {        // Simulate parsing        JSONObject json = new JSONObject(jsonData);        return new User(            json.getString("name"),            json.getString("email")        );    }        private void runOnUiThread(Runnable action) {        new Handler(Looper.getMainLooper()).post(action);    }        public interface DataCallback {        void onSuccess(User user);        void onError(String error);    }}
```Try-With-Resources (Java 7+)
```javapublic class ResourceManagement {        // Old way - manual resource management    public void readFileOldWay(String filename) {        BufferedReader reader = null;        try {            reader = new BufferedReader(new FileReader(filename));            String line = reader.readLine();            System.out.println(line);        } catch (IOException e) {            e.printStackTrace();        } finally {            // Must close in finally            if (reader != null) {                try {


# Page 43

                    reader.close();                } catch (IOException e) {                    e.printStackTrace();                }            }        }    }        // New way - try-with-resources (automatic closing)    public void readFileNewWay(String filename) {        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {            String line = reader.readLine();            System.out.println(line);            // reader.close() called automatically        } catch (IOException e) {            e.printStackTrace();        }    }        // Android example with database    public List<User> getUsersFromDatabase() {        List<User> users = new ArrayList<>();                // Using try-with-resources with Cursor        try (Cursor cursor = database.query("users", null, null, null, null, null, null)) {            while (cursor.moveToNext()) {                String name = cursor.getString(cursor.getColumnIndex("name"));                String email = cursor.getString(cursor.getColumnIndex("email"));                users.add(new User(name, email));            }            // cursor.close() called automatically        } catch (Exception e) {            Log.e("Database", "Error reading users", e);        }                return users;    }}
```


# Page 44

**Discussion Point: ** Why is proper exception handling critical in Android development? Consider: crashes, user experience, data integrity.Advanced OOP ConceptsObject Class MethodsEvery class in Java implicitly extends the `Object ` class. Understanding Object methods is important for proper class design.
```javapublic class ObjectMethods {        // Every class has these methods from Object    public void demonstrateObjectMethods() {        Object obj = new Object();                // 1. toString() - string representation        String str = obj.toString();  // "java.lang.Object@hashcode"                // 2. equals() - equality comparison        boolean isEqual = obj.equals(new Object());  // false                // 3. hashCode() - hash code for collections        int hash = obj.hashCode();                // 4. getClass() - runtime class info        Class<?> clazz = obj.getClass();    }}
```Overriding toString()
```javapublic class User {    private String name;


# Page 45

    private String email;    private int age;        public User(String name, String email, int age) {        this.name = name;        this.email = email;        this.age = age;    }        // Without overriding toString()    // Output: com.example.User@4554617c        // Overriding toString() for meaningful output    @Override    public String toString() {        return "User{" +                "name='" + name + '\'' +                ", email='" + email + '\'' +                ", age=" + age +                '}';    }        // Now: System.out.println(user);    // Output: User{name='John', email='john@example.com', age=25}}
```Overriding equals() and hashCode()
```javapublic class Product {    private String id;    private String name;    private double price;        public Product(String id, String name, double price) {        this.id = id;        this.name = name;        this.price = price;    }        // Override equals() for logical equality


# Page 46

    @Override    public boolean equals(Object obj) {        // 1. Check if same reference        if (this == obj) return true;                // 2. Check if null or different class        if (obj == null || getClass() != obj.getClass()) return false;                // 3. Cast and compare fields        Product product = (Product) obj;        return Double.compare(product.price, price) == 0 &&               id.equals(product.id) &&               name.equals(product.name);    }        // Must override hashCode() when overriding equals()    @Override    public int hashCode() {        int result = id.hashCode();        result = 31 * result + name.hashCode();        result = 31 * result + Double.hashCode(price);        return result;    }        @Override    public String toString() {        return "Product{id='" + id + "', name='" + name +                "', price=" + price + "}";    }}// Usagepublic class EqualsDemo {    public void demonstrateEquals() {        Product p1 = new Product("101", "Laptop", 999.99);        Product p2 = new Product("101", "Laptop", 999.99);        Product p3 = p1;                // Without equals(): false (different objects)        // With equals(): true (same values)        System.out.println(p1.equals(p2));  // true        System.out.println(p1 == p2);       // false (different objects)        System.out.println(p1 == p3);       // true (same reference)


# Page 47

                // HashCode must be equal for equal objects        System.out.println(p1.hashCode() == p2.hashCode());  // true    }}
```Android Example: Custom equals() for Data Classes
```javapublic class Contact {    private String id;    private String name;    private String phone;    private String email;        public Contact(String id, String name, String phone, String email) {        this.id = id;        this.name = name;        this.phone = phone;        this.email = email;    }        @Override    public boolean equals(Object obj) {        if (this == obj) return true;        if (obj == null || getClass() != obj.getClass()) return false;                Contact contact = (Contact) obj;        return id.equals(contact.id);  // Compare by ID only    }        @Override    public int hashCode() {        return id.hashCode();    }        @Override    public String toString() {        return name + " (" + phone + ")";    }    


# Page 48

    // Getters    public String getId() { return id; }    public String getName() { return name; }    public String getPhone() { return phone; }    public String getEmail() { return email; }}// Usage in Activitypublic class ContactsActivity extends AppCompatActivity {    private List<Contact> contacts;        private void demonstrateEquals() {        Contact c1 = new Contact("1", "Alice", "123", "alice@example.com");        Contact c2 = new Contact("1", "Alice Updated", "456", "new@example.com");                // Check if contact already exists        if (contacts.contains(c1)) {            int index = contacts.indexOf(c1);            contacts.set(index, c2);  // Update existing        } else {            contacts.add(c1);  // Add new        }    }}
```The `final ` Keyword (Extended)
```java// Final class - cannot be extendedpublic final class ImmutableUser {    private final String name;    private final String email;        public ImmutableUser(String name, String email) {        this.name = name;        this.email = email;    }        public String getName() { return name; }    public String getEmail() { return email; }


# Page 49

        // No setters - truly immutable}// Final method - cannot be overriddenpublic class BaseClass {    public final void criticalMethod() {        // This method's behavior cannot be changed by subclasses        System.out.println("Critical operation");    }        public void regularMethod() {        // Can be overridden    }}
```Composition vs Inheritance
**Composition: ** "Has-a" relationship - prefer composition over inheritance when possible.
```java// Inheritance approachclass Vehicle {    void start() { /* ... */ }    void stop() { /* ... */ }}class Car extends Vehicle {    // Car "is-a" Vehicle}// Composition approachclass Engine {    void start() { System.out.println("Engine starting"); }    void stop() { System.out.println("Engine stopping"); }}class Transmission {    void shiftGear(int gear) {         System.out.println("Shifting to gear " + gear);     }


# Page 50

}class Car {    private Engine engine;        // Car "has-a" Engine    private Transmission transmission;  // Car "has-a" Transmission        public Car() {        this.engine = new Engine();        this.transmission = new Transmission();    }        public void start() {        engine.start();    }        public void drive() {        transmission.shiftGear(1);        transmission.shiftGear(2);    }        public void stop() {        engine.stop();    }}
```Android Example: Composition in Practice
```java// Using composition for better flexibilitypublic class UserProfile {    private User user;              // Has-a User    private Settings settings;      // Has-a Settings    private Statistics stats;       // Has-a Statistics        public UserProfile(User user) {        this.user = user;        this.settings = new Settings();        this.stats = new Statistics();    }        public User getUser() { return user; }


# Page 51

    public Settings getSettings() { return settings; }    public Statistics getStats() { return stats; }}// Activity using compositionpublic class MainActivity extends AppCompatActivity {    private DatabaseHelper dbHelper;      // Has-a DatabaseHelper    private NetworkManager networkManager; // Has-a NetworkManager    private PreferencesManager prefsManager; // Has-a PreferencesManager        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                // Initialize composed objects        dbHelper = new DatabaseHelper(this);        networkManager = new NetworkManager(this);        prefsManager = new PreferencesManager(this);                loadData();    }        private void loadData() {        // Use composed objects        if (networkManager.isConnected()) {            networkManager.fetchData(data -> {                dbHelper.saveData(data);                prefsManager.setLastUpdate(System.currentTimeMillis());            });        }    }}
```
**Reflection: ** When would you choose inheritance over composition? When would you choose composition over inheritance? Can you think of Android examples for each?Summary


# Page 52

Key Takeaways1. **Inheritance: **Code reuse through extends keywordUse super to access parent classMethod overriding for specialized behaviorAndroid Activities and Views use inheritance extensively2. **Polymorphism: **Objects can take multiple formsParent reference can hold child objectsEnables flexible, extensible codeCritical for RecyclerView adapters and event handling3. **Abstract Classes: **Cannot be instantiated directlyMix of abstract and concrete methodsShare common implementation among subclassesPerfect for base Activities and data loaders4. **Packages: **Organize code into logical groupsPrevent naming conflictsControl access with modifiersFollow Android package structure conventions5. **Exception Handling: **Gracefully handle errorsTry-catch-finally blocksThrow exceptions for invalid statesEssential for robust Android apps6. **Advanced Concepts: **Override toString(), equals(), hashCode()Understand final keyword usage


# Page 53

Prefer composition over inheritance when appropriateCommon Patterns in Android
```java// Pattern 1: Base Activity with shared functionalitypublic abstract class BaseActivity extends AppCompatActivity {    protected abstract int getLayoutId();    protected void showToast(String message) { /* ... */ }}// Pattern 2: Polymorphic adaptersList<BaseViewHolder> holders = new ArrayList<>();// Pattern 3: Exception handling in async operationstry {    // Network or database operation} catch (Exception e) {    runOnUiThread(() -> showError(e.getMessage()));}// Pattern 4: Composition for complex objectspublic class ComplexView {    private ImageLoader imageLoader;    private CacheManager cacheManager;}
```Best Practices1. Always call `super ` in overridden lifecycle methods2. Use abstract classes for shared implementation3. Implement equals() and hashCode() for data classes4. Handle exceptions appropriately - never ignore them5. Organize code using packages6. Prefer composition over inheritance for flexibility7. Use polymorphism to write flexible, maintainable codePractice Exercises


# Page 54

1. Create an abstract `Shape ` class with concrete `Circle ` and `Rectangle ` subclasses2. Implement a base Activity class with common functionality3. Create a custom exception class and use it in a validation method4. Design a package structure for a shopping app (products, cart, user, payment)5. Write a polymorphic adapter that handles different message types
**End of Session 2: Java Advanced **Next Session PreviewIn the next session, we'll dive into **Android Development Fundamentals **:Android architecture and componentsApplication lifecycleContext and Application classResources and assetsAndroid Manifest deep dive