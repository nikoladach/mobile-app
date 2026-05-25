# Retrofit - Type-Safe HTTP Client


# Page 1

Retrofit - Type-Safe HTTP ClientTable of Contents1. [The Problem Retrofit Solves ]()2. [What is Retrofit? ]()3. [Setting Up Retrofit ]()4. [Creating API Interfaces ]()5. [Working with Responses ]()6. [Request Types and Annotations ]()7. [Converters and Serialization ]()8. [Advanced Features ]()9. [Best Practices ]()10. [Summary ]()The Problem Retrofit SolvesStarting with a Real ScenarioImagine you're building an app that uses a REST API with these endpoints:
```GET    /users          - Get all usersGET    /users/{id}     - Get user by IDPOST   /users          - Create new userPUT    /users/{id}     - Update userDELETE /users/{id}     - Delete user
```
**Challenge: ** Using OkHttp, how would you implement these 5 endpoints?<details>


# Page 2

<summary>Think about the code you'd need to write...</summary>
```java// With OkHttp - lots of boilerplate!// GET all userspublic void getAllUsers(Callback callback) {    Request request = new Request.Builder()        .url("https://api.example.com/users")        .build();    client.newCall(request).enqueue(callback);}// GET user by IDpublic void getUserById(int id, Callback callback) {    Request request = new Request.Builder()        .url("https://api.example.com/users/" + id)        .build();    client.newCall(request).enqueue(callback);}// POST create userpublic void createUser(User user, Callback callback) {    String json = convertUserToJson(user);  // Manual JSON conversion    RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));    Request request = new Request.Builder()        .url("https://api.example.com/users")        .post(body)        .build();    client.newCall(request).enqueue(callback);}// ... and so on for PUT and DELETE
```
**Problems: **Lots of repetitive codeManual JSON conversionManual URL constructionManual callback handlingNo type safety


# Page 3

Error-prone</details>What You Really Want
```java// With Retrofit - clean and simple!public interface UserService {    @GET("users")    Call<List<User>> getAllUsers();        @GET("users/{id}")    Call<User> getUserById(@Path("id") int id);        @POST("users")    Call<User> createUser(@Body User user);        @PUT("users/{id}")    Call<User> updateUser(@Path("id") int id, @Body User user);        @DELETE("users/{id}")    Call<Void> deleteUser(@Path("id") int id);}
```
**That's Retrofit! ** Clean, type-safe, and automatic.What is Retrofit?Retrofit OverviewRetrofit is a type-safe HTTP client for Android and Java that turns your REST API into a Java interface.
**Key Features: **


# Page 4

✅ Clean, declarative API definitions
✅ Automatic JSON/XML conversion
✅
 Type-safe requests and responses
✅
 Built on top of OkHttp
✅
 Easy error handling
✅
 Support for RxJava, Coroutines
✅
 Powerful customization
**Who makes it? ** Square (same company as OkHttp)
**Why use Retrofit? **Industry standard for REST APIsReduces boilerplate by 90%Type safety catches errors at compile timeHighly testableExcellent documentationRetrofit Architecture
```Your App    ↓Retrofit Interface    ↓Retrofit (generates implementation)    ↓OkHttp (handles HTTP)    ↓Network
```
**Key Insight: ** You define the interface, Retrofit generates the implementation!Setting Up Retrofit


# Page 5

Step 1: Add Dependencies
**build.gradle (Module: app): **
```gradledependencies {    // Retrofit    implementation 'com.squareup.retrofit2:retrofit:2.9.0'        // Gson converter for JSON parsing    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'        // OkHttp (for logging)    implementation 'com.squareup.okhttp3:logging-interceptor:4.12.0'}
```
**Note: ** Retrofit includes OkHttp, but we add logging-interceptor separately.Step 2: Internet Permission
**AndroidManifest.xml: **
```xml<uses-permission android:name="android.permission.INTERNET" />
```Step 3: Create Data ModelsBefore defining the API, create model classes that match your API responses.
**Example API Response: **
```json{  "id": 1,  "name": "John Doe",  "email": "john@example.com",  "phone": "123-456-7890"}
```


# Page 6

