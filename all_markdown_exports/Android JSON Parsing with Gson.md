# Android JSON Parsing with Gson


# Page 1

Android JSON Parsing with GsonTable of Contents1. **Understanding JSON and Why We Need Parsing **2. **Introduction to Gson **3. **Setting Up Gson **4. **Basic Serialization and Deserialization **5. **Working with Complex Objects **6. **Collections and Arrays **7. **Nested Objects and Deep Hierarchies **8. **Field Naming Strategies **9. **Null Handling and Optional Fields **10. **Custom Type Adapters **11. **Excluding Fields from Serialization **12. **Generic Types and TypeToken **13. **Date and Time Handling **14. **Gson with Volley and Retrofit **15. **Performance Optimization **16. **Common Pitfalls and Solutions **17. **Best Practices and Design Patterns **18. **Summary **Understanding JSON and Why We Need ParsingWhat is JSON?JSON (JavaScript Object Notation) is a lightweight data-interchange format that's easy for humans to read and write, and easy for machines to parse and generate.
**Question to Consider: ** When you use an app like Twitter or Instagram, the data you see (posts, comments, user profiles) comes from a server. How do you think that data travels across the internet? In what format?


# Page 2

JSON Structure
```json{  "name": "John Doe",  "age": 28,  "email": "john@example.com",  "isActive": true,  "hobbies": ["reading", "hiking", "photography"],  "address": {    "street": "123 Main St",    "city": "New York",    "zip": "10001"  }}
```
**Anatomy of JSON: **
**Objects **: Key-value pairs wrapped in `{ } `
**Arrays **: Ordered lists wrapped in `[ ] `
**Values **: Strings, numbers, booleans, null, objects, or arrays
**Keys **: Always strings (in double quotes)The Challenge: JSON String to Java ObjectThink about this scenario:
```java// Server sends this JSON string:String jsonResponse = "{\"name\":\"John Doe\",\"age\":28}";// You need to use it in your app:TextView nameText = findViewById(R.id.nameText);nameText.setText(???); // How do you extract "John Doe" from the JSON string?
```
**Without a parsing library: **
```java// Manual parsing - tedious and error-pronetry {


# Page 3

    JSONObject json = new JSONObject(jsonResponse);    String name = json.getString("name");    int age = json.getInt("age");        // Create object manually    User user = new User();    user.setName(name);    user.setAge(age);        // What if you have 20 fields? 100 fields?    // What about nested objects?    // What about lists of objects?    } catch (JSONException e) {    e.printStackTrace();}
```
**With Gson: **
```java// Automatic parsing - clean and simpleGson gson = new Gson();User user = gson.fromJson(jsonResponse, User.class);// Done! All fields automatically populated
```
**Reflection Point: ** Why is manual JSON parsing problematic for large, complex data structures? What happens when the API changes and adds new fields?Introduction to GsonWhat is Gson?Gson is a Java library developed by Google that converts Java Objects into their JSON representation and vice versa.


# Page 4

**Core Capabilities: **
```┌─────────────────────────────────────────────────────────┐│                  Gson Capabilities                      │├─────────────────────────────────────────────────────────┤│                                                          ││  Serialization                                          ││  └─> Java Object → JSON String                         ││                                                          ││  Deserialization                                        ││  └─> JSON String → Java Object                         ││                                                          ││  Automatic Type Conversion                              ││  └─> Handles primitives, objects, collections          ││                                                          ││  Customization                                          ││  └─> Field naming, exclusion, custom adapters          ││                                                          ││  No Annotations Required                                ││  └─> Works with POJOs out of the box                   ││                                                          │└─────────────────────────────────────────────────────────┘
```Gson vs Alternatives
```┌────────────────┬──────────┬──────────┬─────────┬──────────┐│   Library      │   Gson   │ Jackson  │  Moshi  │  Manual  │├────────────────┼──────────┼──────────┼─────────┼──────────┤│ Ease of Use    │   High   │  Medium  │  High   │   Low    ││ Performance    │   Good   │  Better  │  Best   │   N/A    ││ Size           │   Small  │  Large   │  Small  │   None   ││ Flexibility    │   High   │  Highest │  Medium │  Highest ││ Learning Curve │   Easy   │  Medium  │  Easy   │   Hard   ││ Android Focus  │   Yes    │   No     │   Yes   │   N/A    │└────────────────┴──────────┴──────────┴─────────┴──────────┘
```
**When to use Gson: **


# Page 5

Most Android projects (good balance of features and performance)Simple to moderate JSON structuresProjects where library size mattersWhen you want minimal configuration
**When to consider alternatives: **Jackson: Need maximum flexibility and advanced featuresMoshi: Want best performance, using KotlinManual: Extremely simple JSON, or need precise controlKey ConceptsBefore we dive deeper, understand these terms:
**Serialization: ** Converting a Java object to JSON
```javaUser user = new User("John", 28);String json = gson.toJson(user);// Result: {"name":"John","age":28}
```
**Deserialization: ** Converting JSON to a Java object
```javaString json = "{\"name\":\"John\",\"age\":28}";User user = gson.fromJson(json, User.class);// Result: User object with name="John", age=28
```
**POJO (Plain Old Java Object): ** Simple Java class with fields and getters/setters
```javapublic class User {    private String name;    private int age;        // Constructors, getters, setters}
```
**Think About: ** Why do you think it's called "serialization"? What does the word "serial" suggest about 


# Page 6

the process?Setting Up GsonAdding Dependency
```gradle// app/build.gradledependencies {    implementation 'com.google.code.gson:gson:2.10.1'}
```Creating Gson Instance
**Option 1: Simple Instance **
```javaGson gson = new Gson();
```
**Option 2: Singleton Pattern (Recommended for Apps) **
```javapublic class GsonSingleton {        private static Gson instance;        private GsonSingleton() {        // Private constructor prevents instantiation    }        public static Gson getInstance() {        if (instance == null) {            instance = new Gson();        }        return instance;    }}


# Page 7

// UsageGson gson = GsonSingleton.getInstance();
```
**Option 3: Configured Instance with GsonBuilder **
```javapublic class GsonProvider {        private static Gson instance;        public static Gson getInstance() {        if (instance == null) {            instance = new GsonBuilder()                .setPrettyPrinting() // Format JSON nicely                .serializeNulls() // Include null fields                .setDateFormat("yyyy-MM-dd HH:mm:ss") // Date format                .create();        }        return instance;    }}
```
**Discussion Point: ** Why would we use a singleton for Gson instead of creating new instances everywhere? What are the benefits and potential drawbacks?Basic Serialization and DeserializationSimple Object Serialization
```javapublic class User {    private String name;    private int age;    private String email;        public User(String name, int age, String email) {


# Page 8

        this.name = name;        this.age = age;        this.email = email;    }        // Getters and setters}// Serialization: Object → JSONUser user = new User("Alice", 25, "alice@example.com");Gson gson = new Gson();String json = gson.toJson(user);System.out.println(json);// Output: {"name":"Alice","age":25,"email":"alice@example.com"}
```Simple Object Deserialization
```java// Deserialization: JSON → ObjectString json = "{\"name\":\"Bob\",\"age\":30,\"email\":\"bob@example.com\"}";Gson gson = new Gson();User user = gson.fromJson(json, User.class);System.out.println(user.getName()); // Output: BobSystem.out.println(user.getAge());  // Output: 30
```Primitive and Wrapper Types
```java// Primitivesint number = 42;String json = gson.toJson(number);// Output: 42int result = gson.fromJson("42", int.class);// Result: 42// Strings


# Page 9

String text = "Hello, World!";String json = gson.toJson(text);// Output: "Hello, World!"String result = gson.fromJson("\"Hello\"", String.class);// Result: Hello// Booleansboolean flag = true;String json = gson.toJson(flag);// Output: true
```Working with Real API Response
```javapublic class MainActivity extends AppCompatActivity {        private void parseUserResponse(String jsonResponse) {        // JSON from server:        // {"name":"John Doe","age":28,"email":"john@example.com"}                Gson gson = new Gson();        User user = gson.fromJson(jsonResponse, User.class);                // Update UI        TextView nameText = findViewById(R.id.nameText);        TextView ageText = findViewById(R.id.ageText);        TextView emailText = findViewById(R.id.emailText);                nameText.setText(user.getName());        ageText.setText("Age: " + user.getAge());        emailText.setText(user.getEmail());    }}
```
**Challenge Exercise: ** Create a `Product ` class with fields: id, name, price, inStock. Write code to serialize and deserialize it.


