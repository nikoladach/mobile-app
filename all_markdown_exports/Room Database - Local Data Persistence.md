# Room Database - Local Data Persistence


# Page 1

Room Database - Local Data PersistenceTable of Contents1. [Understanding Database Needs in Android ]()2. [What is Room? ]()3. [Room Architecture ]()4. [Setting Up Room ]()5. [Entities - Database Tables ]()6. [DAOs - Data Access Objects ]()7. [Database Class ]()8. [CRUD Operations ]()9. [Relationships ]()10. [Migrations ]()11. [Best Practices ]()12. [Summary ]()Understanding Database Needs in AndroidThe Problem: Where to Store Data?
**Scenario: ** You're building a notes app. Users create notes offline, and you need to:Save notes permanentlySearch through notesUpdate existing notesDelete notesWork offline
**Question: ** Where should you store this data?<details>


# Page 2

<summary>Think about the options...</summary>
**Options: **1. **In-memory ** (variables) - 
❌
 Lost when app closes2. **SharedPreferences ** - 
❌
 Only for simple key-value pairs3. **Files ** - 
❌
 Hard to query and manage4. **SQLite Database ** - 
✅
 Perfect for structured data!
**Why SQLite? **Relational databaseSQL queries for complex searchesTransactions for data integrityEfficient for large datasetsWorks offline</details>Before Room: Raw SQLite
```java// The old painful way...public class DatabaseHelper extends SQLiteOpenHelper {        private static final String CREATE_TABLE =         "CREATE TABLE users (" +        "id INTEGER PRIMARY KEY AUTOINCREMENT," +        "name TEXT NOT NULL," +        "email TEXT)";        @Override    public void onCreate(SQLiteDatabase db) {        db.execSQL(CREATE_TABLE);    }        public void insertUser(String name, String email) {        SQLiteDatabase db = getWritableDatabase();        ContentValues values = new ContentValues();        values.put("name", name);        values.put("email", email);        db.insert("users", null, values);


# Page 3

    }        public List<User> getAllUsers() {        List<User> users = new ArrayList<>();        SQLiteDatabase db = getReadableDatabase();        Cursor cursor = db.query("users", null, null, null, null, null, null);                while (cursor.moveToNext()) {            int id = cursor.getInt(cursor.getColumnIndex("id"));            String name = cursor.getString(cursor.getColumnIndex("name"));            String email = cursor.getString(cursor.getColumnIndex("email"));            users.add(new User(id, name, email));        }        cursor.close();        return users;    }}
```
**Problems: **Too much boilerplateError-prone (typos in SQL strings)No compile-time verificationManual object mappingHard to test
**What you really want: ** Simple, type-safe, and maintainable database code.What is Room?Room OverviewRoom is a persistence library that provides an abstraction layer over SQLite, making database access more robust and easier to use.
**Key Features: **


# Page 4

✅ Compile-time verification of SQL queries
✅ Annotation-based configuration
✅
 Minimal boilerplate
✅
 LiveData and RxJava support
✅
 Database migrations
✅
 Testing support
**Who makes it? ** Google (part of Android Jetpack)
**Architecture Comparison: **
```Raw SQLite:App → SQLiteOpenHelper → SQLite → DatabaseRoom:App → DAO → Room → SQLite → Database
```Room handles the tedious SQLite code for you!Room ArchitectureThe Three ComponentsRoom consists of three main components:
**1. Entity ** - Represents a table
```java@Entitypublic class User {    @PrimaryKey    private int id;    private String name;}


# Page 5

```
**2. DAO (Data Access Object) ** - Defines database operations
```java@Daopublic interface UserDao {    @Query("SELECT * FROM user")    List<User> getAll();}
```
**3. Database ** - Database holder
```java@Database(entities = {User.class}, version = 1)public abstract class AppDatabase extends RoomDatabase {    public abstract UserDao userDao();}
```
**Visual Architecture: **
```┌─────────────────────────────────┐│        Your Activity/Fragment   ││                ↓                ││         ViewModel (optional)    ││                ↓                ││          Repository             ││                ↓                │├─────────────────────────────────┤│              DAO                │ ← You define interface├─────────────────────────────────┤│             Room                │ ← Generates implementation├─────────────────────────────────┤│            SQLite               │├─────────────────────────────────┤│    Database File (.db)          │└─────────────────────────────────┘
```