**Java Model Class: **
```javapublic class User {    private int id;    private String name;    private String email;    private String phone;        // Constructors    public User() {}        public User(String name, String email, String phone) {        this.name = name;        this.email = email;        this.phone = phone;    }        // Getters and Setters    public int getId() { return id; }    public void setId(int id) { this.id = id; }        public String getName() { return name; }    public void setName(String name) { this.name = name; }        public String getEmail() { return email; }    public void setEmail(String email) { this.email = email; }        public String getPhone() { return phone; }    public void setPhone(String phone) { this.phone = phone; }}
```
**Pro Tip: ** Field names should match JSON keys, or use `@SerializedName ` annotation.Creating API InterfacesBasic API Interface


# Page 7

```javapublic interface ApiService {        // GET request - list of users    @GET("users")    Call<List<User>> getUsers();        // GET request - single user    @GET("users/{id}")    Call<User> getUser(@Path("id") int userId);        // POST request - create user    @POST("users")    Call<User> createUser(@Body User user);        // PUT request - update user    @PUT("users/{id}")    Call<User> updateUser(@Path("id") int userId, @Body User user);        // DELETE request    @DELETE("users/{id}")    Call<Void> deleteUser(@Path("id") int userId);}
```
**Understanding the Annotations: **
`@GET `, `@POST `, `@PUT `, `@DELETE ` - HTTP method and path
`@Path ` - URL path parameter
`@Body ` - Request body
`Call<T> ` - Return type (T is the response model)Creating Retrofit Instance
```javapublic class RetrofitClient {    private static final String BASE_URL = "https://api.example.com/";    private static Retrofit retrofit = null;        public static Retrofit getClient() {        if (retrofit == null) {            retrofit = new Retrofit.Builder()


# Page 8

                .baseUrl(BASE_URL)                .addConverterFactory(GsonConverterFactory.create())                .build();        }        return retrofit;    }}
```
**Important: ** Create only ONE Retrofit instance and reuse it!Getting API Service Instance
```java// In your Activity or FragmentApiService apiService = RetrofitClient.getClient().create(ApiService.class);
```
**What happens here? ** Retrofit generates an implementation of your interface at runtime!Working with ResponsesMaking Asynchronous Calls
```javapublic class UserActivity extends AppCompatActivity {    private ApiService apiService;    private RecyclerView recyclerView;    private UserAdapter adapter;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_user);                recyclerView = findViewById(R.id.recyclerView);        apiService = RetrofitClient.getClient().create(ApiService.class);


# Page 9

                fetchUsers();    }        private void fetchUsers() {        Call<List<User>> call = apiService.getUsers();                call.enqueue(new Callback<List<User>>() {            @Override            public void onResponse(@NonNull Call<List<User>> call,                                   @NonNull Response<List<User>> response) {                if (response.isSuccessful() && response.body() != null) {                    List<User> users = response.body();                                        // Update UI                    adapter = new UserAdapter(users);                    recyclerView.setAdapter(adapter);                } else {                    // HTTP error (4xx, 5xx)                    Toast.makeText(UserActivity.this,                         "Error: " + response.code(),                         Toast.LENGTH_SHORT).show();                }            }                        @Override            public void onFailure(@NonNull Call<List<User>> call,                                 @NonNull Throwable t) {                // Network error                Toast.makeText(UserActivity.this,                     "Network error: " + t.getMessage(),                     Toast.LENGTH_SHORT).show();            }        });    }}
```
**Key Points: **
`onResponse() ` - Called for any HTTP response (including errors)
`onFailure() ` - Called for network failures
`response.isSuccessful() ` - Checks if status code is 2xx


# Page 10