# Page 10

Working with Complex ObjectsNested Objects
```javapublic class Address {    private String street;    private String city;    private String state;    private String zip;        // Constructors, getters, setters}public class User {    private String name;    private int age;    private Address address; // Nested object        // Constructors, getters, setters}// JSON representation{  "name": "John Doe",  "age": 28,  "address": {    "street": "123 Main St",    "city": "New York",    "state": "NY",    "zip": "10001"  }}// SerializationUser user = new User("John Doe", 28,     new Address("123 Main St", "New York", "NY", "10001"));Gson gson = new Gson();String json = gson.toJson(user);


# Page 11

// Deserialization - Gson handles nested objects automatically!String json = "{ /* JSON above */ }";User user = gson.fromJson(json, User.class);System.out.println(user.getAddress().getCity()); // Output: New York
```Multiple Nested Levels
```javapublic class Country {    private String name;    private String code;}public class Address {    private String street;    private String city;    private Country country; // Nested level 2}public class User {    private String name;    private Address address; // Nested level 1}// JSON with deep nesting{  "name": "John Doe",  "address": {    "street": "123 Main St",    "city": "New York",    "country": {      "name": "United States",      "code": "US"    }  }}// Gson handles this automatically!User user = gson.fromJson(json, User.class);


# Page 12

System.out.println(user.getAddress().getCountry().getName());// Output: United States
```
**Think About: ** How do you think Gson traverses nested objects during deserialization? What happens if a nested object is null in the JSON?Complex Real-World Example: Social Media Post
```javapublic class Author {    private int id;    private String username;    private String avatarUrl;}public class Comment {    private int id;    private String text;    private Author author;    private String timestamp;}public class Post {    private int id;    private String content;    private Author author;    private List<String> imageUrls;    private List<Comment> comments;    private int likeCount;    private String createdAt;}// Sample JSON{  "id": 123,  "content": "Beautiful sunset!",  "author": {    "id": 456,    "username": "john_doe",    "avatarUrl": "https://example.com/avatar.jpg"  },


# Page 13

  "imageUrls": ["https://example.com/img1.jpg"],  "comments": [    {      "id": 789,      "text": "Amazing photo!",      "author": {        "id": 111,        "username": "jane_smith",        "avatarUrl": "https://example.com/jane.jpg"      },      "timestamp": "2024-01-15T10:30:00Z"    }  ],  "likeCount": 42,  "createdAt": "2024-01-15T09:00:00Z"}// Parse with single linePost post = gson.fromJson(json, Post.class);// Access all dataSystem.out.println(post.getAuthor().getUsername());System.out.println(post.getComments().get(0).getText());
```
**Practice Exercise: ** Design a JSON structure for an e-commerce order with customer info, shipping address, multiple products (each with name, price, quantity), and payment info. Create the corresponding Java classes and parse it with Gson.Collections and ArraysLists
```javapublic class User {    private String name;    private List<String> hobbies;    


# Page 14

    // Constructors, getters, setters}// JSON with array{  "name": "John",  "hobbies": ["reading", "hiking", "photography"]}// DeserializationUser user = gson.fromJson(json, User.class);List<String> hobbies = user.getHobbies();for (String hobby : hobbies) {    System.out.println(hobby);}// SerializationList<String> hobbies = Arrays.asList("reading", "hiking", "photography");User user = new User("John", hobbies);String json = gson.toJson(user);
```Array of Objects
```java// JSON: Array of users[  {"name": "Alice", "age": 25},  {"name": "Bob", "age": 30},  {"name": "Charlie", "age": 35}]// Deserialize to arrayUser[] users = gson.fromJson(json, User[].class);for (User user : users) {    System.out.println(user.getName() + " - " + user.getAge());}// Deserialize to List (better approach)Type userListType = new TypeToken<List<User>>(){}.getType();


# Page 15

List<User> userList = gson.fromJson(json, userListType);// Serialize listList<User> users = Arrays.asList(    new User("Alice", 25),    new User("Bob", 30));String json = gson.toJson(users);
```Maps
```java// JSON as map{  "user123": {"name": "Alice", "age": 25},  "user456": {"name": "Bob", "age": 30}}// Deserialize to MapType mapType = new TypeToken<Map<String, User>>(){}.getType();Map<String, User> userMap = gson.fromJson(json, mapType);User alice = userMap.get("user123");System.out.println(alice.getName()); // Output: Alice// Serialize mapMap<String, User> map = new HashMap<>();map.put("user123", new User("Alice", 25));map.put("user456", new User("Bob", 30));String json = gson.toJson(map);
```Nested Lists
```javapublic class Category {    private String name;    private List<Product> products;}


# Page 16

public class Product {    private String name;    private double price;}// JSON{  "name": "Electronics",  "products": [    {"name": "Laptop", "price": 999.99},    {"name": "Phone", "price": 599.99}  ]}// ParseCategory category = gson.fromJson(json, Category.class);for (Product product : category.getProducts()) {    System.out.println(product.getName() + ": $" + product.getPrice());}
```
**Question to Ponder: ** When would you use an array vs a List in your Java classes? What are the trade-offs in terms of flexibility and performance?Nested Objects and Deep HierarchiesUnderstanding Object GraphsConsider a complex organizational structure:
```javapublic class Employee {    private int id;    private String name;    private String position;    private Employee manager; // References another Employee


# Page 17

    private List<Employee> directReports;    private Department department;}public class Department {    private String name;    private Employee head;    private List<Employee> members;}public class Company {    private String name;    private Employee ceo;    private List<Department> departments;}
```
**Potential Issue: Circular References **
```java// Employee A manages Employee B// Employee B's manager is Employee A// This creates a circular reference!Employee alice = new Employee("Alice", "Manager");Employee bob = new Employee("Bob", "Developer");alice.getDirectReports().add(bob); // Alice manages Bobbob.setManager(alice); // Bob's manager is Alice// Serializing this could cause infinite loop!String json = gson.toJson(alice); // DANGER
```
**Solution: Avoid Circular References in JSON **
```java// Option 1: Use IDs instead of full objectspublic class Employee {    private int id;    private String name;    private Integer managerId; // Reference by ID, not object


# Page 18

    private List<Integer> directReportIds;}// Option 2: Use @Expose and selective serializationpublic class Employee {    @Expose    private int id;    @Expose    private String name;        // Don't serialize these (no @Expose)    private Employee manager;    private List<Employee> directReports;}Gson gson = new GsonBuilder()    .excludeFieldsWithoutExposeAnnotation()    .create();
```Deep Nesting Example: JSON API Response
```javapublic class ApiResponse<T> {    private boolean success;    private String message;    private T data;    private Metadata metadata;}public class Metadata {    private int page;    private int perPage;    private int total;    private Links links;}public class Links {    private String first;    private String last;    private String next;    private String prev;


# Page 19

}public class UserData {    private User user;    private Profile profile;    private Settings settings;}// Complex nested JSON{  "success": true,  "message": "User retrieved successfully",  "data": {    "user": {      "id": 123,      "name": "John Doe"    },    "profile": {      "bio": "Developer",      "avatar": "avatar.jpg"    },    "settings": {      "notifications": true,      "theme": "dark"    }  },  "metadata": {    "page": 1,    "perPage": 10,    "total": 100,    "links": {      "first": "/api/users?page=1",      "last": "/api/users?page=10",      "next": "/api/users?page=2",      "prev": null    }  }}// Parse with generic typeType responseType = new TypeToken<ApiResponse<UserData>>(){}.getType();ApiResponse<UserData> response = gson.fromJson(json, responseType);


# Page 20

User user = response.getData().getUser();String nextPage = response.getMetadata().getLinks().getNext();
```
**Design Principle: ** Keep your object hierarchy as flat as possible. Deep nesting (more than 3-4 levels) often indicates a design problem.
**Reflection: ** How would you refactor a deeply nested structure to make it more maintainable? What patterns could help?Field Naming StrategiesThe Snake Case vs Camel Case ProblemAPI responses often use snake_case:
```json{  "user_name": "john_doe",  "email_address": "john@example.com",  "is_active": true}
```But Java convention is camelCase:
```javapublic class User {    private String userName;    private String emailAddress;    private boolean isActive;}
```Solution 1: @SerializedName Annotation
```javapublic class User {


# Page 21

    @SerializedName("user_name")    private String userName;        @SerializedName("email_address")    private String emailAddress;        @SerializedName("is_active")    private boolean isActive;        // Getters and setters use camelCase    public String getUserName() { return userName; }}// Gson automatically maps snake_case JSON to camelCase fieldsUser user = gson.fromJson(json, User.class);
```Solution 2: Field Naming Policy
```javaGson gson = new GsonBuilder()    .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)    .create();public class User {    private String userName; // Maps to "user_name"    private String emailAddress; // Maps to "email_address"    private boolean isActive; // Maps to "is_active"}
```Alternative Names with @SerializedName
```javapublic class User {    // Handle different API versions    @SerializedName(value = "username", alternate = {"user_name", "userName"})    private String username;        // JSON can have any of these names, all map to email field    @SerializedName(value = "email", alternate = {"email_address", "mail"})


# Page 22

    private String email;}
```Custom Field Naming Strategy
```javapublic class CustomFieldNamingStrategy implements FieldNamingStrategy {        @Override    public String translateName(Field field) {        String name = field.getName();                // Convert camelCase to kebab-case        // userName → user-name        return name.replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();    }}Gson gson = new GsonBuilder()    .setFieldNamingStrategy(new CustomFieldNamingStrategy())    .create();public class User {    private String userName; // JSON: "user-name"    private String emailAddress; // JSON: "email-address"}
```
**Best Practice Discussion: ** Should you adapt your Java code to match the API's naming convention, or should you use annotations? What are the trade-offs in terms of readability and maintainability?Null Handling and Optional FieldsDefault Null Behavior
```java


# Page 23

public class User {    private String name;    private Integer age; // Wrapper type - can be null    private String email;}// JSON with missing field{  "name": "John",  "email": "john@example.com"  // age is missing}User user = gson.fromJson(json, User.class);System.out.println(user.getAge()); // Output: null
```Serializing Nulls
```javaUser user = new User();user.setName("John");user.setAge(null);user.setEmail("john@example.com");// Default: Nulls are omittedGson gson = new Gson();String json = gson.toJson(user);// Output: {"name":"John","email":"john@example.com"}// Include nullsGson gsonWithNulls = new GsonBuilder()    .serializeNulls()    .create();String jsonWithNulls = gsonWithNulls.toJson(user);// Output: {"name":"John","age":null,"email":"john@example.com"}
```Handling Missing vs Null Fields
```java


# Page 24

public class User {    private String name;    private String nickname; // Optional field    private String email;        // Use wrapper types for truly optional numeric values    private Integer age; // null if not provided    private Boolean isPremium; // null if not provided}// Different scenarios{  "name": "John",  "nickname": null,    // Explicitly null  "email": "john@example.com"  // age is missing entirely}User user = gson.fromJson(json, User.class);System.out.println(user.getNickname()); // null (explicitly)System.out.println(user.getAge()); // null (missing)
```Default Values for Missing Fields
**Problem: ** JSON doesn't include a field, but you want a default value.
```javapublic class Settings {    private boolean notificationsEnabled = true; // Default value    private String theme = "light"; // Default value    private int fontSize = 14; // Default value}// Empty JSON{}Settings settings = gson.fromJson("{}", Settings.class);System.out.println(settings.isNotificationsEnabled()); // trueSystem.out.println(settings.getTheme()); // "light"


# Page 25

// But if JSON explicitly sets the value:{  "notificationsEnabled": false}Settings settings = gson.fromJson(json, Settings.class);System.out.println(settings.isNotificationsEnabled()); // falseSystem.out.println(settings.getTheme()); // "light" (still default)
```Safe Null Handling Pattern
```javapublic class User {    private String name;    private String email;    private Address address; // Could be null        public String getCity() {        // Safe navigation        if (address != null) {            return address.getCity();        }        return "Unknown";    }        // Or use Optional (Java 8+)    public Optional<String> getCityOptional() {        return Optional.ofNullable(address)                       .map(Address::getCity);    }}// UsageUser user = gson.fromJson(json, User.class);// Approach 1: Null checkString city = user.getCity(); // Never throws NullPointerException// Approach 2: OptionalString city = user.getCityOptional()                  .orElse("Unknown");


# Page 26

```Validating Required Fields
```javapublic class User {    private String name; // Required    private String email; // Required    private String phone; // Optional        public void validate() throws IllegalStateException {        if (name == null || name.isEmpty()) {            throw new IllegalStateException("Name is required");        }        if (email == null || email.isEmpty()) {            throw new IllegalStateException("Email is required");        }    }}// After parsingUser user = gson.fromJson(json, User.class);try {    user.validate();    // Proceed with valid user} catch (IllegalStateException e) {    // Handle invalid data    Log.e(TAG, "Invalid user data: " + e.getMessage());}
```
**Think About: ** When should you use primitive types (int, boolean) vs wrapper types (Integer, Boolean) in your model classes? How does this choice affect null handling?Custom Type AdaptersWhy Custom Type Adapters?


