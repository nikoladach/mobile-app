# Android Networking with Volley


# Page 1

Android Networking with VolleyTable of Contents1. **Understanding Network Communication in Android **2. **Network Permissions and Security **3. **Android Network Stack Overview **4. **Introduction to Volley **5. **Setting Up Volley **6. **Request Types and Basic Usage **7. **Request Queue Management **8. **Parsing JSON Responses **9. **Image Loading with Volley **10. **Custom Requests **11. **Error Handling and Retry Policies **12. **Caching Strategies **13. **Network Security Configuration **14. **Performance Optimization **15. **Testing Network Code **16. **Summary **Understanding Network Communication in AndroidBefore diving into Volley, let's understand how network communication works in Android applications.
**Question to Consider: ** When you open an app and see data from the internet, what happens between your app and the remote server? What layers are involved?The Client-Server Model
```┌─────────────────┐                           ┌─────────────────┐│  Android App    │                           │   Web Server    │


# Page 2

│  (Client)       │                           │                 ││                 │                           │                 ││  ┌───────────┐  │                           │  ┌───────────┐  ││  │  UI Layer │  │                           │  │  Database │  ││  └─────┬─────┘  │                           │  └─────┬─────┘  ││        │        │                           │        │        ││  ┌─────▼─────┐  │     HTTP Request          │  ┌─────▼─────┐  ││  │ Network   │  ├───────────────────────────>  │  API      │  ││  │ Layer     │  │                           │  │  Endpoint │  ││  └─────┬─────┘  │                           │  └─────┬─────┘  ││        │        │     HTTP Response         │        │        ││        │        │  <───────────────────────────┘     │        ││  ┌─────▼─────┐  │                           │                 ││  │  Parse &  │  │                           │                 ││  │  Display  │  │                           │                 ││  └───────────┘  │                           │                 │└─────────────────┘                           └─────────────────┘
```HTTP FundamentalsHTTP (HyperText Transfer Protocol) is the foundation of data communication on the web.
**Common HTTP Methods: **
```┌──────────────┬────────────────────────────────────────────┐│   Method     │   Purpose                                  │├──────────────┼────────────────────────────────────────────┤│   GET        │   Retrieve data (read)                     ││   POST       │   Send data to create resource             ││   PUT        │   Update existing resource                 ││   DELETE     │   Remove resource                          ││   PATCH      │   Partial update of resource               │└──────────────┴────────────────────────────────────────────┘
```
**HTTP Request Structure: **
```GET /api/users/123 HTTP/1.1


# Page 3

Host: api.example.comAuthorization: Bearer token123Content-Type: application/jsonUser-Agent: MyAndroidApp/1.0[Request Body - for POST/PUT]
```
**HTTP Response Structure: **
```HTTP/1.1 200 OKContent-Type: application/jsonCache-Control: max-age=3600Content-Length: 256{  "id": 123,  "name": "John Doe",  "email": "john@example.com"}
```Why Network Operations Must Be Asynchronous
**Critical Concept: ** Network operations in Android MUST NOT run on the main (UI) thread.
```java// WRONG - This will crash with NetworkOnMainThreadExceptionpublic class BadNetworkingActivity extends AppCompatActivity {        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                // This will throw NetworkOnMainThreadException        try {            URL url = new URL("https://api.example.com/data");            HttpURLConnection connection = (HttpURLConnection) url.openConnection();


# Page 4

            InputStream inputStream = connection.getInputStream();            // ... read response        } catch (Exception e) {            e.printStackTrace();        }    }}
```
**Why? ** Network requests take time (hundreds of milliseconds to seconds):User sees frozen UI (bad UX)Android throws NetworkOnMainThreadException on API 11+App appears unresponsive (ANR - Application Not Responding)
**Think About: ** If the main thread is blocked for 5 seconds waiting for a server response, what happens to button clicks, scrolling, and animations?Network Permissions and SecurityDeclaring Internet PermissionNetwork access requires explicit permission in AndroidManifest.xml:
```xml<?xml version="1.0" encoding="utf-8"?><manifest xmlns:android="http://schemas.android.com/apk/res/android"    package="com.example.myapp">        <!-- Required for all network operations -->    <uses-permission android:name="android.permission.INTERNET" />        <!-- Optional - check network state -->    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />        <application        android:usesCleartextTraffic="false"        ...>


# Page 5

        ...    </application></manifest>
```
**Important Notes: **INTERNET permission is not a "dangerous" permission (no runtime request needed)Granted automatically at install timeAlways required for network operationsCleartext Traffic SecurityStarting from Android 9 (API 28), cleartext (HTTP) traffic is blocked by default.
```xml<!-- Allow cleartext for all domains (NOT RECOMMENDED for production) --><application    android:usesCleartextTraffic="true"    ...>
```
**Better Approach: ** Use Network Security Configuration for specific domains:
```xml<!-- res/xml/network_security_config.xml --><?xml version="1.0" encoding="utf-8"?><network-security-config>    <!-- Default: HTTPS only -->    <base-config cleartextTrafficPermitted="false" />        <!-- Allow HTTP for specific domains during development -->    <domain-config cleartextTrafficPermitted="true">        <domain includeSubdomains="true">localhost</domain>        <domain includeSubdomains="true">10.0.2.2</domain>    </domain-config></network-security-config>
```
```xml<!-- AndroidManifest.xml -->


# Page 6

<application    android:networkSecurityConfig="@xml/network_security_config"    ...>
```
**Discussion Point: ** Why does Android block HTTP by default? What security risks does HTTP pose compared to HTTPS?Checking Network Availability
```javapublic class NetworkUtil {        public static boolean isNetworkAvailable(Context context) {        ConnectivityManager connectivityManager =             (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);                if (connectivityManager != null) {            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {                Network network = connectivityManager.getActiveNetwork();                if (network == null) return false;                                NetworkCapabilities capabilities =                     connectivityManager.getNetworkCapabilities(network);                return capabilities != null &&                        (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));            } else {                NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();                return networkInfo != null && networkInfo.isConnected();            }        }        return false;    }        public static boolean isWifiConnected(Context context) {


# Page 7

        ConnectivityManager connectivityManager =             (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);                if (connectivityManager != null) {            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {                Network network = connectivityManager.getActiveNetwork();                NetworkCapabilities capabilities =                     connectivityManager.getNetworkCapabilities(network);                return capabilities != null &&                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);            } else {                NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();                return networkInfo != null &&                        networkInfo.getType() == ConnectivityManager.TYPE_WIFI &&                       networkInfo.isConnected();            }        }        return false;    }}// Usage in Activityif (NetworkUtil.isNetworkAvailable(this)) {    loadData();} else {    showNoConnectionMessage();}
```Android Network Stack OverviewEvolution of Android Networking
```┌─────────────────────────────────────────────────────────┐


# Page 8

│  Timeline of Android Networking Solutions               │├─────────────────────────────────────────────────────────┤│                                                          ││  HttpClient (Deprecated)                                ││  └─> Removed in API 23 (Android 6.0)                   ││                                                          ││  HttpURLConnection (Built-in)                           ││  └─> Low-level, verbose, error-prone                   ││                                                          ││  Volley (Google, 2013)                                  ││  └─> Request queue, caching, automatic threading       ││                                                          ││  OkHttp (Square)                                        ││  └─> Modern HTTP client, connection pooling            ││                                                          ││  Retrofit (Square)                                      ││  └─> Type-safe REST client built on OkHttp             ││                                                          │└─────────────────────────────────────────────────────────┘
```HttpURLConnection - The FoundationBefore using libraries, let's see the low-level approach:
```javapublic class HttpURLConnectionExample {        // GET request example    public String makeGetRequest(String urlString) throws IOException {        URL url = new URL(urlString);        HttpURLConnection connection = null;                try {            connection = (HttpURLConnection) url.openConnection();            connection.setRequestMethod("GET");            connection.setConnectTimeout(5000);            connection.setReadTimeout(5000);                        // Add headers            connection.setRequestProperty("User-Agent", "MyAndroidApp/1.0");            connection.setRequestProperty("Accept", "application/json");


# Page 9

                        int responseCode = connection.getResponseCode();                        if (responseCode == HttpURLConnection.HTTP_OK) {                InputStream inputStream = connection.getInputStream();                return readStream(inputStream);            } else {                throw new IOException("HTTP error code: " + responseCode);            }                    } finally {            if (connection != null) {                connection.disconnect();            }        }    }        // POST request example    public String makePostRequest(String urlString, String jsonBody) throws IOException {        URL url = new URL(urlString);        HttpURLConnection connection = null;                try {            connection = (HttpURLConnection) url.openConnection();            connection.setRequestMethod("POST");            connection.setRequestProperty("Content-Type", "application/json");            connection.setDoOutput(true);                        // Write request body            OutputStream outputStream = connection.getOutputStream();            outputStream.write(jsonBody.getBytes("UTF-8"));            outputStream.flush();            outputStream.close();                        int responseCode = connection.getResponseCode();                        if (responseCode == HttpURLConnection.HTTP_OK ||                 responseCode == HttpURLConnection.HTTP_CREATED) {                InputStream inputStream = connection.getInputStream();                return readStream(inputStream);            } else {                throw new IOException("HTTP error code: " + responseCode);


# Page 10

            }                    } finally {            if (connection != null) {                connection.disconnect();            }        }    }        private String readStream(InputStream inputStream) throws IOException {        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));        StringBuilder result = new StringBuilder();        String line;                while ((line = reader.readLine()) != null) {            result.append(line);        }                reader.close();        return result.toString();    }}
```
**Problems with HttpURLConnection: **Verbose and boilerplate-heavyManual thread management requiredNo built-in cachingError handling is complexNo request prioritizationMust manually handle cancellationThis is where Volley comes in.Introduction to Volley