# Page 6

Setting Up RoomStep 1: Add Dependencies
**build.gradle (Module: app): **
```gradledependencies {    def room_version = "2.6.1"    implementation "androidx.room:room-runtime:$room_version"    annotationProcessor "androidx.room:room-compiler:$room_version"        // Optional - RxJava support    implementation "androidx.room:room-rxjava3:$room_version"        // Optional - Testing    testImplementation "androidx.room:room-testing:$room_version"}
```
**For Kotlin: **
```gradle// Use kapt instead of annotationProcessorkapt "androidx.room:room-compiler:$room_version"
```Step 2: Enable Java 8
**build.gradle (Module: app): **
```gradleandroid {    compileOptions {        sourceCompatibility JavaVersion.VERSION_1_8        targetCompatibility JavaVersion.VERSION_1_8    }}
```


# Page 7

Entities - Database TablesBasic Entity
```java@Entity(tableName = "users")public class User {        @PrimaryKey(autoGenerate = true)    private int id;        @ColumnInfo(name = "user_name")    private String name;        private String email;  // Column name will be "email"        // Constructor    public User(String name, String email) {        this.name = name;        this.email = email;    }        // Getters and Setters    public int getId() { return id; }    public void setId(int id) { this.id = id; }        public String getName() { return name; }    public void setName(String name) { this.name = name; }        public String getEmail() { return email; }    public void setEmail(String email) { this.email = email; }}
```
**Key Annotations: **
`@Entity ` - Marks class as database table
`@PrimaryKey ` - Marks primary key field
`@ColumnInfo ` - Customizes column name


# Page 8