# Page 27

Sometimes the JSON structure doesn't match your desired object structure, or you need special handling during serialization/deserialization.
**Common Scenarios: **1. Date/time in non-standard format2. Enums represented as numbers or custom strings3. Complex transformations during parsing4. Backward compatibility with API changesBasic Type Adapter
```java// Enum in Javapublic enum Status {    ACTIVE,    INACTIVE,    PENDING}// But API sends numbers: 0 = ACTIVE, 1 = INACTIVE, 2 = PENDING{  "name": "John",  "status": 0}// Custom adapterpublic class StatusTypeAdapter extends TypeAdapter<Status> {        @Override    public void write(JsonWriter out, Status value) throws IOException {        if (value == null) {            out.nullValue();            return;        }                // Convert enum to number        int statusCode;        switch (value) {            case ACTIVE: statusCode = 0; break;            case INACTIVE: statusCode = 1; break;


# Page 28

            case PENDING: statusCode = 2; break;            default: statusCode = -1;        }        out.value(statusCode);    }        @Override    public Status read(JsonReader in) throws IOException {        if (in.peek() == JsonToken.NULL) {            in.nextNull();            return null;        }                // Read number and convert to enum        int statusCode = in.nextInt();        switch (statusCode) {            case 0: return Status.ACTIVE;            case 1: return Status.INACTIVE;            case 2: return Status.PENDING;            default: return null;        }    }}// Register adapterGson gson = new GsonBuilder()    .registerTypeAdapter(Status.class, new StatusTypeAdapter())    .create();// Now it works!User user = gson.fromJson(json, User.class);System.out.println(user.getStatus()); // ACTIVE
```Boolean Type Adapter (String to Boolean)
```java// API returns "yes"/"no" instead of true/false{  "name": "John",  "isActive": "yes"}


# Page 29

public class BooleanTypeAdapter extends TypeAdapter<Boolean> {        @Override    public void write(JsonWriter out, Boolean value) throws IOException {        if (value == null) {            out.nullValue();        } else {            out.value(value ? "yes" : "no");        }    }        @Override    public Boolean read(JsonReader in) throws IOException {        if (in.peek() == JsonToken.NULL) {            in.nextNull();            return null;        }                String value = in.nextString().toLowerCase();                // Handle multiple representations        switch (value) {            case "yes":            case "true":            case "1":            case "y":                return true;            case "no":            case "false":            case "0":            case "n":                return false;            default:                return null;        }    }}Gson gson = new GsonBuilder()    .registerTypeAdapter(Boolean.class, new BooleanTypeAdapter())    .registerTypeAdapter(boolean.class, new BooleanTypeAdapter())    .create();


# Page 30

```Custom Date Format Adapter
```java// API returns dates in custom format: "2024-01-15 10:30:45"public class CustomDateTypeAdapter extends TypeAdapter<Date> {        private final SimpleDateFormat format =         new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);        @Override    public void write(JsonWriter out, Date value) throws IOException {        if (value == null) {            out.nullValue();        } else {            out.value(format.format(value));        }    }        @Override    public Date read(JsonReader in) throws IOException {        if (in.peek() == JsonToken.NULL) {            in.nextNull();            return null;        }                try {            String dateString = in.nextString();            return format.parse(dateString);        } catch (ParseException e) {            throw new IOException("Failed to parse date", e);        }    }}Gson gson = new GsonBuilder()    .registerTypeAdapter(Date.class, new CustomDateTypeAdapter())    .create();
```