# Page 11

What is Volley?Volley is an HTTP library developed by Google that makes networking for Android apps easier and faster.
**Official Description: ** Volley is an HTTP library that makes networking for Android apps easier and most importantly, faster.Key Features
```┌─────────────────────────────────────────────────────────┐│  Volley Features                                        │├─────────────────────────────────────────────────────────┤│                                                          ││  Automatic Request Scheduling                           ││  └─> Manages request queue automatically                ││                                                          ││  Multiple Concurrent Connections                        ││  └─> Optimizes network bandwidth usage                  ││                                                          ││  Transparent Disk and Memory Caching                    ││  └─> Built-in response caching                          ││                                                          ││  Request Prioritization                                 ││  └─> High/normal/low priority requests                  ││                                                          ││  Cancellation API                                       ││  └─> Cancel single requests or entire queue             ││                                                          ││  Request Retry and Backoff                             ││  └─> Configurable retry policies                        ││                                                          ││  Strong Ordering                                        ││  └─> Sequential execution when needed                   ││                                                          ││  Debugging and Tracing Tools                           ││  └─> Built-in logging and debugging                     ││                                                          │└─────────────────────────────────────────────────────────┘
```


# Page 12

Volley Architecture
```┌──────────────────────────────────────────────────────────┐│                    Your Android App                      ││                                                          ││  ┌────────────┐  ┌────────────┐  ┌────────────┐        ││  │  Activity  │  │  Fragment  │  │  Service   │        ││  └──────┬─────┘  └──────┬─────┘  └──────┬─────┘        ││         │                │                │              ││         └────────────────┴────────────────┘              ││                          │                               ││                  ┌───────▼────────┐                      ││                  │ RequestQueue   │                      ││                  │  (Singleton)   │                      ││                  └───────┬────────┘                      ││                          │                               ││         ┌────────────────┼────────────────┐              ││         │                │                │              ││    ┌────▼─────┐   ┌─────▼──────┐   ┌────▼─────┐       ││    │  Cache   │   │  Network   │   │ Delivery │       ││    │ Dispatch │   │  Dispatch  │   │ Thread   │       ││    │  Thread  │   │   Thread   │   │          │       ││    └────┬─────┘   └─────┬──────┘   └────▲─────┘       ││         │               │                │              ││    ┌────▼─────┐   ┌─────▼──────┐        │              ││    │   Disk   │   │   HTTP     │────────┘              ││    │  Cache   │   │   Client   │                       ││    └──────────┘   └────────────┘                       ││                          │                               │└──────────────────────────┼───────────────────────────────┘                           │                    ┌──────▼───────┐                    │    Server    │                    └──────────────┘
```
**How it Works: **1. Request added to RequestQueue2. Cache dispatcher checks disk cache first


# Page 13

3. If not cached, network dispatcher fetches from server4. Response cached and delivered to main thread5. Callback executed on main thread (safe for UI updates)When to Use Volley
**Good Use Cases: **RESTful API calls returning JSON/XMLFrequent small to moderate requestsImage loading (though Glide/Picasso are better)Apps needing automatic request management
**Not Ideal For: **Large file downloads/uploads (use DownloadManager)Streaming operationsWebSocket connectionsComplex request customization (use Retrofit/OkHttp)
**Reflection: ** Compare making 10 API calls with HttpURLConnection vs Volley. What manual work does Volley handle for you?Setting Up VolleyAdding Dependency
```gradle// app/build.gradledependencies {    implementation 'com.android.volley:volley:1.2.1'}
```Creating RequestQueue Singleton


# Page 14