`response.body() ` - The parsed response objectMaking Synchronous Calls
**Warning: ** Never call on main thread!
```java// Must be called from background threadprivate void fetchUsersSynchronously() {    ExecutorService executor = Executors.newSingleThreadExecutor();    executor.execute(() -> {        try {            Call<List<User>> call = apiService.getUsers();            Response<List<User>> response = call.execute();  // Synchronous                        if (response.isSuccessful()) {                List<User> users = response.body();                                // Update UI on main thread                runOnUiThread(() -> {                    adapter = new UserAdapter(users);                    recyclerView.setAdapter(adapter);                });            }        } catch (IOException e) {            e.printStackTrace();        }    });}
```
**When to use: **TestingBackground servicesWhen you already have proper threadingHandling Different Response Types
```java@Override


# Page 11

public void onResponse(@NonNull Call<List<User>> call,                       @NonNull Response<List<User>> response) {        if (response.isSuccessful()) {        // 2xx response        List<User> users = response.body();                if (users != null && !users.isEmpty()) {            displayUsers(users);        } else {            showEmptyState();        }            } else {        // 4xx or 5xx response        int statusCode = response.code();                switch (statusCode) {            case 400:                showError("Bad request");                break;            case 401:                showError("Unauthorized");                handleUnauthorized();                break;            case 404:                showError("Not found");                break;            case 500:                showError("Server error");                break;            default:                showError("Error: " + statusCode);        }                // Try to parse error body        try {            String errorBody = response.errorBody().string();            Log.e("API Error", errorBody);        } catch (IOException e) {            e.printStackTrace();        }    }


# Page 12

}
```Request Types and AnnotationsQuery Parameters
```javapublic interface ApiService {        // Single query parameter    @GET("users")    Call<List<User>> getUsers(@Query("page") int page);        // Multiple query parameters    @GET("users")    Call<List<User>> searchUsers(        @Query("name") String name,        @Query("age") int age,        @Query("sort") String sortBy    );        // Query map for dynamic parameters    @GET("users")    Call<List<User>> getUsers(@QueryMap Map<String, String> options);}// UsageCall<List<User>> call = apiService.getUsers(1);// GET /users?page=1Map<String, String> options = new HashMap<>();options.put("page", "1");options.put("limit", "20");Call<List<User>> call = apiService.getUsers(options);// GET /users?page=1&limit=20
```


# Page 13

Path Parameters
```javapublic interface ApiService {        // Single path parameter    @GET("users/{id}")    Call<User> getUser(@Path("id") int userId);        // Multiple path parameters    @GET("users/{userId}/posts/{postId}")    Call<Post> getUserPost(        @Path("userId") int userId,        @Path("postId") int postId    );}// UsageCall<User> call = apiService.getUser(123);// GET /users/123
```Headers
```javapublic interface ApiService {        // Static header    @Headers("Accept: application/json")    @GET("users")    Call<List<User>> getUsers();        // Multiple static headers    @Headers({        "Accept: application/json",        "User-Agent: MyApp/1.0"    })    @GET("users")    Call<List<User>> getUsersWithHeaders();        // Dynamic header    @GET("users")


# Page 14

    Call<List<User>> getUsers(@Header("Authorization") String token);        // Header map    @GET("users")    Call<List<User>> getUsers(@HeaderMap Map<String, String> headers);}// UsageString token = "Bearer " + authToken;Call<List<User>> call = apiService.getUsers(token);
```Form Data
```javapublic interface ApiService {        // Form-encoded data    @FormUrlEncoded    @POST("login")    Call<LoginResponse> login(        @Field("username") String username,        @Field("password") String password    );        // Form field map    @FormUrlEncoded    @POST("register")    Call<User> register(@FieldMap Map<String, String> fields);}// UsageCall<LoginResponse> call = apiService.login("john@example.com", "password123");
```Multipart (File Upload)
```javapublic interface ApiService {    


# Page 15

    // Upload single file    @Multipart    @POST("upload")    Call<UploadResponse> uploadFile(        @Part MultipartBody.Part file,        @Part("description") RequestBody description    );        // Upload multiple files    @Multipart    @POST("upload")    Call<UploadResponse> uploadFiles(        @Part List<MultipartBody.Part> files,        @Part("userId") RequestBody userId    );}// Usage - Upload single fileFile file = new File(filePath);RequestBody requestFile = RequestBody.create(    file,     MediaType.parse("image/*"));MultipartBody.Part body = MultipartBody.Part.createFormData(    "image",           // parameter name    file.getName(),    // filename    requestFile        // file data);RequestBody description = RequestBody.create(    "Profile photo",    MediaType.parse("text/plain"));Call<UploadResponse> call = apiService.uploadFile(body, description);
```URL Manipulation
```javapublic interface ApiService {


# Page 16

        // Full URL (ignores base URL)    @GET    Call<User> getUserFromUrl(@Url String url);        // Encoded query parameter (don't encode special characters)    @GET("search")    Call<List<Result>> search(@Query(value = "q", encoded = true) String query);}// UsageCall<User> call = apiService.getUserFromUrl("https://another-api.com/user/123");
```Converters and SerializationGson Converter (Default)
```gradleimplementation 'com.squareup.retrofit2:converter-gson:2.9.0'
```
```javaRetrofit retrofit = new Retrofit.Builder()    .baseUrl(BASE_URL)    .addConverterFactory(GsonConverterFactory.create())    .build();
```
**JSON field name different from Java field? **
```javapublic class User {    @SerializedName("user_id")    private int id;    


# Page 17

    @SerializedName("user_name")    private String name;        @SerializedName("email_address")    private String email;}
```
**Exclude fields from JSON: **
```javapublic class User {    private int id;    private String name;        @Expose(serialize = false, deserialize = false)    private String password;  // Never sent to/from server}
```Moshi Converter (Alternative)
```gradleimplementation 'com.squareup.retrofit2:converter-moshi:2.9.0'implementation 'com.squareup.moshi:moshi:1.15.0'
```
```javaMoshi moshi = new Moshi.Builder().build();Retrofit retrofit = new Retrofit.Builder()    .baseUrl(BASE_URL)    .addConverterFactory(MoshiConverterFactory.create(moshi))    .build();
```
**Moshi is: **Faster than GsonMore modernBetter error messages