# Page 31

JsonDeserializer for Complex Logic
```java// API returns inconsistent data{  "name": "John",  "contact": "john@example.com"  // Could be email or phone}public class User {    private String name;    private String email;    private String phone;}public class UserDeserializer implements JsonDeserializer<User> {        @Override    public User deserialize(JsonElement json, Type typeOfT,                            JsonDeserializationContext context)                            throws JsonParseException {                JsonObject jsonObject = json.getAsJsonObject();                User user = new User();        user.setName(jsonObject.get("name").getAsString());                String contact = jsonObject.get("contact").getAsString();                // Determine if contact is email or phone        if (contact.contains("@")) {            user.setEmail(contact);        } else {            user.setPhone(contact);        }                return user;    }}Gson gson = new GsonBuilder()    .registerTypeAdapter(User.class, new UserDeserializer())    .create();


# Page 32

```
**Challenge Exercise: ** Create a type adapter for a `Color ` class that parses hex color strings (e.g., "#FF5733") into RGB components.Excluding Fields from SerializationUsing transient Keyword
```javapublic class User {    private String name;    private String email;        // Not serialized    private transient String password;    private transient String sessionToken;        // Computed fields - don't need to serialize    private transient int calculatedScore;}User user = new User("John", "john@example.com");user.setPassword("secret123");String json = gson.toJson(user);// Output: {"name":"John","email":"john@example.com"}// password is excluded!
```Using @Expose Annotation
```javapublic class User {    @Expose    private String name;    


# Page 33

    @Expose    private String email;        // Not annotated - will be excluded    private String password;    private String internalId;}Gson gson = new GsonBuilder()    .excludeFieldsWithoutExposeAnnotation()    .create();String json = gson.toJson(user);// Only name and email are included
```Expose with Serialize/Deserialize Control
```javapublic class User {    @Expose(serialize = true, deserialize = true)    private String name;        @Expose(serialize = false, deserialize = true)    private String password; // Read from JSON, but don't write        @Expose(serialize = true, deserialize = false)    private String displayName; // Write to JSON, but don't read}
```Exclusion Strategies
```javapublic class MyExclusionStrategy implements ExclusionStrategy {        @Override    public boolean shouldSkipField(FieldAttributes field) {        // Skip fields with specific annotation        if (field.getAnnotation(Sensitive.class) != null) {            return true;


# Page 34

        }                // Skip fields starting with underscore        if (field.getName().startsWith("_")) {            return true;        }                return false;    }        @Override    public boolean shouldSkipClass(Class<?> clazz) {        // Skip entire classes if needed        return clazz.getAnnotation(NoSerialize.class) != null;    }}// Custom annotation@Retention(RetentionPolicy.RUNTIME)@Target(ElementType.FIELD)public @interface Sensitive {}// Usagepublic class User {    private String name;        @Sensitive    private String ssn; // Will be excluded        private String _internalId; // Will be excluded}Gson gson = new GsonBuilder()    .addSerializationExclusionStrategy(new MyExclusionStrategy())    .create();
```Version-Based Exclusion
```javapublic class User {


# Page 35

    @Since(1.0)    private String name;        @Since(1.0)    private String email;        @Since(2.0)    private String phoneNumber; // New in version 2.0        @Until(1.5)    private String oldField; // Deprecated in 1.5}// Version 1.0 APIGson gsonV1 = new GsonBuilder()    .setVersion(1.0)    .create();// Includes: name, email, oldField// Version 2.0 APIGson gsonV2 = new GsonBuilder()    .setVersion(2.0)    .create();// Includes: name, email, phoneNumber// Excludes: oldField
```
**Design Consideration: ** When should you use transient vs @Expose vs exclusion strategies? Consider the following scenarios and discuss which approach fits best:1. Passwords and security tokens2. Computed/derived fields3. Database-specific IDs4. API versioningGeneric Types and TypeTokenThe Type Erasure Problem


# Page 36