Best practice: Create a singleton to manage the RequestQueue.
```javapublic class VolleySingleton {        private static VolleySingleton instance;    private RequestQueue requestQueue;    private ImageLoader imageLoader;    private static Context context;        private VolleySingleton(Context ctx) {        context = ctx.getApplicationContext();        requestQueue = getRequestQueue();                imageLoader = new ImageLoader(requestQueue,            new ImageLoader.ImageCache() {                private final LruCache<String, Bitmap> cache =                     new LruCache<>(20);                                @Override                public Bitmap getBitmap(String url) {                    return cache.get(url);                }                                @Override                public void putBitmap(String url, Bitmap bitmap) {                    cache.put(url, bitmap);                }            });    }        public static synchronized VolleySingleton getInstance(Context context) {        if (instance == null) {            instance = new VolleySingleton(context);        }        return instance;    }        public RequestQueue getRequestQueue() {        if (requestQueue == null) {            // Use application context to prevent memory leaks            requestQueue = Volley.newRequestQueue(context.getApplicationContext());


# Page 15

        }        return requestQueue;    }        public <T> void addToRequestQueue(Request<T> req, String tag) {        req.setTag(tag);        getRequestQueue().add(req);    }        public <T> void addToRequestQueue(Request<T> req) {        getRequestQueue().add(req);    }        public void cancelPendingRequests(String tag) {        if (requestQueue != null) {            requestQueue.cancelAll(tag);        }    }        public ImageLoader getImageLoader() {        return imageLoader;    }}
```Alternative: Application Class Setup
```javapublic class MyApplication extends Application {        private RequestQueue requestQueue;    private static MyApplication instance;        @Override    public void onCreate() {        super.onCreate();        instance = this;    }        public static synchronized MyApplication getInstance() {        return instance;    }


# Page 16

        public RequestQueue getRequestQueue() {        if (requestQueue == null) {            requestQueue = Volley.newRequestQueue(getApplicationContext());        }        return requestQueue;    }        public <T> void addToRequestQueue(Request<T> request, String tag) {        request.setTag(tag);        getRequestQueue().add(request);    }        public void cancelPendingRequests(String tag) {        if (requestQueue != null) {            requestQueue.cancelAll(tag);        }    }}
```
```xml<!-- AndroidManifest.xml --><application    android:name=".MyApplication"    ...>
```
**Important: ** Always use Application context, not Activity context, to avoid memory leaks.Request Types and Basic UsageStringRequest - Simple Text Responses
```javapublic class StringRequestExample extends AppCompatActivity {        private TextView resultText;


# Page 17

    private static final String TAG = "StringRequest";        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                resultText = findViewById(R.id.resultText);        Button fetchButton = findViewById(R.id.fetchButton);                fetchButton.setOnClickListener(v -> makeStringRequest());    }        private void makeStringRequest() {        String url = "https://api.example.com/text";                // Show loading        resultText.setText("Loading...");                StringRequest stringRequest = new StringRequest(            Request.Method.GET,            url,            new Response.Listener<String>() {                @Override                public void onResponse(String response) {                    // Success - response is String                    resultText.setText(response);                    Log.d(TAG, "Response: " + response);                }            },            new Response.ErrorListener() {                @Override                public void onErrorResponse(VolleyError error) {                    // Error occurred                    resultText.setText("Error: " + error.getMessage());                    Log.e(TAG, "Error: " + error.toString());                }            }        );                // Add request to queue        VolleySingleton.getInstance(this).addToRequestQueue(stringRequest, TAG);


# Page 18

    }        @Override    protected void onStop() {        super.onStop();        // Cancel pending requests when activity stops        VolleySingleton.getInstance(this).cancelPendingRequests(TAG);    }}
```POST Request with Parameters
```javaprivate void makePostRequest() {    String url = "https://api.example.com/login";        StringRequest postRequest = new StringRequest(        Request.Method.POST,        url,        response -> {            // Handle success            Log.d(TAG, "Response: " + response);            handleLoginSuccess(response);        },        error -> {            // Handle error            Log.e(TAG, "Error: " + error.toString());            handleLoginError(error);        }    ) {        @Override        protected Map<String, String> getParams() {            // POST parameters            Map<String, String> params = new HashMap<>();            params.put("username", "john@example.com");            params.put("password", "secret123");            return params;        }                @Override        public Map<String, String> getHeaders() throws AuthFailureError {


# Page 19

            // Custom headers            Map<String, String> headers = new HashMap<>();            headers.put("Content-Type", "application/x-www-form-urlencoded");            headers.put("User-Agent", "MyAndroidApp/1.0");            return headers;        }    };        VolleySingleton.getInstance(this).addToRequestQueue(postRequest);}
```JsonObjectRequest - JSON Object Response
```javapublic class JsonObjectRequestExample extends AppCompatActivity {        private void fetchUserProfile(int userId) {        String url = "https://api.example.com/users/" + userId;                JsonObjectRequest jsonRequest = new JsonObjectRequest(            Request.Method.GET,            url,            null, // JSON body for POST (null for GET)            new Response.Listener<JSONObject>() {                @Override                public void onResponse(JSONObject response) {                    try {                        // Parse JSON response                        String name = response.getString("name");                        String email = response.getString("email");                        int age = response.getInt("age");                                                // Update UI                        displayUserInfo(name, email, age);                                            } catch (JSONException e) {                        e.printStackTrace();                    }                }            },            new Response.ErrorListener() {


# Page 20

                @Override                public void onErrorResponse(VolleyError error) {                    handleError(error);                }            }        );                VolleySingleton.getInstance(this).addToRequestQueue(jsonRequest);    }        // POST with JSON body    private void createUser(String name, String email) {        String url = "https://api.example.com/users";                try {            // Create JSON body            JSONObject jsonBody = new JSONObject();            jsonBody.put("name", name);            jsonBody.put("email", email);            jsonBody.put("age", 25);                        JsonObjectRequest postRequest = new JsonObjectRequest(                Request.Method.POST,                url,                jsonBody,                response -> {                    try {                        int userId = response.getInt("id");                        Toast.makeText(this, "User created: " + userId,                             Toast.LENGTH_SHORT).show();                    } catch (JSONException e) {                        e.printStackTrace();                    }                },                error -> {                    Toast.makeText(this, "Error creating user",                         Toast.LENGTH_SHORT).show();                }            );                        VolleySingleton.getInstance(this).addToRequestQueue(postRequest);                    } catch (JSONException e) {


# Page 21

            e.printStackTrace();        }    }}
```JsonArrayRequest - JSON Array Response
```javaprivate void fetchUserList() {    String url = "https://api.example.com/users";        JsonArrayRequest arrayRequest = new JsonArrayRequest(        Request.Method.GET,        url,        null,        new Response.Listener<JSONArray>() {            @Override            public void onResponse(JSONArray response) {                List<User> users = new ArrayList<>();                                try {                    for (int i = 0; i < response.length(); i++) {                        JSONObject userJson = response.getJSONObject(i);                                                User user = new User(                            userJson.getInt("id"),                            userJson.getString("name"),                            userJson.getString("email")                        );                                                users.add(user);                    }                                        // Update RecyclerView                    updateUserList(users);                                    } catch (JSONException e) {                    e.printStackTrace();                }            }        },


# Page 22

        new Response.ErrorListener() {            @Override            public void onErrorResponse(VolleyError error) {                handleError(error);            }        }    );        VolleySingleton.getInstance(this).addToRequestQueue(arrayRequest);}
```Request with Authentication
```javaprivate void makeAuthenticatedRequest() {    String url = "https://api.example.com/protected/data";    final String authToken = "Bearer your_auth_token_here";        JsonObjectRequest request = new JsonObjectRequest(        Request.Method.GET,        url,        null,        response -> {            // Handle response        },        error -> {            // Handle error        }    ) {        @Override        public Map<String, String> getHeaders() throws AuthFailureError {            Map<String, String> headers = new HashMap<>();            headers.put("Authorization", authToken);            headers.put("Content-Type", "application/json");            return headers;        }    };        VolleySingleton.getInstance(this).addToRequestQueue(request);}
```


# Page 23

**Exercise: ** Create a weather app that fetches current weather from a public API using JsonObjectRequest. Display temperature, conditions, and city name.Request Queue ManagementUnderstanding Request Priority
```javapublic enum Priority {    LOW,    NORMAL,    HIGH,    IMMEDIATE}
```
```java// Custom priority requestJsonObjectRequest request = new JsonObjectRequest(...) {    @Override    public Priority getPriority() {        return Priority.HIGH; // This request goes first    }};
```Request Tagging and Cancellation
```javapublic class RequestTaggingExample extends AppCompatActivity {        private static final String TAG_USER_REQUESTS = "user_requests";    private static final String TAG_SEARCH_REQUESTS = "search_requests";        @Override    protected void onCreate(Bundle savedInstanceState) {


# Page 24

        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                // Make multiple requests with same tag        for (int i = 1; i <= 5; i++) {            fetchUser(i);        }    }        private void fetchUser(int userId) {        String url = "https://api.example.com/users/" + userId;                JsonObjectRequest request = new JsonObjectRequest(            Request.Method.GET,            url,            null,            response -> { /* handle response */ },            error -> { /* handle error */ }        );                // Add request with tag        VolleySingleton.getInstance(this)            .addToRequestQueue(request, TAG_USER_REQUESTS);    }        @Override    protected void onStop() {        super.onStop();                // Cancel all requests with this tag        VolleySingleton.getInstance(this)            .cancelPendingRequests(TAG_USER_REQUESTS);    }        private void cancelSearchRequests() {        // Cancel only search requests        VolleySingleton.getInstance(this)            .cancelPendingRequests(TAG_SEARCH_REQUESTS);    }}
```


# Page 25