# Page 18

Kotlin-friendlyCustom Gson Configuration
```javaGson gson = new GsonBuilder()    .setLenient()    .setDateFormat("yyyy-MM-dd'T'HH:mm:ss")    .excludeFieldsWithoutExposeAnnotation()    .create();Retrofit retrofit = new Retrofit.Builder()    .baseUrl(BASE_URL)    .addConverterFactory(GsonConverterFactory.create(gson))    .build();
```Handling Nested JSON
**API Response: **
```json{  "status": "success",  "data": {    "user": {      "id": 1,      "name": "John"    }  }}
```
**Model Classes: **
```javapublic class ApiResponse<T> {    private String status;    private T data;        public String getStatus() { return status; }    public T getData() { return data; }


# Page 19

}public class UserData {    private User user;        public User getUser() { return user; }}// API Interface@GET("users/{id}")Call<ApiResponse<UserData>> getUser(@Path("id") int id);
```Advanced FeaturesAdding Logging Interceptor
```javapublic class RetrofitClient {    private static final String BASE_URL = "https://api.example.com/";    private static Retrofit retrofit = null;        public static Retrofit getClient() {        if (retrofit == null) {                        // Create logging interceptor            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();            logging.setLevel(HttpLoggingInterceptor.Level.BODY);                        // Create OkHttpClient with interceptor            OkHttpClient client = new OkHttpClient.Builder()                .addInterceptor(logging)                .connectTimeout(30, TimeUnit.SECONDS)                .readTimeout(30, TimeUnit.SECONDS)                .build();                        // Create Retrofit with custom client            retrofit = new Retrofit.Builder()                .baseUrl(BASE_URL)


# Page 20

                .client(client)                .addConverterFactory(GsonConverterFactory.create())                .build();        }        return retrofit;    }}
```Authentication Interceptor
```javapublic class AuthInterceptor implements Interceptor {    private String authToken;        public AuthInterceptor(String token) {        this.authToken = token;    }        @NonNull    @Override    public Response intercept(@NonNull Chain chain) throws IOException {        Request original = chain.request();                Request.Builder requestBuilder = original.newBuilder()            .header("Authorization", "Bearer " + authToken)            .header("Accept", "application/json")            .method(original.method(), original.body());                Request request = requestBuilder.build();        return chain.proceed(request);    }}// Add to OkHttpClientOkHttpClient client = new OkHttpClient.Builder()    .addInterceptor(new AuthInterceptor(userToken))    .build();
```Token Refresh Interceptor


# Page 21