```java// This doesn't work due to type erasureList<User> users = gson.fromJson(json, List<User>.class); // COMPILE ERROR// Why? At runtime, Java doesn't know what List<User> is// It only knows List
```Solution: TypeToken
```java// Parse list of objectsString json = "[{\"name\":\"Alice\"},{\"name\":\"Bob\"}]";Type userListType = new TypeToken<List<User>>(){}.getType();List<User> users = gson.fromJson(json, userListType);for (User user : users) {    System.out.println(user.getName());}
```How TypeToken Works
```java// TypeToken uses anonymous inner class trickType type = new TypeToken<List<User>>(){}.getType();// The {} creates an anonymous subclass// This preserves generic type information at runtime
```Common TypeToken Patterns
```java// List of objectsType listType = new TypeToken<List<User>>(){}.getType();List<User> users = gson.fromJson(json, listType);// Map with object values


# Page 37

Type mapType = new TypeToken<Map<String, User>>(){}.getType();Map<String, User> userMap = gson.fromJson(json, mapType);// Complex nested genericsType complexType = new TypeToken<Map<String, List<Product>>>(){}.getType();Map<String, List<Product>> productsByCategory = gson.fromJson(json, complexType);// Generic wrapper classType responseType = new TypeToken<ApiResponse<User>>(){}.getType();ApiResponse<User> response = gson.fromJson(json, responseType);// ArrayList specifically (vs List interface)Type arrayListType = new TypeToken<ArrayList<User>>(){}.getType();ArrayList<User> users = gson.fromJson(json, arrayListType);
```Reusable TypeToken Utility
```javapublic class GsonTypes {        public static <T> Type listOf(Class<T> type) {        return TypeToken.getParameterized(List.class, type).getType();    }        public static <K, V> Type mapOf(Class<K> keyType, Class<V> valueType) {        return TypeToken.getParameterized(Map.class, keyType, valueType).getType();    }        public static <T> Type apiResponseOf(Class<T> dataType) {        return TypeToken.getParameterized(ApiResponse.class, dataType).getType();    }}// UsageList<User> users = gson.fromJson(json, GsonTypes.listOf(User.class));Map<String, Product> products = gson.fromJson(json, GsonTypes.mapOf(String.class, Product.class));ApiResponse<User> response = gson.fromJson(json, 


# Page 38

GsonTypes.apiResponseOf(User.class));
```Generic API Response Wrapper
```javapublic class ApiResponse<T> {    private boolean success;    private String message;    private T data;    private ErrorInfo error;        // Getters}public class ErrorInfo {    private int code;    private String description;}// Different API endpoints return different data types// But all use the same wrapper structure// User endpointType userResponseType = new TypeToken<ApiResponse<User>>(){}.getType();ApiResponse<User> userResponse = gson.fromJson(json, userResponseType);User user = userResponse.getData();// Product list endpointType productListResponseType = new TypeToken<ApiResponse<List<Product>>>(){}.getType();ApiResponse<List<Product>> productResponse = gson.fromJson(json, productListResponseType);List<Product> products = productResponse.getData();
```
**Understanding Check: ** Explain in your own words why `List<User>.class ` doesn't work but `new TypeToken<List<User>>(){}.getType() ` does. What problem is TypeToken solving?


# Page 39

Date and Time HandlingDefault Date Handling
```java// Gson's default date formatString json = "{\"createdAt\":\"Jan 15, 2024 10:30:45 AM\"}";// This is locale-dependent and unreliable!
```Setting Date Format
```javaGson gson = new GsonBuilder()    .setDateFormat("yyyy-MM-dd HH:mm:ss")    .create();public class Event {    private String name;    private Date createdAt;}// JSON{  "name": "Meeting",  "createdAt": "2024-01-15 10:30:45"}Event event = gson.fromJson(json, Event.class);System.out.println(event.getCreatedAt());
```ISO 8601 Format (Recommended for APIs)
```javaGson gson = new GsonBuilder()    .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")    .create();// Handles: "2024-01-15T10:30:45.123Z"


# Page 40

```Custom Date Adapter for Multiple Formats
```javapublic class FlexibleDateTypeAdapter extends TypeAdapter<Date> {        private final List<SimpleDateFormat> formats = Arrays.asList(        new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US),        new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US),        new SimpleDateFormat("yyyy-MM-dd", Locale.US),        new SimpleDateFormat("dd/MM/yyyy", Locale.US)    );        @Override    public void write(JsonWriter out, Date value) throws IOException {        if (value == null) {            out.nullValue();        } else {            // Always write in ISO 8601            out.value(formats.get(0).format(value));        }    }        @Override    public Date read(JsonReader in) throws IOException {        if (in.peek() == JsonToken.NULL) {            in.nextNull();            return null;        }                String dateString = in.nextString();                // Try each format        for (SimpleDateFormat format : formats) {            try {                return format.parse(dateString);            } catch (ParseException e) {                // Try next format            }        }        


# Page 41

        throw new IOException("Unable to parse date: " + dateString);    }}Gson gson = new GsonBuilder()    .registerTypeAdapter(Date.class, new FlexibleDateTypeAdapter())    .create();
```Java 8 Date/Time API (LocalDateTime, etc.)
```java// For LocalDateTimepublic class LocalDateTimeAdapter extends TypeAdapter<LocalDateTime> {        private final DateTimeFormatter formatter =         DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");        @Override    public void write(JsonWriter out, LocalDateTime value) throws IOException {        if (value == null) {            out.nullValue();        } else {            out.value(formatter.format(value));        }    }        @Override    public LocalDateTime read(JsonReader in) throws IOException {        if (in.peek() == JsonToken.NULL) {            in.nextNull();            return null;        }                String dateString = in.nextString();        return LocalDateTime.parse(dateString, formatter);    }}// For LocalDatepublic class LocalDateAdapter extends TypeAdapter<LocalDate> {


# Page 42

        private final DateTimeFormatter formatter =         DateTimeFormatter.ofPattern("yyyy-MM-dd");        @Override    public void write(JsonWriter out, LocalDate value) throws IOException {        if (value == null) {            out.nullValue();        } else {            out.value(formatter.format(value));        }    }        @Override    public LocalDate read(JsonReader in) throws IOException {        if (in.peek() == JsonToken.NULL) {            in.nextNull();            return null;        }                String dateString = in.nextString();        return LocalDate.parse(dateString, formatter);    }}Gson gson = new GsonBuilder()    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())    .create();
```Unix Timestamp Handling
```java// API returns Unix timestamp (seconds since epoch){  "name": "Event",  "timestamp": 1705320645}public class UnixTimestampAdapter extends TypeAdapter<Date> {    


# Page 43

    @Override    public void write(JsonWriter out, Date value) throws IOException {        if (value == null) {            out.nullValue();        } else {            out.value(value.getTime() / 1000); // Convert to seconds        }    }        @Override    public Date read(JsonReader in) throws IOException {        if (in.peek() == JsonToken.NULL) {            in.nextNull();            return null;        }                long timestamp = in.nextLong();        return new Date(timestamp * 1000); // Convert to milliseconds    }}
```
**Best Practice: ** Always use ISO 8601 format (yyyy-MM-dd'T'HH:mm:ss.SSS'Z') for dates in APIs. It's unambiguous, internationally recognized, and sorts correctly.Gson with Volley and RetrofitGson with Volley
```java// Custom Gson request for Volleypublic class GsonRequest<T> extends Request<T> {        private final Gson gson;    private final Class<T> clazz;    private final Response.Listener<T> listener;        public GsonRequest(String url, Class<T> clazz, 


# Page 44

                      Response.Listener<T> listener,                      Response.ErrorListener errorListener) {        super(Method.GET, url, errorListener);        this.gson = new Gson();        this.clazz = clazz;        this.listener = listener;    }        public GsonRequest(String url, Class<T> clazz, Gson gson,                      Response.Listener<T> listener,                      Response.ErrorListener errorListener) {        super(Method.GET, url, errorListener);        this.gson = gson;        this.clazz = clazz;        this.listener = listener;    }        @Override    protected void deliverResponse(T response) {        listener.onResponse(response);    }        @Override    protected Response<T> parseNetworkResponse(NetworkResponse response) {        try {            String json = new String(                response.data,                HttpHeaderParser.parseCharset(response.headers)            );                        T parsedResponse = gson.fromJson(json, clazz);                        return Response.success(                parsedResponse,                HttpHeaderParser.parseCacheHeaders(response)            );                    } catch (Exception e) {            return Response.error(new ParseError(e));        }    }}


# Page 45

// UsageString url = "https://api.example.com/users/123";GsonRequest<User> request = new GsonRequest<>(    url,    User.class,    user -> {        // Automatically parsed User object        displayUser(user);    },    error -> {        handleError(error);    });VolleySingleton.getInstance(this).addToRequestQueue(request);
```Generic Gson Request for Volley
```javapublic class GenericGsonRequest<T> extends Request<T> {        private final Gson gson;    private final Type type;    private final Response.Listener<T> listener;        public GenericGsonRequest(String url, Type type,                             Response.Listener<T> listener,                             Response.ErrorListener errorListener) {        super(Method.GET, url, errorListener);        this.gson = new Gson();        this.type = type;        this.listener = listener;    }        @Override    protected void deliverResponse(T response) {        listener.onResponse(response);    }        @Override


# Page 46

    protected Response<T> parseNetworkResponse(NetworkResponse response) {        try {            String json = new String(                response.data,                HttpHeaderParser.parseCharset(response.headers)            );                        T parsedResponse = gson.fromJson(json, type);                        return Response.success(                parsedResponse,                HttpHeaderParser.parseCacheHeaders(response)            );                    } catch (Exception e) {            return Response.error(new ParseError(e));        }    }}// Usage with ListType userListType = new TypeToken<List<User>>(){}.getType();GenericGsonRequest<List<User>> request = new GenericGsonRequest<>(    "https://api.example.com/users",    userListType,    users -> {        // Automatically parsed List<User>        updateUserList(users);    },    error -> handleError(error));
```Gson with RetrofitRetrofit uses Gson by default with the Gson converter:
```gradle// build.gradledependencies {    implementation 'com.squareup.retrofit2:retrofit:2.9.0'


# Page 47

    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'}
```
```java// API interfacepublic interface ApiService {        @GET("users/{id}")    Call<User> getUser(@Path("id") int userId);        @GET("users")    Call<List<User>> getUsers();        @POST("users")    Call<User> createUser(@Body User user);        @GET("products")    Call<ApiResponse<List<Product>>> getProducts();}// Retrofit setup with custom GsonGson gson = new GsonBuilder()    .setDateFormat("yyyy-MM-dd HH:mm:ss")    .create();Retrofit retrofit = new Retrofit.Builder()    .baseUrl("https://api.example.com/")    .addConverterFactory(GsonConverterFactory.create(gson))    .build();ApiService apiService = retrofit.create(ApiService.class);// UsageCall<User> call = apiService.getUser(123);call.enqueue(new Callback<User>() {    @Override    public void onResponse(Call<User> call, Response<User> response) {        if (response.isSuccessful()) {            User user = response.body(); // Already parsed!            displayUser(user);        }    }


# Page 48

        @Override    public void onFailure(Call<User> call, Throwable t) {        handleError(t);    }});
```
**Integration Insight: ** Notice how Gson seamlessly integrates with networking libraries. The parsing happens automatically behind the scenes. What advantages does this provide compared to manual parsing?Performance OptimizationUnderstanding Performance Bottlenecks
```JSON Parsing Performance Factors:┌─────────────────────────────────────────────────────┐│ 1. JSON Size                                        ││    └─> Larger JSON = More time to parse            ││                                                      ││ 2. Object Complexity                                ││    └─> Nested objects = Slower parsing             ││                                                      ││ 3. Reflection Overhead                              ││    └─> Gson uses reflection to set fields          ││                                                      ││ 4. Custom Adapters                                  ││    └─> Additional processing time                  ││                                                      ││ 5. String Operations                                ││    └─> String concatenation, formatting            │└─────────────────────────────────────────────────────┘
```Optimization 1: Reuse Gson Instance