`autoGenerate = true ` - Auto-increment IDEntity with Composite Primary Key
```java@Entity(primaryKeys = {"firstName", "lastName"})public class Person {    private String firstName;    private String lastName;    private int age;        // Constructor, getters, setters...}
```Ignoring Fields
```java@Entitypublic class User {    @PrimaryKey    private int id;        private String name;        @Ignore    private String tempPassword;  // Not stored in database        // Room requires a constructor that includes all fields except @Ignore    public User(int id, String name) {        this.id = id;        this.name = name;    }        // Additional constructor can include ignored fields    @Ignore    public User(int id, String name, String tempPassword) {        this.id = id;        this.name = name;        this.tempPassword = tempPassword;    }


# Page 9

}
```Entity with Indexes
```java@Entity(indices = {@Index("name"), @Index(value = {"email"}, unique = true)})public class User {    @PrimaryKey    private int id;        private String name;    // Indexed for faster queries    private String email;   // Unique index - no duplicates}
```Default Values
```java@Entitypublic class Task {    @PrimaryKey(autoGenerate = true)    private int id;        private String title;        @ColumnInfo(defaultValue = "PENDING")    private String status;        @ColumnInfo(defaultValue = "CURRENT_TIMESTAMP")    private String createdAt;}
```Embedded Objects
```javapublic class Address {    private String street;    private String city;


# Page 10

    private String zipCode;        // Getters and setters...}@Entitypublic class User {    @PrimaryKey    private int id;        private String name;        @Embedded    private Address address;  // Address fields will be in user table}// Resulting table columns:// id, name, street, city, zipCode
```DAOs - Data Access ObjectsBasic DAO
```java@Daopublic interface UserDao {        // Insert    @Insert    void insert(User user);        @Insert    void insertAll(User... users);        @Insert    List<Long> insertUsers(List<User> users);  // Returns IDs        // Update


# Page 11

    @Update    void update(User user);        // Delete    @Delete    void delete(User user);        @Query("DELETE FROM users")    void deleteAll();        // Query - Get all    @Query("SELECT * FROM users")    List<User> getAll();        // Query - Get by ID    @Query("SELECT * FROM users WHERE id = :userId")    User getUserById(int userId);        // Query - Get count    @Query("SELECT COUNT(*) FROM users")    int getUserCount();}
```
**Key Annotations: **
`@Insert ` - Insert records
`@Update ` - Update records
`@Delete ` - Delete records
`@Query ` - Custom SQL queriesQuery with Parameters
```java@Daopublic interface UserDao {        // Single parameter    @Query("SELECT * FROM users WHERE name = :userName")    List<User> findByName(String userName);        // Multiple parameters


# Page 12

    @Query("SELECT * FROM users WHERE age > :minAge AND age < :maxAge")    List<User> findByAgeRange(int minAge, int maxAge);        // IN clause    @Query("SELECT * FROM users WHERE id IN (:userIds)")    List<User> loadAllByIds(int[] userIds);        // LIKE search    @Query("SELECT * FROM users WHERE name LIKE :searchQuery")    List<User> searchUsers(String searchQuery);}// UsageList<User> users = userDao.searchUsers("%john%");
```LiveData Queries
```java@Daopublic interface UserDao {        // Returns LiveData - automatically updates UI    @Query("SELECT * FROM users")    LiveData<List<User>> getAllUsers();        @Query("SELECT * FROM users WHERE id = :userId")    LiveData<User> getUserById(int userId);}// Usage in ViewModelpublic class UserViewModel extends ViewModel {    private UserDao userDao;    private LiveData<List<User>> allUsers;        public UserViewModel(Application application) {        AppDatabase db = AppDatabase.getInstance(application);        userDao = db.userDao();        allUsers = userDao.getAllUsers();    }        public LiveData<List<User>> getAllUsers() {


# Page 13

        return allUsers;    }}// Usage in ActivityviewModel.getAllUsers().observe(this, users -> {    // UI updates automatically when data changes    adapter.setUsers(users);});
```Conflict Strategies
```java@Daopublic interface UserDao {        // Replace on conflict    @Insert(onConflict = OnConflictStrategy.REPLACE)    void insert(User user);        // Ignore on conflict    @Insert(onConflict = OnConflictStrategy.IGNORE)    void insertOrIgnore(User user);        // Abort on conflict (default)    @Insert(onConflict = OnConflictStrategy.ABORT)    void insertOrAbort(User user);}
```Returning Values
```java@Daopublic interface UserDao {        // Return row ID    @Insert    long insert(User user);    


# Page 14

    // Return multiple row IDs    @Insert    List<Long> insertAll(List<User> users);        // Return number of updated rows    @Update    int update(User user);        // Return number of deleted rows    @Delete    int delete(User user);        @Query("DELETE FROM users WHERE age < :age")    int deleteUsersBelowAge(int age);}
```Complex Queries
```java@Daopublic interface UserDao {        // ORDER BY    @Query("SELECT * FROM users ORDER BY name ASC")    List<User> getAllUsersSorted();        // LIMIT    @Query("SELECT * FROM users LIMIT :limit")    List<User> getUsers(int limit);        // JOIN (we'll cover in Relationships section)    @Query("SELECT * FROM users INNER JOIN posts ON users.id = posts.userId")    Map<User, List<Post>> getUsersWithPosts();        // Aggregate functions    @Query("SELECT AVG(age) FROM users")    double getAverageAge();        @Query("SELECT MAX(age) FROM users")    int getMaxAge();    


# Page 15

    // GROUP BY    @Query("SELECT city, COUNT(*) as count FROM users GROUP BY city")    List<CityCount> getUserCountByCity();}// For GROUP BY, define a POJOpublic class CityCount {    public String city;    public int count;}
```Database ClassCreating the Database
```java@Database(entities = {User.class}, version = 1, exportSchema = false)public abstract class AppDatabase extends RoomDatabase {        // Define DAOs    public abstract UserDao userDao();        // Singleton pattern    private static volatile AppDatabase INSTANCE;        public static AppDatabase getInstance(Context context) {        if (INSTANCE == null) {            synchronized (AppDatabase.class) {                if (INSTANCE == null) {                    INSTANCE = Room.databaseBuilder(                        context.getApplicationContext(),                        AppDatabase.class,                        "app_database"                    ).build();                }            }        }        return INSTANCE;


# Page 16

    }}
```
**Key Points: **
`entities ` - List of all entity classes
`version ` - Database version (increment for migrations)
`exportSchema ` - Export schema for migrations (recommended true for production)Use **Singleton pattern ** to prevent multiple instancesMultiple Entities
```java@Database(    entities = {        User.class,        Post.class,        Comment.class    },    version = 1)public abstract class AppDatabase extends RoomDatabase {    public abstract UserDao userDao();    public abstract PostDao postDao();    public abstract CommentDao commentDao();}
```Database with Pre-population
```javapublic static AppDatabase getInstance(Context context) {    if (INSTANCE == null) {        INSTANCE = Room.databaseBuilder(            context.getApplicationContext(),            AppDatabase.class,            "app_database"        )        .addCallback(new Callback() {            @Override


# Page 17

            public void onCreate(@NonNull SupportSQLiteDatabase db) {                super.onCreate(db);                // Prepopulate database                Executors.newSingleThreadExecutor().execute(() -> {                    UserDao dao = INSTANCE.userDao();                    dao.insert(new User("John Doe", "john@example.com"));                    dao.insert(new User("Jane Smith", "jane@example.com"));                });            }        })        .build();    }    return INSTANCE;}
```Allowing Main Thread Queries (Not Recommended)
```java// 
❌
 NOT RECOMMENDED - Only for testing/prototypingAppDatabase db = Room.databaseBuilder(context, AppDatabase.class, "database")    .allowMainThreadQueries()  // Allows queries on main thread    .build();// 
✅
 RECOMMENDED - Use background threadsAppDatabase db = Room.databaseBuilder(context, AppDatabase.class, "database")    .build();
```CRUD OperationsCreate (Insert)
```javapublic class UserRepository {    private UserDao userDao;    private ExecutorService executorService;    


# Page 18

    public UserRepository(Application application) {        AppDatabase db = AppDatabase.getInstance(application);        userDao = db.userDao();        executorService = Executors.newSingleThreadExecutor();    }        public void insert(User user) {        executorService.execute(() -> {            userDao.insert(user);        });    }        public void insertWithCallback(User user, InsertCallback callback) {        executorService.execute(() -> {            long id = userDao.insert(user);            // Return to main thread            new Handler(Looper.getMainLooper()).post(() -> {                callback.onInsertComplete(id);            });        });    }        public interface InsertCallback {        void onInsertComplete(long id);    }}
```Read (Query)
```java// Using LiveData (Recommended)public LiveData<List<User>> getAllUsers() {    return userDao.getAllUsers();}// Using AsyncTask (Deprecated but still seen)public void getAllUsers(UserCallback callback) {    new AsyncTask<Void, Void, List<User>>() {        @Override        protected List<User> doInBackground(Void... voids) {            return userDao.getAll();


# Page 19

        }                @Override        protected void onPostExecute(List<User> users) {            callback.onUsersLoaded(users);        }    }.execute();}// Using Executorpublic void getAllUsers(UserCallback callback) {    executorService.execute(() -> {        List<User> users = userDao.getAll();        new Handler(Looper.getMainLooper()).post(() -> {            callback.onUsersLoaded(users);        });    });}
```Update
```javapublic void update(User user) {    executorService.execute(() -> {        userDao.update(user);    });}// Update specific fields@Query("UPDATE users SET email = :email WHERE id = :userId")void updateEmail(int userId, String email);
```Delete
```javapublic void delete(User user) {    executorService.execute(() -> {        userDao.delete(user);    });


# Page 20

}public void deleteAll() {    executorService.execute(() -> {        userDao.deleteAll();    });}
```Complete Repository Example
```javapublic class UserRepository {    private UserDao userDao;    private LiveData<List<User>> allUsers;    private ExecutorService executorService;        public UserRepository(Application application) {        AppDatabase database = AppDatabase.getInstance(application);        userDao = database.userDao();        allUsers = userDao.getAllUsers();        executorService = Executors.newSingleThreadExecutor();    }        // LiveData is observed on main thread automatically    public LiveData<List<User>> getAllUsers() {        return allUsers;    }        public void insert(User user) {        executorService.execute(() -> userDao.insert(user));    }        public void update(User user) {        executorService.execute(() -> userDao.update(user));    }        public void delete(User user) {        executorService.execute(() -> userDao.delete(user));    }        public void deleteAll() {


# Page 21

        executorService.execute(() -> userDao.deleteAll());    }}
```RelationshipsOne-to-Many Relationship
**Example: ** One user has many posts
```java// User entity@Entitypublic class User {    @PrimaryKey    private int userId;    private String name;        // Getters and setters...}// Post entity@Entitypublic class Post {    @PrimaryKey    private int postId;        private int userId;  // Foreign key        private String title;    private String content;        // Getters and setters...}// POJO for relationshippublic class UserWithPosts {


# Page 22

    @Embedded    public User user;        @Relation(        parentColumn = "userId",        entityColumn = "userId"    )    public List<Post> posts;}// DAO@Daopublic interface UserDao {        @Transaction    @Query("SELECT * FROM User")    List<UserWithPosts> getUsersWithPosts();        @Transaction    @Query("SELECT * FROM User WHERE userId = :userId")    UserWithPosts getUserWithPosts(int userId);}
```Many-to-Many Relationship
**Example: ** Users and Groups (many users in many groups)
```java// User entity@Entitypublic class User {    @PrimaryKey    private int userId;    private String name;}// Group entity@Entitypublic class Group {    @PrimaryKey    private int groupId;


# Page 23

    private String groupName;}// Junction table (cross-reference)@Entity(primaryKeys = {"userId", "groupId"})public class UserGroupCrossRef {    private int userId;    private int groupId;}// POJO for user with groupspublic class UserWithGroups {    @Embedded    public User user;        @Relation(        parentColumn = "userId",        entityColumn = "groupId",        associateBy = @Junction(UserGroupCrossRef.class)    )    public List<Group> groups;}// POJO for group with userspublic class GroupWithUsers {    @Embedded    public Group group;        @Relation(        parentColumn = "groupId",        entityColumn = "userId",        associateBy = @Junction(UserGroupCrossRef.class)    )    public List<User> users;}// DAO@Daopublic interface UserDao {        @Transaction    @Query("SELECT * FROM User")    List<UserWithGroups> getUsersWithGroups();


# Page 24

        @Transaction    @Query("SELECT * FROM Group")    List<GroupWithUsers> getGroupsWithUsers();}
```Foreign Keys with Cascade
```java@Entity(    foreignKeys = @ForeignKey(        entity = User.class,        parentColumns = "userId",        childColumns = "userId",        onDelete = ForeignKey.CASCADE  // Delete posts when user is deleted    ))public class Post {    @PrimaryKey    private int postId;        private int userId;        private String title;}
```MigrationsWhy Migrations?When you change your database schema (add/remove/modify tables or columns), you need to migrate existing data.Simple Migration Example