```javapublic class TokenInterceptor implements Interceptor {        @NonNull    @Override    public Response intercept(@NonNull Chain chain) throws IOException {        Request request = chain.request();        Response response = chain.proceed(request);                // If unauthorized, try to refresh token        if (response.code() == 401) {            synchronized (this) {                // Refresh token                String newToken = refreshToken();                                if (newToken != null) {                    // Retry request with new token                    Request newRequest = request.newBuilder()                        .header("Authorization", "Bearer " + newToken)                        .build();                                        response.close();                    return chain.proceed(newRequest);                }            }        }                return response;    }        private String refreshToken() {        // Implement token refresh logic        return null;    }}
```Custom Error Handling
```javapublic class ApiResponse<T> {


# Page 22

    private T data;    private String error;    private int code;        public boolean isSuccess() {        return error == null;    }        public T getData() { return data; }    public String getError() { return error; }    public int getCode() { return code; }}// Usagecall.enqueue(new Callback<ApiResponse<User>>() {    @Override    public void onResponse(@NonNull Call<ApiResponse<User>> call,                           @NonNull Response<ApiResponse<User>> response) {        if (response.isSuccessful() && response.body() != null) {            ApiResponse<User> apiResponse = response.body();                        if (apiResponse.isSuccess()) {                User user = apiResponse.getData();                // Handle success            } else {                String errorMessage = apiResponse.getError();                // Handle API error            }        }    }        @Override    public void onFailure(@NonNull Call<ApiResponse<User>> call,                         @NonNull Throwable t) {        // Handle network error    }});
```Cancelling Requests
```java


# Page 23

public class MyActivity extends AppCompatActivity {    private Call<List<User>> call;        private void fetchUsers() {        call = apiService.getUsers();        call.enqueue(callback);    }        @Override    protected void onDestroy() {        super.onDestroy();                // Cancel ongoing request        if (call != null && !call.isCanceled()) {            call.cancel();        }    }}
```Rx Java Integration
```gradleimplementation 'com.squareup.retrofit2:adapter-rxjava3:2.9.0'implementation 'io.reactivex.rxjava3:rxjava:3.1.5'implementation 'io.reactivex.rxjava3:rxandroid:3.0.2'
```
```java// API Interfacepublic interface ApiService {    @GET("users")    Observable<List<User>> getUsers();}// Setup RetrofitRetrofit retrofit = new Retrofit.Builder()    .baseUrl(BASE_URL)    .addConverterFactory(GsonConverterFactory.create())    .addCallAdapterFactory(RxJava3CallAdapterFactory.create())    .build();


# Page 24

// UsageapiService.getUsers()    .subscribeOn(Schedulers.io())    .observeOn(AndroidSchedulers.mainThread())    .subscribe(        users -> {            // Handle success        },        error -> {            // Handle error        }    );
```Best Practices1. Singleton Retrofit Instance
```java// 
✅
 GOODpublic class RetrofitClient {    private static Retrofit retrofit = null;        public static Retrofit getClient() {        if (retrofit == null) {            retrofit = new Retrofit.Builder()                .baseUrl(BASE_URL)                .addConverterFactory(GsonConverterFactory.create())                .build();        }        return retrofit;    }}// 
❌
 BADpublic void makeRequest() {    Retrofit retrofit = new Retrofit.Builder()...build();  // New instance!}


# Page 25

```2. Organize API Interfaces
```java// 
✅
 GOOD - Separate interfaces by domainpublic interface UserService {    @GET("users")    Call<List<User>> getUsers();}public interface PostService {    @GET("posts")    Call<List<Post>> getPosts();}// 
❌
 BAD - Everything in one interfacepublic interface ApiService {    // 50+ methods for different domains}
```3. Use Response Wrapper
```java// 
✅
 GOOD - Consistent response structurepublic class ApiResponse<T> {    private int code;    private String message;    private T data;}@GET("users")Call<ApiResponse<List<User>>> getUsers();// 
❌
 BAD - Inconsistent responses@GET("users")Call<List<User>> getUsers();@GET("posts")Call<PostResponse> getPosts();  // Different wrapper


# Page 26

```4. Handle Both Success and Failure
```java// 
✅
 GOODcall.enqueue(new Callback<List<User>>() {    @Override    public void onResponse(...) {        if (response.isSuccessful()) {            // Handle success        } else {            // Handle HTTP error        }    }        @Override    public void onFailure(...) {        // Handle network error    }});// 
❌
 BADcall.enqueue(new Callback<List<User>>() {    @Override    public void onResponse(...) {        // Only handling success case    }        @Override    public void onFailure(...) {        // Empty    }});
```5. Use Proper Timeouts
```java// 
✅
 GOODOkHttpClient client = new OkHttpClient.Builder()


# Page 27

    .connectTimeout(30, TimeUnit.SECONDS)    .readTimeout(30, TimeUnit.SECONDS)    .writeTimeout(30, TimeUnit.SECONDS)    .build();// 
❌
 BAD - No custom timeouts (uses defaults)OkHttpClient client = new OkHttpClient();
```6. Use Base URL Correctly
```java// 
✅
 GOOD.baseUrl("https://api.example.com/v1/")  // Trailing slash@GET("users")  // Relative path, no leading slash// 
❌
 BAD.baseUrl("https://api.example.com/v1")  // No trailing slash@GET("/users")  // Leading slash - might not work as expected
```7. Create Repository Pattern
```java// 
✅
 GOOD - Repository handles API callspublic class UserRepository {    private ApiService apiService;        public UserRepository() {        apiService = RetrofitClient.getClient().create(ApiService.class);    }        public void getUsers(Callback<List<User>> callback) {        Call<List<User>> call = apiService.getUsers();        call.enqueue(callback);    }}// Activity/Fragment


# Page 28

UserRepository repository = new UserRepository();repository.getUsers(callback);
```8. Use LiveData with Repository
```javapublic class UserRepository {    private ApiService apiService;        public LiveData<List<User>> getUsers() {        MutableLiveData<List<User>> usersLiveData = new MutableLiveData<>();                apiService.getUsers().enqueue(new Callback<List<User>>() {            @Override            public void onResponse(...) {                if (response.isSuccessful()) {                    usersLiveData.setValue(response.body());                }            }                        @Override            public void onFailure(...) {                usersLiveData.setValue(null);            }        });                return usersLiveData;    }}// In ViewModelpublic class UserViewModel extends ViewModel {    private UserRepository repository;    private LiveData<List<User>> users;        public UserViewModel() {        repository = new UserRepository();        users = repository.getUsers();    }        public LiveData<List<User>> getUsers() {


# Page 29

        return users;    }}
```9. Validate Models
```javapublic class User {    @SerializedName("id")    private int id;        @SerializedName("name")    private String name;        @SerializedName("email")    private String email;        // Validation    public boolean isValid() {        return name != null && !name.isEmpty() &&               email != null && email.contains("@");    }}
```10. Use Appropriate HTTP Methods
```java// 
✅
 GOOD - Correct HTTP methods@GET("users")        // Get data@POST("users")       // Create data@PUT("users/{id}")   // Update entire resource@PATCH("users/{id}") // Update partial resource@DELETE("users/{id}") // Delete data// 
❌
 BAD - Using GET for everything@GET("createUser")@GET("updateUser")@GET("deleteUser")
```