# Page 49

```java// BAD - Creates new Gson instance each timepublic void parseUser(String json) {    Gson gson = new Gson(); // Expensive!    User user = gson.fromJson(json, User.class);}// GOOD - Reuse singleton instanceprivate static final Gson gson = new Gson();public void parseUser(String json) {    User user = gson.fromJson(json, User.class);}
```Optimization 2: Use Primitive Types
```java// SLOWER - Wrapper types require boxing/unboxingpublic class User {    private Integer age;    private Boolean isActive;    private Double score;}// FASTER - Primitive types (if null is not needed)public class User {    private int age;    private boolean isActive;    private double score;}
```Optimization 3: Exclude Unnecessary Fields
```java// Parse only what you needpublic class User {    @Expose    private int id;


# Page 50

    @Expose    private String name;        // Large fields not needed - exclude them    private transient String biography; // Could be 1000+ characters    private transient List<String> fullHistory; // Could be huge}Gson gson = new GsonBuilder()    .excludeFieldsWithoutExposeAnnotation()    .create();
```Optimization 4: Stream Large JSONFor very large JSON files:
```java// Instead of loading entire JSON into memoryString hugeJson = readEntireFile(); // Bad for large filesList<User> users = gson.fromJson(hugeJson, userListType);// Stream the JSONtry (JsonReader reader = new JsonReader(new FileReader("users.json"))) {    reader.beginArray();        while (reader.hasNext()) {        User user = gson.fromJson(reader, User.class);        // Process user immediately        processUser(user);    }        reader.endArray();}
```Optimization 5: Avoid Pretty Printing in Production
```java// DEVELOPMENT - Pretty printing for readabilityGson gsonDev = new GsonBuilder()


# Page 51

    .setPrettyPrinting()    .create();String json = gsonDev.toJson(user);// {//   "name": "John",//   "age": 28// }// PRODUCTION - Compact JSONGson gsonProd = new Gson();String json = gsonProd.toJson(user);// {"name":"John","age":28}
```Optimization 6: Lazy Initialization
```javapublic class User {    private String name;    private String email;        // Don't parse unless needed    private transient String cachedDisplayName;        public String getDisplayName() {        if (cachedDisplayName == null) {            // Compute only when accessed            cachedDisplayName = name + " (" + email + ")";        }        return cachedDisplayName;    }}
```Optimization 7: Use StringBuilder for Large JSON
```java// When building JSON manually (rare with Gson)// BADString json = "{";


# Page 52

json += "\"name\":\"" + name + "\",";json += "\"email\":\"" + email + "\"";json += "}";// GOODStringBuilder json = new StringBuilder();json.append("{");json.append("\"name\":\"").append(name).append("\",");json.append("\"email\":\"").append(email).append("\"");json.append("}");
```Performance Benchmarking
```javapublic class GsonPerformanceTest {        public void benchmarkParsing() {        String json = generateLargeJson(); // 1000 users                long startTime = System.currentTimeMillis();                Type userListType = new TypeToken<List<User>>(){}.getType();        List<User> users = gson.fromJson(json, userListType);                long endTime = System.currentTimeMillis();        long duration = endTime - startTime;                Log.d("Performance", "Parsed " + users.size() +               " users in " + duration + "ms");    }}
```
**Performance Best Practices: **1. Reuse Gson instances2. Use primitives when possible3. Exclude unnecessary fields4. Stream large JSON files5. Avoid pretty printing in production6. Minimize custom type adapters


# Page 53