# Page 25

```java// Version 1 -> Version 2: Add "age" column to users tablestatic final Migration MIGRATION_1_2 = new Migration(1, 2) {    @Override    public void migrate(@NonNull SupportSQLiteDatabase database) {        database.execSQL("ALTER TABLE users ADD COLUMN age INTEGER NOT NULL DEFAULT 0");    }};// Add migration to databaseAppDatabase db = Room.databaseBuilder(context, AppDatabase.class, "database")    .addMigrations(MIGRATION_1_2)    .build();
```Multiple Migrations
```java// Migration 1 -> 2: Add age columnstatic final Migration MIGRATION_1_2 = new Migration(1, 2) {    @Override    public void migrate(@NonNull SupportSQLiteDatabase database) {        database.execSQL("ALTER TABLE users ADD COLUMN age INTEGER NOT NULL DEFAULT 0");    }};// Migration 2 -> 3: Add posts tablestatic final Migration MIGRATION_2_3 = new Migration(2, 3) {    @Override    public void migrate(@NonNull SupportSQLiteDatabase database) {        database.execSQL(            "CREATE TABLE posts (" +            "id INTEGER PRIMARY KEY NOT NULL," +            "title TEXT," +            "userId INTEGER NOT NULL)"        );    }};


# Page 26

// Add all migrationsAppDatabase db = Room.databaseBuilder(context, AppDatabase.class, "database")    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)    .build();
```Destructive Migration (Last Resort)
```java// 
❌
 WARNING: Deletes all data!AppDatabase db = Room.databaseBuilder(context, AppDatabase.class, "database")    .fallbackToDestructiveMigration()  // Clears database on schema change    .build();// Better: Destructive migration only from specific versionAppDatabase db = Room.databaseBuilder(context, AppDatabase.class, "database")    .fallbackToDestructiveMigrationFrom(1, 2)  // Only for versions 1 and 2    .build();
```Best Practices1. Use Repository Pattern
```java// 
✅
 GOODpublic class UserRepository {    private UserDao userDao;        public LiveData<List<User>> getAllUsers() {        return userDao.getAllUsers();    }}// ActivityUserRepository repository = new UserRepository(getApplication());repository.getAllUsers().observe(this, users -> {});


# Page 27

// 
❌ BAD - Direct DAO access from ActivityAppDatabase.getInstance(this).userDao().getAllUsers();
```2. Use ViewModel with LiveData
```java// 
✅
 GOODpublic class UserViewModel extends AndroidViewModel {    private UserRepository repository;    private LiveData<List<User>> allUsers;        public UserViewModel(Application application) {        super(application);        repository = new UserRepository(application);        allUsers = repository.getAllUsers();    }        public LiveData<List<User>> getAllUsers() {        return allUsers;    }        public void insert(User user) {        repository.insert(user);    }}
```3. Never Block Main Thread
```java// 
✅
 GOOD - Background threadexecutorService.execute(() -> {    userDao.insert(user);});// 
✅
 ALSO GOOD - LiveData (Room handles threading)LiveData<List<User>> users = userDao.getAllUsers();// 
❌
 BAD - Main threaduserDao.insert(user);  // Crashes in production


# Page 28

```4. Use Transactions for Multiple Operations
```java@Daopublic interface UserDao {        @Transaction    @Query("SELECT * FROM users")    List<UserWithPosts> getUsersWithPosts();        // Multiple operations in one transaction    @Transaction    default void updateUserAndDeletePosts(User user, List<Post> posts) {        update(user);        for (Post post : posts) {            delete(post);        }    }        @Update    void update(User user);        @Delete    void delete(Post post);}
```5. Handle Database Errors
```javapublic void insert(User user, InsertCallback callback) {    executorService.execute(() -> {        try {            long id = userDao.insert(user);            new Handler(Looper.getMainLooper()).post(() -> {                callback.onSuccess(id);            });        } catch (SQLiteConstraintException e) {            new Handler(Looper.getMainLooper()).post(() -> {


# Page 29

                callback.onError("User already exists");            });        } catch (Exception e) {            new Handler(Looper.getMainLooper()).post(() -> {                callback.onError(e.getMessage());            });        }    });}
```6. Use Indexes for Performance
```java// 
✅
 GOOD - Index frequently queried columns@Entity(indices = {    @Index("email"),    @Index("age")})public class User {    @PrimaryKey    private int id;    private String email;    private int age;}
```7. Close Database Properly
```java// Generally not needed - Room handles this// But if you need to close:@Overrideprotected void onDestroy() {    super.onDestroy();    AppDatabase.getInstance(this).close();}
```8. Export Schema for Testing