Request Filtering with RequestFilter
```java// Cancel requests matching a conditionrequestQueue.cancelAll(new RequestQueue.RequestFilter() {    @Override    public boolean apply(Request<?> request) {        // Cancel all GET requests        return request.getMethod() == Request.Method.GET;    }});// Cancel requests to specific URLrequestQueue.cancelAll(request ->     request.getUrl().contains("/api/users/"));
```Sequence RequestsSometimes you need requests to execute in order:
```javapublic class SequenceRequestsExample {        private void loginAndFetchProfile(String email, String password) {        String loginUrl = "https://api.example.com/login";                // Step 1: Login        JSONObject loginBody = new JSONObject();        try {            loginBody.put("email", email);            loginBody.put("password", password);        } catch (JSONException e) {            e.printStackTrace();            return;        }                JsonObjectRequest loginRequest = new JsonObjectRequest(            Request.Method.POST,            loginUrl,            loginBody,


# Page 26

            response -> {                try {                    // Get auth token from login response                    String authToken = response.getString("token");                                        // Step 2: Fetch profile using auth token                    fetchUserProfile(authToken);                                    } catch (JSONException e) {                    e.printStackTrace();                }            },            error -> {                // Handle login error                Toast.makeText(context, "Login failed", Toast.LENGTH_SHORT).show();            }        );                VolleySingleton.getInstance(context).addToRequestQueue(loginRequest);    }        private void fetchUserProfile(String authToken) {        String profileUrl = "https://api.example.com/profile";                JsonObjectRequest profileRequest = new JsonObjectRequest(            Request.Method.GET,            profileUrl,            null,            response -> {                // Display profile                displayProfile(response);            },            error -> {                Toast.makeText(context, "Failed to load profile",                     Toast.LENGTH_SHORT).show();            }        ) {            @Override            public Map<String, String> getHeaders() {                Map<String, String> headers = new HashMap<>();                headers.put("Authorization", "Bearer " + authToken);                return headers;


# Page 27

            }        };                VolleySingleton.getInstance(context).addToRequestQueue(profileRequest);    }}
```
**Discussion Point: ** What happens if the login request succeeds but the profile request fails? How would you handle this scenario?Parsing JSON ResponsesManual JSON Parsing
```javaprivate void parseUserResponse(JSONObject response) {    try {        // Simple fields        int id = response.getInt("id");        String name = response.getString("name");        String email = response.getString("email");        boolean isActive = response.getBoolean("active");                // Optional fields        String phone = response.optString("phone", "Not available");                // Nested object        JSONObject address = response.getJSONObject("address");        String street = address.getString("street");        String city = address.getString("city");                // Array        JSONArray hobbies = response.getJSONArray("hobbies");        List<String> hobbyList = new ArrayList<>();        for (int i = 0; i < hobbies.length(); i++) {            hobbyList.add(hobbies.getString(i));


# Page 28

        }                // Create User object        User user = new User(id, name, email, isActive);        user.setPhone(phone);        user.setAddress(new Address(street, city));        user.setHobbies(hobbyList);                displayUser(user);            } catch (JSONException e) {        Log.e(TAG, "JSON parsing error", e);    }}
```Sample JSON Structure
```json{  "id": 123,  "name": "John Doe",  "email": "john@example.com",  "active": true,  "phone": "+1234567890",  "address": {    "street": "123 Main St",    "city": "New York",    "zip": "10001"  },  "hobbies": ["reading", "hiking", "photography"],  "metadata": {    "created_at": "2024-01-01T10:00:00Z",    "updated_at": "2024-01-15T14:30:00Z"  }}
```Using Gson for ParsingAdd Gson dependency:


# Page 29

```gradleimplementation 'com.google.code.gson:gson:2.10.1'
```Create model classes:
```javapublic class User {    private int id;    private String name;    private String email;    private boolean active;    private String phone;    private Address address;    private List<String> hobbies;    private Metadata metadata;        // Getters and setters    public int getId() { return id; }    public String getName() { return name; }    public String getEmail() { return email; }    // ... more getters/setters}public class Address {    private String street;    private String city;    private String zip;        // Getters and setters}public class Metadata {    @SerializedName("created_at")    private String createdAt;        @SerializedName("updated_at")    private String updatedAt;        // Getters and setters}
```


# Page 30

Use Gson in Volley:
```javaprivate void fetchUserWithGson(int userId) {    String url = "https://api.example.com/users/" + userId;        JsonObjectRequest request = new JsonObjectRequest(        Request.Method.GET,        url,        null,        response -> {            // Parse with Gson            Gson gson = new Gson();            User user = gson.fromJson(response.toString(), User.class);                        // Use the parsed object            displayUser(user);        },        error -> {            handleError(error);        }    );        VolleySingleton.getInstance(this).addToRequestQueue(request);}
```Parsing Array of Objects
```javaprivate void fetchUserListWithGson() {    String url = "https://api.example.com/users";        JsonArrayRequest request = new JsonArrayRequest(        Request.Method.GET,        url,        null,        response -> {            Gson gson = new Gson();            Type userListType = new TypeToken<List<User>>(){}.getType();            List<User> users = gson.fromJson(response.toString(), userListType);            


# Page 31

            // Update RecyclerView            adapter.setUsers(users);        },        error -> {            handleError(error);        }    );        VolleySingleton.getInstance(this).addToRequestQueue(request);}
```Image Loading with VolleyImageRequest - Basic Image Loading
```javapublic class ImageLoadingExample extends AppCompatActivity {        private ImageView imageView;        private void loadImage(String imageUrl) {        ImageRequest imageRequest = new ImageRequest(            imageUrl,            new Response.Listener<Bitmap>() {                @Override                public void onResponse(Bitmap bitmap) {                    // Image loaded successfully                    imageView.setImageBitmap(bitmap);                }            },            0, // Max width (0 = no max)            0, // Max height (0 = no max)            ImageView.ScaleType.CENTER_CROP,            Bitmap.Config.RGB_565, // Use less memory            new Response.ErrorListener() {                @Override                public void onErrorResponse(VolleyError error) {                    // Error loading image


# Page 32

                    imageView.setImageResource(R.drawable.placeholder_error);                }            }        );                VolleySingleton.getInstance(this).addToRequestQueue(imageRequest);    }        // Load with specific dimensions    private void loadThumbnail(String imageUrl) {        int maxWidth = 200;        int maxHeight = 200;                ImageRequest thumbnailRequest = new ImageRequest(            imageUrl,            bitmap -> imageView.setImageBitmap(bitmap),            maxWidth,            maxHeight,            ImageView.ScaleType.CENTER_CROP,            Bitmap.Config.RGB_565,            error -> imageView.setImageResource(R.drawable.placeholder_error)        );                VolleySingleton.getInstance(this).addToRequestQueue(thumbnailRequest);    }}
```NetworkImageView - Easier Image Loading
```xml<!-- In layout XML --><com.android.volley.toolbox.NetworkImageView    android:id="@+id/networkImageView"    android:layout_width="200dp"    android:layout_height="200dp"    android:scaleType="centerCrop" />
```
```javapublic class NetworkImageViewExample extends AppCompatActivity {    


# Page 33

    private NetworkImageView networkImageView;        @Override    protected void onCreate(Bundle savedInstanceState) {        super.onCreate(savedInstanceState);        setContentView(R.layout.activity_main);                networkImageView = findViewById(R.id.networkImageView);                String imageUrl = "https://example.com/image.jpg";                // Load image with one line        networkImageView.setImageUrl(            imageUrl,            VolleySingleton.getInstance(this).getImageLoader()        );                // Set default and error images        networkImageView.setDefaultImageResId(R.drawable.placeholder);        networkImageView.setErrorImageResId(R.drawable.error);    }}
```RecyclerView with Images
```javapublic class ImageAdapter extends RecyclerView.Adapter<ImageAdapter.ViewHolder> {        private List<ImageItem> items;    private ImageLoader imageLoader;        public ImageAdapter(List<ImageItem> items, ImageLoader imageLoader) {        this.items = items;        this.imageLoader = imageLoader;    }        @Override    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {        View view = LayoutInflater.from(parent.getContext())            .inflate(R.layout.item_image, parent, false);


# Page 34

        return new ViewHolder(view);    }        @Override    public void onBindViewHolder(ViewHolder holder, int position) {        ImageItem item = items.get(position);                holder.titleText.setText(item.getTitle());                // Load image using NetworkImageView        holder.imageView.setImageUrl(item.getImageUrl(), imageLoader);        holder.imageView.setDefaultImageResId(R.drawable.placeholder);        holder.imageView.setErrorImageResId(R.drawable.error);    }        @Override    public int getItemCount() {        return items.size();    }        static class ViewHolder extends RecyclerView.ViewHolder {        NetworkImageView imageView;        TextView titleText;                ViewHolder(View itemView) {            super(itemView);            imageView = itemView.findViewById(R.id.imageView);            titleText = itemView.findViewById(R.id.titleText);        }    }}
```
**Note: ** For production apps, consider using Glide or Picasso for image loading. They offer better features like:More efficient cachingBetter memory managementPlaceholder/error handlingTransformations (rounded corners, blur, etc.)GIF support