7. Parse only what you need8. Profile and measure actual performanceCommon Pitfalls and SolutionsPitfall 1: Missing No-Arg Constructor
```java// PROBLEM - No no-arg constructorpublic class User {    private String name;    private int age;        // Only parameterized constructor    public User(String name, int age) {        this.name = name;        this.age = age;    }}// Gson will throw exception!User user = gson.fromJson(json, User.class); // ERROR// SOLUTION 1 - Add no-arg constructorpublic class User {    private String name;    private int age;        public User() {        // Required for Gson    }        public User(String name, int age) {        this.name = name;        this.age = age;    }}// SOLUTION 2 - Use InstanceCreator


# Page 54

class UserInstanceCreator implements InstanceCreator<User> {    @Override    public User createInstance(Type type) {        return new User("", 0); // Default values    }}Gson gson = new GsonBuilder()    .registerTypeAdapter(User.class, new UserInstanceCreator())    .create();
```Pitfall 2: ProGuard Stripping Field Names
```java// ProGuard renames fields in release buildspublic class User {    private String name; // Becomes "a" after ProGuard    private int age; // Becomes "b" after ProGuard}// JSON still has original names{  "name": "John",  "age": 28}// Result: Fields are null after parsing!// SOLUTION - Add ProGuard rules# proguard-rules.pro-keepclassmembers class com.example.models.** {    <fields>;}# Or use @SerializedNamepublic class User {    @SerializedName("name")    private String name;        @SerializedName("age")    private int age;


# Page 55

}
```Pitfall 3: Gson vs Android's JSONObject
```java// DON'T MIX GSON AND JSONOBJECT// This is confusing and inefficient// BAD - Using bothString jsonString = response.toString();JSONObject jsonObject = new JSONObject(jsonString); // Android JSONGson gson = new Gson();User user = gson.fromJson(jsonObject.toString(), User.class); // Gson// GOOD - Pick one approach// Option 1: Pure GsonUser user = gson.fromJson(response, User.class);// Option 2: Pure JSONObject (less preferred)JSONObject jsonObject = new JSONObject(response);String name = jsonObject.getString("name");
```Pitfall 4: Circular References
```java// PROBLEM - Circular referencepublic class Employee {    private String name;    private Employee manager;    private List<Employee> team;}Employee boss = new Employee("Alice");Employee worker = new Employee("Bob");boss.getTeam().add(worker);worker.setManager(boss); // Circular reference!gson.toJson(boss); // StackOverflowError!


# Page 56

// SOLUTION - Break the cyclepublic class Employee {    @Expose    private String name;        @Expose    private Integer managerId; // Use ID instead of object        @Expose    private List<Integer> teamIds; // Use IDs instead of objects        // Don't serialize these    private transient Employee manager;    private transient List<Employee> team;}
```Pitfall 5: Date Format Mismatch
```java// API returns: "2024-01-15T10:30:45.123Z"// Gson expects: "Jan 15, 2024 10:30:45 AM"// PROBLEMGson gson = new Gson();Event event = gson.fromJson(json, Event.class);// Date is null or wrong!// SOLUTIONGson gson = new GsonBuilder()    .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")    .create();
```Pitfall 6: Ignoring Null Values
```java// API sometimes doesn't include fields{  "name": "John"


# Page 57

  // email is missing}// PROBLEM - NullPointerExceptionpublic class User {    private String name;    private String email;}User user = gson.fromJson(json, User.class);String emailLower = user.getEmail().toLowerCase(); // NPE!// SOLUTION - Always check for nullString emailLower = user.getEmail() != null                   ? user.getEmail().toLowerCase()                   : "";// Or use default valuespublic class User {    private String name;    private String email = ""; // Default value}
```Pitfall 7: Type Token Confusion
```java// PROBLEM - Wrong TypeToken syntaxType type = new TypeToken<List<User>>(); // Missing {}// CompileError: TypeToken is abstract!// SOLUTION - Add {} to create anonymous classType type = new TypeToken<List<User>>(){}.getType(); // Correct!
```
**Debugging Checklist: **1. Check for no-arg constructor2. Verify field names match JSON3. Handle null values4. Use correct date format5. Add ProGuard rules


# Page 58

6. Avoid circular references7. Use TypeToken correctly for genericsBest Practices and Design Patterns1. Model Design Best Practices
```java// GOOD - Clear, well-structured modelpublic class User {    // Use @SerializedName for clarity and ProGuard protection    @SerializedName("id")    private int id;        @SerializedName("name")    private String name;        @SerializedName("email")    private String email;        // Optional fields as wrapper types    @SerializedName("phone")    private String phone;        // Required no-arg constructor    public User() {    }        // Parameterized constructor for convenience    public User(int id, String name, String email) {        this.id = id;        this.name = name;        this.email = email;    }        // Getters and setters    public int getId() { return id; }    public String getName() { return name; }    public String getEmail() { return email; }


# Page 59

        // Validation method    public boolean isValid() {        return id > 0 &&                name != null && !name.isEmpty() &&               email != null && email.contains("@");    }        @Override    public String toString() {        return "User{id=" + id + ", name='" + name + "'}";    }}
```2. Separation of Concerns
```java// API Response Model (DTO - Data Transfer Object)public class UserResponse {    @SerializedName("user_id")    private int userId;        @SerializedName("user_name")    private String userName;        @SerializedName("email_address")    private String emailAddress;        // Conversion to domain model    public User toUser() {        User user = new User();        user.setId(userId);        user.setName(userName);        user.setEmail(emailAddress);        return user;    }}// Domain Model (used in app logic)public class User {    private int id;


# Page 60

    private String name;    private String email;        // App-specific methods    public String getDisplayName() {        return name + " (" + email + ")";    }}// UsageUserResponse response = gson.fromJson(json, UserResponse.class);User user = response.toUser(); // Convert to domain model
```3. Repository Pattern with Gson
```javapublic class UserRepository {        private final ApiService apiService;    private final Gson gson;        public UserRepository(ApiService apiService, Gson gson) {        this.apiService = apiService;        this.gson = gson;    }        public void getUser(int userId, UserCallback callback) {        apiService.getUser(userId, new ApiCallback() {            @Override            public void onSuccess(String jsonResponse) {                try {                    User user = gson.fromJson(jsonResponse, User.class);                    callback.onUserLoaded(user);                } catch (JsonSyntaxException e) {                    callback.onError("Invalid data format");                }            }                        @Override            public void onError(String error) {                callback.onError(error);


# Page 61

            }        });    }        public interface UserCallback {        void onUserLoaded(User user);        void onError(String error);    }}
```4. Error Handling Pattern
```javapublic class GsonParser {        private final Gson gson;        public GsonParser(Gson gson) {        this.gson = gson;    }        public <T> ParseResult<T> parse(String json, Class<T> clazz) {        try {            T result = gson.fromJson(json, clazz);                        // Validate result            if (result == null) {                return ParseResult.error("Received null data");            }                        return ParseResult.success(result);                    } catch (JsonSyntaxException e) {            return ParseResult.error("Invalid JSON format: " + e.getMessage());        } catch (Exception e) {            return ParseResult.error("Parsing failed: " + e.getMessage());        }    }        public static class ParseResult<T> {


# Page 62

        private final T data;        private final String error;        private final boolean success;                private ParseResult(T data, String error, boolean success) {            this.data = data;            this.error = error;            this.success = success;        }                public static <T> ParseResult<T> success(T data) {            return new ParseResult<>(data, null, true);        }                public static <T> ParseResult<T> error(String error) {            return new ParseResult<>(null, error, false);        }                public boolean isSuccess() { return success; }        public T getData() { return data; }        public String getError() { return error; }    }}// UsageGsonParser parser = new GsonParser(gson);ParseResult<User> result = parser.parse(json, User.class);if (result.isSuccess()) {    User user = result.getData();    displayUser(user);} else {    showError(result.getError());}
```5. Configuration Management
```javapublic class GsonProvider {        private static Gson developmentGson;


# Page 63

    private static Gson productionGson;        public static Gson getDevelopmentGson() {        if (developmentGson == null) {            developmentGson = new GsonBuilder()                .setPrettyPrinting()                .serializeNulls()                .setDateFormat("yyyy-MM-dd HH:mm:ss")                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())                .create();        }        return developmentGson;    }        public static Gson getProductionGson() {        if (productionGson == null) {            productionGson = new GsonBuilder()                .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())                .create();        }        return productionGson;    }        public static Gson getInstance() {        return BuildConfig.DEBUG ? getDevelopmentGson() : getProductionGson();    }}
```6. Testing with Gson
```javapublic class UserTest {        private Gson gson;        @Before    public void setup() {        gson = new Gson();


# Page 64

    }        @Test    public void testUserSerialization() {        User user = new User(1, "John", "john@example.com");        String json = gson.toJson(user);                assertTrue(json.contains("\"name\":\"John\""));        assertTrue(json.contains("\"email\":\"john@example.com\""));    }        @Test    public void testUserDeserialization() {        String json = "{\"id\":1,\"name\":\"John\",\"email\":\"john@example.com\"}";        User user = gson.fromJson(json, User.class);                assertEquals(1, user.getId());        assertEquals("John", user.getName());        assertEquals("john@example.com", user.getEmail());    }        @Test    public void testNullHandling() {        String json = "{\"id\":1,\"name\":\"John\"}"; // Missing email        User user = gson.fromJson(json, User.class);                assertNotNull(user);        assertEquals("John", user.getName());        assertNull(user.getEmail()); // Should be null    }        @Test(expected = JsonSyntaxException.class)    public void testInvalidJson() {        String invalidJson = "{id:1,name:John}"; // Missing quotes        gson.fromJson(invalidJson, User.class);    }}
```7. Documentation Best Practices