# Page 30

```gradleandroid {    defaultConfig {        javaCompileOptions {            annotationProcessorOptions {                arguments = ["room.schemaLocation": "$projectDir/schemas".toString()]            }        }    }}
```9. Use Type Converters for Complex Types
```java// For storing Date objectspublic class Converters {    @TypeConverter    public static Date fromTimestamp(Long value) {        return value == null ? null : new Date(value);    }        @TypeConverter    public static Long dateToTimestamp(Date date) {        return date == null ? null : date.getTime();    }}// Register converters@Database(entities = {User.class}, version = 1)@TypeConverters({Converters.class})public abstract class AppDatabase extends RoomDatabase {    public abstract UserDao userDao();}// Now you can use Date in entities@Entitypublic class User {    @PrimaryKey    private int id;


# Page 31

    private String name;    private Date createdAt;  // Room will use converter}
```10. Testing
```java@RunWith(AndroidJUnit4.class)public class UserDaoTest {    private AppDatabase database;    private UserDao userDao;        @Before    public void createDb() {        Context context = ApplicationProvider.getApplicationContext();        database = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)            .allowMainThreadQueries()  // OK for testing            .build();        userDao = database.userDao();    }        @After    public void closeDb() {        database.close();    }        @Test    public void writeUserAndRead() {        User user = new User("John", "john@test.com");        userDao.insert(user);                List<User> users = userDao.getAll();        assertEquals(1, users.size());        assertEquals("John", users.get(0).getName());    }}
```