# Page 35

Custom RequestsCreating Custom Request Types
```javapublic class GsonRequest<T> extends Request<T> {        private final Gson gson = new Gson();    private final Class<T> clazz;    private final Map<String, String> headers;    private final Response.Listener<T> listener;        /**     * Make a GET request and return a parsed object from JSON.     */    public GsonRequest(String url, Class<T> clazz, Map<String, String> headers,                      Response.Listener<T> listener, Response.ErrorListener errorListener) {        super(Method.GET, url, errorListener);        this.clazz = clazz;        this.headers = headers;        this.listener = listener;    }        @Override    public Map<String, String> getHeaders() throws AuthFailureError {        return headers != null ? headers : super.getHeaders();    }        @Override    protected void deliverResponse(T response) {        listener.onResponse(response);    }        @Override    protected Response<T> parseNetworkResponse(NetworkResponse response) {        try {            String json = new String(


# Page 36

                response.data,                HttpHeaderParser.parseCharset(response.headers)            );                        T parsedResponse = gson.fromJson(json, clazz);                        return Response.success(                parsedResponse,                HttpHeaderParser.parseCacheHeaders(response)            );                    } catch (UnsupportedEncodingException e) {            return Response.error(new ParseError(e));        } catch (JsonSyntaxException e) {            return Response.error(new ParseError(e));        }    }}// Usagepublic void fetchUserWithCustomRequest(int userId) {    String url = "https://api.example.com/users/" + userId;        GsonRequest<User> request = new GsonRequest<>(        url,        User.class,        null, // headers        user -> {            // Automatically parsed User object            displayUser(user);        },        error -> {            handleError(error);        }    );        VolleySingleton.getInstance(this).addToRequestQueue(request);}
```Custom POST Request with JSON Body


# Page 37

```javapublic class GsonPostRequest<T> extends Request<T> {        private final Gson gson = new Gson();    private final Class<T> clazz;    private final Map<String, String> headers;    private final Response.Listener<T> listener;    private final Object requestBody;        public GsonPostRequest(String url, Object requestBody, Class<T> clazz,                          Map<String, String> headers,                          Response.Listener<T> listener,                          Response.ErrorListener errorListener) {        super(Method.POST, url, errorListener);        this.requestBody = requestBody;        this.clazz = clazz;        this.headers = headers;        this.listener = listener;    }        @Override    public Map<String, String> getHeaders() throws AuthFailureError {        return headers != null ? headers : super.getHeaders();    }        @Override    public byte[] getBody() {        String json = gson.toJson(requestBody);        return json.getBytes();    }        @Override    public String getBodyContentType() {        return "application/json; charset=utf-8";    }        @Override    protected void deliverResponse(T response) {        listener.onResponse(response);    }        @Override    protected Response<T> parseNetworkResponse(NetworkResponse response) {


# Page 38

        try {            String json = new String(                response.data,                HttpHeaderParser.parseCharset(response.headers)            );                        T parsedResponse = gson.fromJson(json, clazz);                        return Response.success(                parsedResponse,                HttpHeaderParser.parseCacheHeaders(response)            );                    } catch (UnsupportedEncodingException e) {            return Response.error(new ParseError(e));        } catch (JsonSyntaxException e) {            return Response.error(new ParseError(e));        }    }}// Usagepublic void createUser(User newUser) {    String url = "https://api.example.com/users";        Map<String, String> headers = new HashMap<>();    headers.put("Authorization", "Bearer " + authToken);        GsonPostRequest<User> request = new GsonPostRequest<>(        url,        newUser, // Request body - will be converted to JSON        User.class,        headers,        createdUser -> {            // Response automatically parsed to User object            Toast.makeText(this, "User created: " + createdUser.getId(),                Toast.LENGTH_SHORT).show();        },        error -> {            handleError(error);        }    );    


# Page 39

    VolleySingleton.getInstance(this).addToRequestQueue(request);}
```
**Exercise: ** Create a custom request class for XML responses that parses XML into Java objects.Error Handling and Retry PoliciesUnderstanding VolleyError Types
```javaprivate void handleVolleyError(VolleyError error) {    String message = "Unknown error occurred";        if (error instanceof NetworkError) {        message = "Network error - check your internet connection";    } else if (error instanceof ServerError) {        message = "Server error - please try again later";    } else if (error instanceof AuthFailureError) {        message = "Authentication failed - please login again";    } else if (error instanceof ParseError) {        message = "Data parsing error";    } else if (error instanceof NoConnectionError) {        message = "No internet connection";    } else if (error instanceof TimeoutError) {        message = "Request timed out - please try again";    }        // Get HTTP status code    if (error.networkResponse != null) {        int statusCode = error.networkResponse.statusCode;                switch (statusCode) {            case 400:                message = "Bad request";                break;            case 401:                message = "Unauthorized - please login";


# Page 40

                break;            case 403:                message = "Forbidden - access denied";                break;            case 404:                message = "Resource not found";                break;            case 500:                message = "Internal server error";                break;            case 503:                message = "Service unavailable";                break;        }                // Get error response body        try {            String errorBody = new String(error.networkResponse.data, "UTF-8");            Log.e(TAG, "Error body: " + errorBody);                        // Parse error JSON if available            JSONObject errorJson = new JSONObject(errorBody);            String errorMessage = errorJson.optString("message", message);            message = errorMessage;                    } catch (Exception e) {            e.printStackTrace();        }    }        Toast.makeText(this, message, Toast.LENGTH_LONG).show();    Log.e(TAG, "Volley Error: " + message, error);}
```Custom Retry Policy
```java// Default retry policy// - Timeout: 2.5 seconds// - Max retries: 1


# Page 41

// - Backoff multiplier: 1.0// Custom retry policyprivate void makeRequestWithRetry() {    String url = "https://api.example.com/data";        JsonObjectRequest request = new JsonObjectRequest(        Request.Method.GET,        url,        null,        response -> { /* handle response */ },        error -> { /* handle error */ }    );        // Set custom retry policy    request.setRetryPolicy(new DefaultRetryPolicy(        5000, // Timeout in milliseconds (5 seconds)        3, // Max retry attempts        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT // Backoff multiplier (1.0)    ));        VolleySingleton.getInstance(this).addToRequestQueue(request);}
```Exponential Backoff Retry
```java// Retry with exponential backoff// First retry: 5 seconds// Second retry: 10 seconds (5 * 2)// Third retry: 20 seconds (10 * 2)request.setRetryPolicy(new DefaultRetryPolicy(    5000, // Initial timeout    3, // Max retries    2.0f // Backoff multiplier (exponential)));
```Custom Retry Policy Implementation


# Page 42