# Page 30

SummaryCore Concepts Mastered1. **What is Retrofit? **Type-safe HTTP clientBuilt on OkHttpTurns API into Java interface2. **Setup **Add dependenciesCreate modelsDefine API interfaceBuild Retrofit instance3. **Making Requests **GET, POST, PUT, DELETEQuery parametersPath parametersHeadersForm dataFile uploads4. **Response Handling **Asynchronous callbacksSuccess and error handlingResponse parsing5. **Converters **Gson (default)Moshi (alternative)Custom configuration


# Page 31

6. **Advanced Features **InterceptorsAuthenticationToken refreshCustom error handlingRxJava integrationQuick Reference
**Basic Setup: **
```java// 1. Create interfacepublic interface ApiService {    @GET("users")    Call<List<User>> getUsers();}// 2. Build RetrofitRetrofit retrofit = new Retrofit.Builder()    .baseUrl("https://api.example.com/")    .addConverterFactory(GsonConverterFactory.create())    .build();// 3. Create serviceApiService service = retrofit.create(ApiService.class);// 4. Make requestservice.getUsers().enqueue(new Callback<List<User>>() {    @Override    public void onResponse(...) {        if (response.isSuccessful()) {            List<User> users = response.body();        }    }        @Override    public void onFailure(...) {        // Handle error    }});
```


# Page 32

Common AnnotationsAnnotationPurposeExample@GETHTTP GET `@GET("users") `@POSTHTTP POST `@POST("users") `@PUTHTTP PUT `@PUT("users/{id}") `@DELETEHTTP DELETE `@DELETE("users/{id}") `@PathURL path param `@Path("id") int id `@QueryURL query param `@Query("page") int page `@BodyRequest body `@Body User user `@HeaderRequest header `@Header("Auth") String token `@FieldForm field `@Field("name") String name `@PartMultipart data `@Part MultipartBody.Part file `Common Mistakes1. 
❌
 Creating multiple Retrofit instances2. 
❌
 Not handling onFailure callback3. 
❌
 Using leading slash in @GET path4. 
❌
 Forgetting trailing slash in base URL5. 
❌
 Not checking response.isSuccessful()6. 
❌
 Blocking main thread with execute()7. 
❌
 Not canceling requests in onDestroy()Retrofit vs OkHttp ComparisonFeatureOkHttpRetrofit


# Page 33

LevelLow-levelHigh-levelBoilerplateHighLowType SafetyNoYesJSON ParsingManualAutomaticInterfaceNoYesBest ForCustom HTTPREST APIs
**When to use what: **
**Retrofit ** - REST APIs (95% of cases)
**OkHttp ** - Custom HTTP , non-REST APIs, special requirements
**End of Retrofit Section **