# Page 32

SummaryCore Concepts Mastered1. **Room Components **Entity (table)DAO (queries)Database (holder)2. **Entities **
`@Entity `, `@PrimaryKey `, `@ColumnInfo `Auto-increment IDsIndexes and constraintsEmbedded objects3. **DAOs **
`@Insert `, `@Update `, `@Delete `, `@Query `LiveData supportConflict strategiesComplex queries4. **Database Operations **CRUD operationsBackground threadingLiveData integrationRepository pattern5. **Relationships **One-to-ManyMany-to-ManyForeign keysCascade operations6. **Migrations **Schema changesVersion management


# Page 33

Data preservationQuick Reference
**Setup: **
```java// 1. Entity@Entitypublic class User {    @PrimaryKey(autoGenerate = true)    private int id;    private String name;}// 2. DAO@Daopublic interface UserDao {    @Insert    void insert(User user);        @Query("SELECT * FROM user")    LiveData<List<User>> getAll();}// 3. Database@Database(entities = {User.class}, version = 1)public abstract class AppDatabase extends RoomDatabase {    public abstract UserDao userDao();}// 4. UsageAppDatabase db = Room.databaseBuilder(context, AppDatabase.class, "db").build();UserDao dao = db.userDao();
```Common AnnotationsAnnotationPurpose


# Page 34

@EntityDefine table@PrimaryKeyPrimary key field@ColumnInfoCustomize column@IgnoreExclude field@EmbeddedEmbed object@DaoDefine DAO interface@InsertInsert operation@UpdateUpdate operation@DeleteDelete operation@QueryCustom query@DatabaseDatabase class@TypeConverterConvert types@TransactionAtomic operation@RelationDefine relationshipCommon Mistakes1. 
❌
 Database operations on main thread2. 
❌
 Not using Singleton for database3. 
❌
 Forgetting @PrimaryKey4. 
❌
 Not handling migrations5. 
❌
 Creating multiple database instances6. 
❌
 Not using LiveData for reactive updates7. 
❌
 Storing complex objects without @TypeConverter
**End of Room Database Section **