```javapublic class CustomRetryPolicy implements RetryPolicy {        private int currentTimeout;    private int currentRetryCount;    private final int maxNumRetries;    private final float backoffMultiplier;        public CustomRetryPolicy(int initialTimeout, int maxRetries, float backoffMultiplier) {        this.currentTimeout = initialTimeout;        this.maxNumRetries = maxRetries;        this.backoffMultiplier = backoffMultiplier;        this.currentRetryCount = 0;    }        @Override    public int getCurrentTimeout() {        return currentTimeout;    }        @Override    public int getCurrentRetryCount() {        return currentRetryCount;    }        @Override    public void retry(VolleyError error) throws VolleyError {        currentRetryCount++;                if (currentRetryCount > maxNumRetries) {            throw error; // Max retries exceeded        }                // Only retry on network errors, not server errors        if (error instanceof ServerError || error instanceof AuthFailureError) {            throw error; // Don't retry these        }                // Increase timeout with backoff        currentTimeout += (int) (currentTimeout * backoffMultiplier);


# Page 43

                Log.d(TAG, "Retrying request. Attempt: " + currentRetryCount +                    ", Timeout: " + currentTimeout);    }}// Usagerequest.setRetryPolicy(new CustomRetryPolicy(3000, 5, 1.5f));
```Comprehensive Error Handling Example
```javapublic class RobustNetworkingExample extends AppCompatActivity {        private void fetchDataWithErrorHandling() {        if (!NetworkUtil.isNetworkAvailable(this)) {            showNoConnectionDialog();            return;        }                String url = "https://api.example.com/data";                JsonObjectRequest request = new JsonObjectRequest(            Request.Method.GET,            url,            null,            response -> {                hideLoading();                processData(response);            },            error -> {                hideLoading();                handleError(error);            }        );                // Set retry policy        request.setRetryPolicy(new DefaultRetryPolicy(            10000, // 10 seconds timeout            2, // 2 retries            1.5f // Backoff multiplier


# Page 44

        ));                showLoading();        VolleySingleton.getInstance(this).addToRequestQueue(request);    }        private void handleError(VolleyError error) {        String title = "Error";        String message = "An error occurred";        boolean shouldRetry = false;                if (error instanceof NetworkError || error instanceof NoConnectionError) {            title = "Connection Error";            message = "Please check your internet connection";            shouldRetry = true;        } else if (error instanceof TimeoutError) {            title = "Timeout";            message = "Request timed out. Please try again";            shouldRetry = true;        } else if (error instanceof ServerError) {            title = "Server Error";            message = "Server is experiencing issues. Please try again later";        } else if (error instanceof AuthFailureError) {            title = "Authentication Error";            message = "Please login again";            redirectToLogin();            return;        } else if (error instanceof ParseError) {            title = "Data Error";            message = "Error processing server response";        }                if (error.networkResponse != null) {            int statusCode = error.networkResponse.statusCode;                        if (statusCode == 404) {                message = "The requested resource was not found";                shouldRetry = false;            } else if (statusCode >= 500) {                message = "Server error. Please try again later";                shouldRetry = true;            }


# Page 45

        }                showErrorDialog(title, message, shouldRetry);    }        private void showErrorDialog(String title, String message, boolean showRetry) {        AlertDialog.Builder builder = new AlertDialog.Builder(this);        builder.setTitle(title);        builder.setMessage(message);                if (showRetry) {            builder.setPositiveButton("Retry", (dialog, which) -> {                fetchDataWithErrorHandling();            });            builder.setNegativeButton("Cancel", null);        } else {            builder.setPositiveButton("OK", null);        }                builder.show();    }        private void showNoConnectionDialog() {        new AlertDialog.Builder(this)            .setTitle("No Internet Connection")            .setMessage("Please check your internet connection and try again")            .setPositiveButton("Settings", (dialog, which) -> {                startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));            })            .setNegativeButton("Cancel", null)            .show();    }}
```
**Best Practices for Error Handling: **1. Always check network connectivity before making requests2. Provide meaningful error messages to users3. Use appropriate retry policies based on request type4. Log errors for debugging5. Handle different error types appropriately


# Page 46

6. Provide retry options when appropriate7. Don't retry on authentication or client errors (4xx)Caching StrategiesUnderstanding Volley's CacheVolley automatically caches HTTP responses based on standard HTTP cache headers.
**Cache Flow: **
```Request Made     │     ▼┌─────────────────┐│  Check Cache    │└────────┬────────┘         │    ┌────▼────┐    │ Found?  │    └────┬────┘         │    ┌────▼─────────────────┐    │                      │    Yes                   No    │                      │    ▼                      ▼┌─────────┐        ┌──────────────┐│ Return  │        │ Network Call ││ Cached  │        └──────┬───────┘└─────────┘               │                          ▼                  ┌───────────────┐                  │  Cache & Return│                  └───────────────┘
```


# Page 47

HTTP Cache Headers
```java// Server response with cache headersHTTP/1.1 200 OKCache-Control: max-age=3600  // Cache for 1 hourExpires: Wed, 21 Oct 2024 07:28:00 GMTETag: "abc123"Last-Modified: Wed, 20 Oct 2024 07:28:00 GMT
```Default Cache Behavior
```java// Volley uses HTTP cache headers automaticallyJsonObjectRequest request = new JsonObjectRequest(    Request.Method.GET,    url,    null,    response -> {        // If cached and not expired, this returns immediately        // from cache without network call    },    error -> { });// Request is cached based on server's Cache-Control headersVolleySingleton.getInstance(this).addToRequestQueue(request);
```Force Cache or Network
```java// Force cache - use cached data even if expiredrequest.setShouldCache(true);// Bypass cache - always fetch from networkrequest.setShouldCache(false);
```


# Page 48

Custom Cache Entry
```javapublic class CustomCacheRequest<T> extends JsonObjectRequest {        private static final long CACHE_DURATION = 60 * 60 * 1000; // 1 hour        public CustomCacheRequest(String url, Response.Listener<JSONObject> listener,                             Response.ErrorListener errorListener) {        super(Method.GET, url, null, listener, errorListener);    }        @Override    protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {        try {            String jsonString = new String(                response.data,                HttpHeaderParser.parseCharset(response.headers)            );                        JSONObject jsonResponse = new JSONObject(jsonString);                        // Create custom cache entry            Cache.Entry cacheEntry = new Cache.Entry();            cacheEntry.data = response.data;            cacheEntry.ttl = System.currentTimeMillis() + CACHE_DURATION;            cacheEntry.softTtl = cacheEntry.ttl;            cacheEntry.responseHeaders = response.headers;                        return Response.success(jsonResponse, cacheEntry);                    } catch (Exception e) {            return Response.error(new ParseError(e));        }    }}
```Clear Cache


# Page 49

```java// Clear all cacheRequestQueue requestQueue = VolleySingleton.getInstance(this).getRequestQueue();requestQueue.getCache().clear();// Remove specific cached entryString url = "https://api.example.com/data";requestQueue.getCache().remove(url);
```Cache with Fallback Strategy
```javapublic class CacheFirstRequest extends JsonObjectRequest {        private Response.Listener<JSONObject> listener;    private Context context;        public CacheFirstRequest(Context context, String url,                            Response.Listener<JSONObject> listener,                            Response.ErrorListener errorListener) {        super(Method.GET, url, null, listener, errorListener);        this.listener = listener;        this.context = context;    }        @Override    public void deliverResponse(JSONObject response) {        super.deliverResponse(response);                // Save to SharedPreferences as backup        saveToLocalStorage(response);    }        private void saveToLocalStorage(JSONObject data) {        SharedPreferences prefs = context.getSharedPreferences("cache", Context.MODE_PRIVATE);        prefs.edit().putString(getUrl(), data.toString()).apply();    }        public static JSONObject getFromLocalStorage(Context context, String url) 


# Page 50

{        SharedPreferences prefs = context.getSharedPreferences("cache", Context.MODE_PRIVATE);        String cachedData = prefs.getString(url, null);                if (cachedData != null) {            try {                return new JSONObject(cachedData);            } catch (JSONException e) {                e.printStackTrace();            }        }        return null;    }}// UsageString url = "https://api.example.com/data";// Try to load from local storage firstJSONObject cached = CacheFirstRequest.getFromLocalStorage(this, url);if (cached != null) {    displayData(cached);}// Make network request (will update cache)CacheFirstRequest request = new CacheFirstRequest(    this,    url,    response -> displayData(response),    error -> {         // On error, try to use cached data        JSONObject fallback = CacheFirstRequest.getFromLocalStorage(this, url);        if (fallback != null) {            displayData(fallback);            Toast.makeText(this, "Showing cached data", Toast.LENGTH_SHORT).show();        } else {            handleError(error);        }    });


# Page 51

VolleySingleton.getInstance(this).addToRequestQueue(request);
```
**Caching Best Practices: **1. Let server control cache with proper HTTP headers2. Use cache for data that doesn't change frequently3. Clear cache on logout or when data becomes stale4. Implement fallback to cached data on network errors5. Consider cache size limits for mobile devices6. Don't cache sensitive data (tokens, passwords)Network Security ConfigurationCertificate PinningPrevent man-in-the-middle attacks by pinning SSL certificates.
```xml<!-- res/xml/network_security_config.xml --><?xml version="1.0" encoding="utf-8"?><network-security-config>    <domain-config>        <domain includeSubdomains="true">api.example.com</domain>        <pin-set expiration="2025-12-31">            <!-- SHA-256 hash of certificate public key -->            <pin digest="SHA-256">7HIpactkIAq2Y49orFOOQKurWxmmSFZhBCoQYcRhJ3Y=</pin>            <!-- Backup pin -->            <pin digest="SHA-256">fwza0LRMXouZHRC8Ei+4PyuldPDcf3UKgO/04cDM1oM=</pin>        </pin-set>    </domain-config></network-security-config>
```