# Page 65

```java/** * Represents a user in the system. *  * JSON mapping example: * { *   "id": 123, *   "name": "John Doe", *   "email": "john@example.com", *   "created_at": "2024-01-15T10:30:00Z" * } */public class User {        /**     * Unique identifier for the user.     * Required field from API.     */    @SerializedName("id")    private int id;        /**     * User's display name.     * Required field from API.     */    @SerializedName("name")    private String name;        /**     * User's email address.     * Optional field - may be null.     */    @SerializedName("email")    private String email;        /**     * Account creation timestamp.     * Format: ISO 8601 (yyyy-MM-dd'T'HH:mm:ss'Z')     */    @SerializedName("created_at")    private Date createdAt;}
```


# Page 66

**Design Principles Summary: **1. Use DTOs for API responses, domain models for business logic2. Always validate parsed data3. Handle errors gracefully4. Separate configuration for dev/production5. Write comprehensive tests6. Document JSON structure7. Use @SerializedName for all fields8. Keep models simple and focusedSummaryKey Concepts Mastered
**1. JSON Fundamentals **JSON structure (objects, arrays, primitives)Why parsing libraries are necessarySerialization vs deserialization
**2. Gson Basics **
```java// Simple usageGson gson = new Gson();// Serialization: Object → JSONString json = gson.toJson(object);// Deserialization: JSON → ObjectUser user = gson.fromJson(json, User.class);
```
**3. Advanced Features **Complex nested objectsCollections and generics with TypeToken


# Page 67

Custom type adaptersField exclusion strategiesNull handlingDate/time parsing
**4. Integration Patterns **
```java// With VolleyGsonRequest<User> request = new GsonRequest<>(url, User.class, ...);// With RetrofitRetrofit retrofit = new Retrofit.Builder()    .addConverterFactory(GsonConverterFactory.create(gson))    .build();
```
**5. Best Practices **Reuse Gson instancesUse @SerializedName annotationsSeparate DTOs from domain modelsProper error handlingPerformance optimizationComprehensive testingCommon Patterns Reference
```java// 1. Basic setupGson gson = new GsonBuilder()    .setDateFormat("yyyy-MM-dd HH:mm:ss")    .serializeNulls()    .create();// 2. Parse listType listType = new TypeToken<List<User>>(){}.getType();List<User> users = gson.fromJson(json, listType);// 3. Parse generic responseType responseType = new TypeToken<ApiResponse<User>>(){}.getType();ApiResponse<User> response = gson.fromJson(json, responseType);


# Page 68

// 4. Field namingpublic class User {    @SerializedName("user_name")    private String userName;}// 5. Exclude fieldspublic class User {    @Expose    private String name;        private transient String password; // Excluded}// 6. Custom adapterGson gson = new GsonBuilder()    .registerTypeAdapter(Date.class, new CustomDateAdapter())    .create();
```Troubleshooting Checklist
```Problem: Fields are null after parsing├─> Check field names match JSON├─> Check for typos in @SerializedName├─> Verify JSON structure matches model└─> Check ProGuard rulesProblem: Exception during parsing├─> Verify no-arg constructor exists├─> Check for circular references├─> Validate JSON syntax└─> Check custom adapter implementationProblem: Performance issues├─> Reuse Gson instance├─> Avoid unnecessary fields├─> Use primitives when possible└─> Profile and measure


# Page 69

Problem: Dates not parsing├─> Check date format string├─> Register custom date adapter└─> Consider ISO 8601 format
```Progression Path
**Beginner Level: **1. Basic serialization/deserialization2. Simple objects and primitives3. Lists and arrays4. @SerializedName annotation
**Intermediate Level: **5. Nested objects6. Generic types with TypeToken7. Null handling8. Field exclusion9. Integration with Volley/Retrofit
**Advanced Level: **10. Custom type adapters11. Complex generic structures12. Performance optimization13. Error handling patterns14. Architecture patterns (Repository, DTO)Self-Assessment QuestionsTest your understanding:1. **Conceptual **: Explain the difference between serialization and deserialization in your own words.2. **Practical **: Given this JSON, design the corresponding Java class:
```json{


# Page 70

  "order_id": 123,  "items": [    {"name": "Product A", "price": 29.99, "quantity": 2},    {"name": "Product B", "price": 15.50, "quantity": 1}  ],  "total": 75.48,  "created_at": "2024-01-15T10:30:00Z"}
```3. **Problem-Solving **: You have a List<Product> but the API returns an array of product IDs. How would you handle this with a custom adapter?4. **Architecture **: When should you use separate DTO and domain models? What are the benefits?5. **Debugging **: Your app crashes with JsonSyntaxException. What are the top 3 things you would check?6. **Optimization **: You're parsing a JSON array with 10,000 items. What optimization strategies would you apply?Practice Project: Complete API IntegrationBuild a complete app that demonstrates all Gson concepts:
**Requirements: **1. Fetch data from a REST API2. Parse complex nested JSON3. Handle different date formats4. Display in RecyclerView5. Implement search/filter6. Cache parsed data7. Handle errors gracefully8. Write unit tests
**Suggested APIs: **JSONPlaceholder (jsonplaceholder.typicode.com)OpenWeather API


# Page 71

GitHub APINews APINext Steps
**Explore Related Topics: **Kotlin serialization libraryProtocol BuffersJackson JSON processorMoshi (modern alternative to Gson)GraphQL with Apollo Android
**Modern Android Development: **
```kotlin// Kotlin with data classesdata class User(    @SerializedName("id") val id: Int,    @SerializedName("name") val name: String,    @SerializedName("email") val email: String)// Kotlin serialization (alternative to Gson)@Serializabledata class User(    val id: Int,    val name: String,    val email: String)
```Final ThoughtsGson is a powerful tool that simplifies JSON parsing in Android. The key to mastery is:1. **Understanding the fundamentals ** - How JSON maps to Java objects2. **Practicing with real APIs ** - Experience different JSON structures3. **Learning from errors ** - Debug systematically4. **Following best practices ** - Write maintainable, testable code


# Page 72

5. **Staying curious ** - Explore advanced features when needed
**Remember **: The goal isn't to memorize every Gson feature, but to understand when and how to apply the right tool for your specific use case.End of Gson ModuleStart simple, experiment often, and gradually incorporate more advanced features as your needs grow. Happy coding!