# Page 52

Trust Custom CA Certificates
```xml<!-- res/xml/network_security_config.xml --><?xml version="1.0" encoding="utf-8"?><network-security-config>    <domain-config>        <domain includeSubdomains="true">internal.example.com</domain>        <trust-anchors>            <!-- Trust custom certificate -->            <certificates src="@raw/my_ca"/>            <!-- Also trust system CAs -->            <certificates src="system"/>        </trust-anchors>    </domain-config></network-security-config>
```Debug Overrides
```xml<!-- res/xml/network_security_config.xml --><?xml version="1.0" encoding="utf-8"?><network-security-config>    <!-- Debug settings (automatically removed in release builds) -->    <debug-overrides>        <trust-anchors>            <!-- Trust user-installed certificates for debugging -->            <certificates src="user"/>        </trust-anchors>    </debug-overrides>        <!-- Production settings -->    <base-config cleartextTrafficPermitted="false">        <trust-anchors>            <certificates src="system"/>        </trust-anchors>    </base-config></network-security-config>
```
**Security Best Practices: **


# Page 53

1. Always use HTTPS in production2. Implement certificate pinning for critical APIs3. Use Network Security Configuration4. Validate SSL certificates5. Never disable SSL verification6. Keep certificates up to date7. Use separate configurations for debug/releasePerformance OptimizationRequest Batching
```javapublic class BatchRequestManager {        private List<JsonObjectRequest> batchedRequests = new ArrayList<>();    private Handler handler = new Handler();    private static final int BATCH_DELAY = 100; // milliseconds        public void addRequest(JsonObjectRequest request) {        batchedRequests.add(request);                // Remove existing callback        handler.removeCallbacks(executeBatch);                // Schedule batch execution        handler.postDelayed(executeBatch, BATCH_DELAY);    }        private Runnable executeBatch = new Runnable() {        @Override        public void run() {            RequestQueue queue = VolleySingleton.getInstance(context).getRequestQueue();                        // Add all batched requests            for (JsonObjectRequest request : batchedRequests) {                queue.add(request);


# Page 54

            }                        batchedRequests.clear();        }    };}
```Connection PoolingVolley automatically handles connection pooling through HttpURLConnection, but you can optimize:
```java// In VolleySingletonpublic RequestQueue getRequestQueue() {    if (requestQueue == null) {        // Custom HTTP stack for better connection pooling        HurlStack hurlStack = new HurlStack() {            @Override            protected HttpURLConnection createConnection(URL url) throws IOException {                HttpURLConnection connection = super.createConnection(url);                                // Optimize connection settings                connection.setConnectTimeout(5000);                connection.setReadTimeout(10000);                connection.setUseCaches(true);                connection.setInstanceFollowRedirects(true);                                return connection;            }        };                requestQueue = Volley.newRequestQueue(            context.getApplicationContext(),            hurlStack        );    }    return requestQueue;}
```


# Page 55

Request Prioritization
```java// High priority request (loads first)JsonObjectRequest urgentRequest = new JsonObjectRequest(...) {    @Override    public Priority getPriority() {        return Priority.IMMEDIATE;    }};// Normal priorityJsonObjectRequest normalRequest = new JsonObjectRequest(...) {    @Override    public Priority getPriority() {        return Priority.NORMAL;    }};// Low priority (background tasks)JsonObjectRequest backgroundRequest = new JsonObjectRequest(...) {    @Override    public Priority getPriority() {        return Priority.LOW;    }};
```Reduce JSON Parsing Overhead
```java// Use streaming for large JSONpublic class StreamingJsonRequest extends JsonObjectRequest {        @Override    protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {        try {            // Use streaming parser for large responses            InputStream inputStream = new ByteArrayInputStream(response.data);            JsonReader reader = new JsonReader(new InputStreamReader(inputStream, "UTF-8"));


# Page 56

                        // Parse only needed fields            JSONObject result = new JSONObject();            reader.beginObject();                        while (reader.hasNext()) {                String name = reader.nextName();                                // Only parse fields you need                if (name.equals("id") || name.equals("name")) {                    result.put(name, reader.nextString());                } else {                    reader.skipValue(); // Skip unwanted fields                }            }                        reader.endObject();            reader.close();                        return Response.success(result, HttpHeaderParser.parseCacheHeaders(response));                    } catch (Exception e) {            return Response.error(new ParseError(e));        }    }}
```Optimize Image Loading
```java// Reduce image quality for thumbnailsImageRequest thumbnailRequest = new ImageRequest(    imageUrl,    bitmap -> imageView.setImageBitmap(bitmap),    100, // Max width    100, // Max height    ImageView.ScaleType.CENTER_CROP,    Bitmap.Config.RGB_565, // Less memory than ARGB_8888    error -> { });


# Page 57

// Set lower priority for imagesthumbnailRequest.setPriority(Request.Priority.LOW);
```Memory Management
```java// Clear old requests periodicallypublic void cleanupOldRequests() {    RequestQueue queue = VolleySingleton.getInstance(this).getRequestQueue();        // Cancel all pending requests with specific tag    queue.cancelAll("old_tag");        // Clear cache if needed    if (isMemoryLow()) {        queue.getCache().clear();    }}// In Activity onDestroy@Overrideprotected void onDestroy() {    super.onDestroy();        // Cancel all requests from this activity    VolleySingleton.getInstance(this).cancelPendingRequests(TAG);}
```
**Performance Checklist: **Set appropriate timeoutsUse request prioritizationImplement proper cachingCancel requests when not neededBatch multiple requests when possibleUse efficient image loadingParse only needed JSON fieldsMonitor memory usage


# Page 58

Use connection poolingTesting Network CodeMock Responses for Testing
```javapublic class MockVolleyResponse {        public static JSONObject getMockUserResponse() throws JSONException {        JSONObject user = new JSONObject();        user.put("id", 123);        user.put("name", "Test User");        user.put("email", "test@example.com");        return user;    }        public static VolleyError getMockNetworkError() {        return new NoConnectionError();    }        public static VolleyError getMockServerError() {        NetworkResponse networkResponse = new NetworkResponse(            500,            null,            false,            0,            null        );        return new ServerError(networkResponse);    }}// Usage in tests@Testpublic void testHandleUserResponse() {    JSONObject mockResponse = MockVolleyResponse.getMockUserResponse();        // Test your parsing logic


# Page 59

    User user = parseUser(mockResponse);        assertEquals(123, user.getId());    assertEquals("Test User", user.getName());}
```Testing with Local Server
```java// Use local endpoint for testingpublic class ApiConfig {        private static final boolean IS_DEBUG = BuildConfig.DEBUG;        private static final String PRODUCTION_URL = "https://api.example.com";    private static final String DEVELOPMENT_URL = "http://10.0.2.2:8000"; // Android emulator        public static String getBaseUrl() {        return IS_DEBUG ? DEVELOPMENT_URL : PRODUCTION_URL;    }        public static String getUsersEndpoint() {        return getBaseUrl() + "/users";    }}// UsageString url = ApiConfig.getUsersEndpoint();
```Debug Logging
```javapublic class DebugVolleyRequest extends JsonObjectRequest {        private static final String TAG = "VolleyDebug";        public DebugVolleyRequest(String url, Response.Listener<JSONObject> listener,


# Page 60

                             Response.ErrorListener errorListener) {        super(Method.GET, url, null, listener, errorListener);    }        @Override    public Map<String, String> getHeaders() throws AuthFailureError {        Map<String, String> headers = super.getHeaders();                // Log request headers        Log.d(TAG, "Request URL: " + getUrl());        Log.d(TAG, "Request Headers: " + headers.toString());                return headers;    }        @Override    protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {        // Log response        Log.d(TAG, "Response Code: " + response.statusCode);        Log.d(TAG, "Response Headers: " + response.headers.toString());                try {            String responseData = new String(response.data, "UTF-8");            Log.d(TAG, "Response Body: " + responseData);        } catch (Exception e) {            e.printStackTrace();        }                return super.parseNetworkResponse(response);    }        @Override    public void deliverError(VolleyError error) {        // Log errors        Log.e(TAG, "Error occurred: " + error.toString());                if (error.networkResponse != null) {            Log.e(TAG, "Error Code: " + error.networkResponse.statusCode);            try {                String errorBody = new String(error.networkResponse.data, "UTF-8");                Log.e(TAG, "Error Body: " + errorBody);


# Page 61

            } catch (Exception e) {                e.printStackTrace();            }        }                super.deliverError(error);    }}
```Integration Testing
```java@Testpublic void testUserApiIntegration() {    final CountDownLatch latch = new CountDownLatch(1);    final AtomicReference<User> resultUser = new AtomicReference<>();        String url = "https://api.example.com/users/123";        JsonObjectRequest request = new JsonObjectRequest(        Request.Method.GET,        url,        null,        response -> {            Gson gson = new Gson();            User user = gson.fromJson(response.toString(), User.class);            resultUser.set(user);            latch.countDown();        },        error -> {            fail("Request failed: " + error.toString());            latch.countDown();        }    );        // Add request and wait for response    requestQueue.add(request);        try {        latch.await(10, TimeUnit.SECONDS);    } catch (InterruptedException e) {


# Page 62

        fail("Request timed out");    }        // Verify result    User user = resultUser.get();    assertNotNull(user);    assertEquals(123, user.getId());}
```
**Testing Best Practices: **1. Use mock responses for unit tests2. Test error handling scenarios3. Verify JSON parsing logic4. Test with local server for integration tests5. Add debug logging for development6. Test network timeout scenarios7. Verify cache behavior8. Test request cancellationSummaryKey Concepts Mastered
**1. Network Fundamentals **HTTP protocol and methods (GET, POST, PUT, DELETE)Client-server architectureAsynchronous networking requirementsNetwork permissions and security
**2. Volley Architecture **
```Request → RequestQueue → Cache/Network Dispatcher → Response
```Automatic threading and scheduling


# Page 63

Built-in caching mechanismRequest prioritizationCancellation support
**3. Request Types **
```java// String responsesStringRequest// JSON objectJsonObjectRequest// JSON arrayJsonArrayRequest// ImagesImageRequest, NetworkImageView// CustomGsonRequest<T>
```
**4. Best Practices **
```java// Singleton RequestQueueVolleySingleton.getInstance(context).addToRequestQueue(request);// Cancel on destroy@Overrideprotected void onDestroy() {    super.onDestroy();    VolleySingleton.getInstance(this).cancelPendingRequests(TAG);}// Handle errors properlyprivate void handleError(VolleyError error) {    // Check error type    // Display user-friendly message    // Log for debugging    // Provide retry option when appropriate}


# Page 64

// Use retry policiesrequest.setRetryPolicy(new DefaultRetryPolicy(    10000, // Timeout    2, // Max retries    1.5f // Backoff));// Implement cachingrequest.setShouldCache(true);
```Common Mistakes to Avoid
**1. Network on Main Thread **
```java// WRONG - Crashes with NetworkOnMainThreadExceptionURL url = new URL("http://api.example.com");HttpURLConnection conn = (HttpURLConnection) url.openConnection();// CORRECT - Use Volley or other async libraryVolleySingleton.getInstance(this).addToRequestQueue(request);
```
**2. Memory Leaks **
```java// WRONG - Activity reference in singletonpublic class BadSingleton {    private Activity activity; // LEAK!}// CORRECT - Use Application contextprivate Context context = appContext.getApplicationContext();
```
**3. Not Cancelling Requests **
```java// WRONG - Requests continue after activity destroyed// No cleanup// CORRECT


# Page 65

@Overrideprotected void onDestroy() {    super.onDestroy();    VolleySingleton.getInstance(this).cancelPendingRequests(TAG);}
```
**4. Poor Error Handling **
```java// WRONG - Generic error messageToast.makeText(this, "Error", Toast.LENGTH_SHORT).show();// CORRECT - Specific, actionable messagesif (error instanceof NetworkError) {    Toast.makeText(this, "Check your internet connection",         Toast.LENGTH_LONG).show();}
```
**5. Ignoring Security **
```java// WRONG - Allow all HTTP trafficandroid:usesCleartextTraffic="true"// CORRECT - HTTPS only, with exceptions for specific domainsUse Network Security Configuration
```Volley vs Other Libraries
```┌──────────────┬─────────────┬──────────────┬──────────────┐│   Feature    │   Volley    │   Retrofit   │   OkHttp     │├──────────────┼─────────────┼──────────────┼──────────────┤│ Easy Setup   │   Yes       │   Medium     │   Complex    ││ Type Safety  │   No        │   Yes        │   No         ││ Caching      │   Built-in  │   Via OkHttp │   Built-in   ││ Image Load   │   Basic     │   No         │   No         ││ Performance  │   Good      │   Excellent  │   Excellent  ││ Learning     │   Easy      │   Medium     │   Hard       ││ Best For     │ Simple APIs │ RESTful APIs │ Custom needs │


# Page 66

└──────────────┴─────────────┴──────────────┴──────────────┘
```
**When to use Volley: **Simple REST API callsSmall to medium-sized projectsJSON/XML responsesQuick prototyping
**When to consider alternatives: **Large scale applications (Retrofit)Complex API structures (Retrofit)File uploads/downloads (OkHttp)WebSocket support (OkHttp)Practice Projects
**1. Weather App **Fetch weather from public APIDisplay current conditions5-day forecastHandle offline mode with cached dataPull-to-refresh
**2. News Reader **Load articles from news APIImage loading in RecyclerViewCategories with different endpointsSearch functionalityShare articles
**3. User Management System **Login/RegisterCRUD operations for usersProfile with image uploadAuthentication tokensError handling and validation


# Page 67

**4. E-commerce Product Catalog **Product listing with paginationSearch and filterProduct detailsAdd to cartCheckout processSelf-Check QuestionsBefore moving forward, can you answer:1. Why must network operations be asynchronous in Android?2. What are the main components of Volley architecture?3. How does Volley's caching mechanism work?4. When would you use StringRequest vs JsonObjectRequest?5. How do you handle authentication in Volley requests?6. What's the purpose of retry policies?7. How do you cancel pending requests?8. What are the different types of VolleyError?9. How would you implement request prioritization?10. When should you clear the cache?Next Steps
**Advanced Topics to Explore: **Retrofit for type-safe REST clientOkHttp for advanced networkingKotlin Coroutines for modern asyncRoom database for offline storageWorkManager for background tasksGraphQL with Apollo AndroidgRPC for efficient communication
**Modern Alternatives: **
```kotlin


# Page 68

// Kotlin Coroutines + Retrofitsuspend fun getUser(id: Int): User {    return api.getUser(id)}// In ViewModelviewModelScope.launch {    try {        val user = repository.getUser(123)        _userLiveData.value = user    } catch (e: Exception) {        _errorLiveData.value = e.message    }}
```End of Android Networking with Volley
**Remember: ** Networking is about more than just making HTTP calls. Consider:User experience (loading states, error messages)Security (HTTPS, certificate pinning)Performance (caching, batching, prioritization)Reliability (retry policies, offline support)Maintainability (clean code, proper architecture)Start with Volley to learn networking fundamentals, then explore modern alternatives as your needs grow.Happy Networking!