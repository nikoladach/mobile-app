# OkHttp - Advanced HTTP Client with Caching


# Page 1

OkHttp - Advanced HTTP Client with CachingTable of Contents1. [Understanding HTTP Networking ]()2. [OkHttp Fundamentals ]()3. [Making HTTP Requests ]()4. [Response Handling ]()5. [HTTP Caching Deep Dive ]()6. [Cache Strategies ]()7. [Interceptors ]()8. [Connection Management ]()9. [Error Handling ]()10. [Best Practices ]()11. [Summary ]()Understanding HTTP NetworkingThe Network Problem
**Scenario: ** You're building a news app that fetches articles from a server.
**Questions to consider: **1. What if the user has no internet connection?2. What if the same article is requested multiple times?3. What if the network is slow?4. How do you avoid wasting the user's data plan?<details><summary>Think about the challenges...</summary>


# Page 2

**Challenges: **
**Network unavailability ** - App should work offline when possible
**Redundant requests ** - Fetching the same data repeatedly wastes bandwidth
**Slow networks ** - Need to show cached data while loading
**Data usage ** - Every byte costs users money on mobile
**Server load ** - Too many requests burden the server
**Solution: HTTP Caching **Store responses locallyReuse cached data when appropriateValidate stale data with serverWork offline with cached content
**This is what OkHttp's caching system provides! **</details>HTTP Request/Response Cycle
```Your App    ↓ (1. Request)OkHttp Client    ↓ (2. Check cache?)Cache    ↓ (3. If not cached)Network    ↓ (4. Server response)OkHttp Client    ↓ (5. Store in cache)Cache    ↓ (6. Return response)Your App
```OkHttp Fundamentals


# Page 3

Why OkHttp?
**Built into Android: ** Android's `HttpURLConnection ` uses OkHttp internally!
**Key Features: **
✅
 Automatic response caching
✅
 Connection pooling (reuse connections)
✅
 GZIP compression (automatic)
✅
 HTTP/2 and HTTP/3 support
✅
 Interceptors for customization
✅
 Synchronous and asynchronous APIsSetting Up OkHttp
**build.gradle: **
```gradledependencies {    implementation 'com.squareup.okhttp3:okhttp:4.12.0'    implementation 'com.squareup.okhttp3:logging-interceptor:4.12.0'}
```
**Manifest permission: **
```xml<uses-permission android:name="android.permission.INTERNET" /><uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```Creating OkHttpClient
**Basic client: **
```javaOkHttpClient client = new OkHttpClient();
```
**Configured client: **
```javaOkHttpClient client = new OkHttpClient.Builder()


# Page 4

    .connectTimeout(10, TimeUnit.SECONDS)    .readTimeout(30, TimeUnit.SECONDS)    .writeTimeout(15, TimeUnit.SECONDS)    .build();
```
**Important: ** Create ONE client instance and reuse it!
```java// 
✅
 GOOD - Singleton patternpublic class NetworkClient {    private static OkHttpClient client;        public static OkHttpClient getClient() {        if (client == null) {            client = new OkHttpClient.Builder()                .connectTimeout(10, TimeUnit.SECONDS)                .readTimeout(30, TimeUnit.SECONDS)                .build();        }        return client;    }}// 
❌
 BAD - Creating multiple instancespublic void makeRequest() {    OkHttpClient client = new OkHttpClient(); // Expensive!}
```Making HTTP RequestsGET Requests - Asynchronous (Recommended)
```javapublic class NewsRepository {    private OkHttpClient client = NetworkClient.getClient();    


# Page 5

    public void fetchArticles(final ArticleCallback callback) {        Request request = new Request.Builder()            .url("https://api.example.com/articles")            .build();                client.newCall(request).enqueue(new Callback() {            @Override            public void onFailure(@NonNull Call call, @NonNull IOException e) {                // Network error                callback.onError("Network error: " + e.getMessage());            }                        @Override            public void onResponse(@NonNull Call call, @NonNull Response response)                     throws IOException {                if (response.isSuccessful()) {                    String jsonData = response.body().string();                    callback.onSuccess(jsonData);                } else {                    callback.onError("HTTP error: " + response.code());                }                response.close();            }        });    }        public interface ArticleCallback {        void onSuccess(String data);        void onError(String error);    }}
```GET Requests with URL Parameters
```javapublic void searchArticles(String query, int page, ArticleCallback callback) {    HttpUrl url = HttpUrl.parse("https://api.example.com/articles/search")        .newBuilder()        .addQueryParameter("q", query)


# Page 6

        .addQueryParameter("page", String.valueOf(page))        .addQueryParameter("limit", "20")        .build();        Request request = new Request.Builder()        .url(url)        .build();        client.newCall(request).enqueue(new Callback() {        @Override        public void onFailure(@NonNull Call call, @NonNull IOException e) {            callback.onError(e.getMessage());        }                @Override        public void onResponse(@NonNull Call call, @NonNull Response response)                 throws IOException {            if (response.isSuccessful()) {                callback.onSuccess(response.body().string());            }            response.close();        }    });}// Result URL: https://api.example.com/articles/search?q=android&page=1&limit=20
```POST Requests with JSON
```javapublic void createArticle(String title, String content, ArticleCallback callback) {    // Create JSON    JSONObject json = new JSONObject();    try {        json.put("title", title);        json.put("content", content);        json.put("author", "John Doe");    } catch (JSONException e) {        callback.onError("JSON error");


# Page 7

        return;    }        // Create request body    RequestBody body = RequestBody.create(        json.toString(),        MediaType.parse("application/json; charset=utf-8")    );        Request request = new Request.Builder()        .url("https://api.example.com/articles")        .post(body)        .build();        client.newCall(request).enqueue(new Callback() {        @Override        public void onFailure(@NonNull Call call, @NonNull IOException e) {            callback.onError(e.getMessage());        }                @Override        public void onResponse(@NonNull Call call, @NonNull Response response)                 throws IOException {            if (response.isSuccessful()) {                callback.onSuccess(response.body().string());            } else {                callback.onError("Error: " + response.code());            }            response.close();        }    });}
```POST with Form Data
```javapublic void submitForm(String name, String email) {    RequestBody formBody = new FormBody.Builder()        .add("name", name)        .add("email", email)        .add("newsletter", "true")


# Page 8

        .build();        Request request = new Request.Builder()        .url("https://api.example.com/subscribe")        .post(formBody)        .build();        client.newCall(request).enqueue(callback);}
```File Upload with Multipart
```javapublic void uploadImage(File imageFile, UploadCallback callback) {    RequestBody requestBody = new MultipartBody.Builder()        .setType(MultipartBody.FORM)        .addFormDataPart("title", "Profile Picture")        .addFormDataPart("description", "My new profile photo")        .addFormDataPart("image", imageFile.getName(),            RequestBody.create(imageFile, MediaType.parse("image/jpeg")))        .build();        Request request = new Request.Builder()        .url("https://api.example.com/upload")        .post(requestBody)        .build();        client.newCall(request).enqueue(new Callback() {        @Override        public void onFailure(@NonNull Call call, @NonNull IOException e) {            callback.onUploadFailed(e.getMessage());        }                @Override        public void onResponse(@NonNull Call call, @NonNull Response response)                 throws IOException {            if (response.isSuccessful()) {                String responseBody = response.body().string();                callback.onUploadSuccess(responseBody);            } else {                callback.onUploadFailed("Upload failed: " + response.code());


# Page 9

            }            response.close();        }    });}
```Adding Headers
```javaRequest request = new Request.Builder()    .url("https://api.example.com/articles")    .addHeader("Authorization", "Bearer " + authToken)    .addHeader("Accept", "application/json")    .addHeader("User-Agent", "MyApp/1.0 Android")    .addHeader("X-Device-Id", deviceId)    .build();
```Response HandlingReading Response Body
```java@Overridepublic void onResponse(@NonNull Call call, @NonNull Response response)         throws IOException {        // Check success    if (!response.isSuccessful()) {        throw new IOException("Unexpected code " + response);    }        // Get status code    int statusCode = response.code();        // Get headers    String contentType = response.header("Content-Type");


# Page 10

    String cacheControl = response.header("Cache-Control");        // Read body as string (can only read once!)    String responseBody = response.body().string();        // Parse JSON    try {        JSONObject json = new JSONObject(responseBody);        String title = json.getString("title");        int id = json.getInt("id");    } catch (JSONException e) {        e.printStackTrace();    }        // Always close    response.close();}
```
**Important: ** Response body can only be read once!
```java// 
❌
 WRONG - Will crashString body1 = response.body().string();String body2 = response.body().string();  // IllegalStateException!// 
✅
 RIGHT - Store in variableString body = response.body().string();processData(body);logData(body);
```Handling Response Codes
```java@Overridepublic void onResponse(@NonNull Call call, @NonNull Response response)         throws IOException {        switch (response.code()) {        case 200:  // OK


# Page 11

            String data = response.body().string();            handleSuccess(data);            break;                    case 201:  // Created            handleCreated();            break;                    case 304:  // Not Modified (from cache)            handleCachedResponse();            break;                    case 400:  // Bad Request            handleBadRequest();            break;                    case 401:  // Unauthorized            handleUnauthorized();            refreshToken();            break;                    case 403:  // Forbidden            handleForbidden();            break;                    case 404:  // Not Found            handleNotFound();            break;                    case 429:  // Too Many Requests            handleRateLimit();            break;                    case 500:  // Internal Server Error        case 502:  // Bad Gateway        case 503:  // Service Unavailable            handleServerError();            break;                    default:            handleUnknownError(response.code());    }    


# Page 12

    response.close();}
```HTTP Caching Deep DiveUnderstanding HTTP Caching
**What is caching? **Caching is storing responses locally so you don't need to fetch them again from the server.
**Benefits: **
⚡
 Faster responses
$
 Works offline
%
 Saves bandwidth
&
 Saves battery
'
 Reduces server costsCache Control Headers
**From Server (Response Headers): **
```Cache-Control: max-age=3600→ Response is fresh for 1 hourCache-Control: max-age=86400, must-revalidate→ Fresh for 24 hours, then must check with serverCache-Control: no-cache→ Must validate with server before usingCache-Control: no-store→ Don't cache at allCache-Control: public, max-age=31536000


# Page 13

→ Can be cached by anyone for 1 yearEtag: "33a64df551425fcc55e4d42a148795d9f25f89d4"→ Hash of content for validationLast-Modified: Wed, 21 Oct 2024 07:28:00 GMT→ When resource was last modified
```
**From Client (Request Headers): **
```Cache-Control: max-age=3600→ Accept cached response up to 1 hour oldCache-Control: max-stale=86400→ Accept stale response up to 24 hoursCache-Control: min-fresh=600→ Response must be fresh for at least 10 minutesCache-Control: only-if-cached→ Only use cache, don't hit networkIf-None-Match: "33a64df551425fcc55e4d42a148795d9f25f89d4"→ Validate using ETagIf-Modified-Since: Wed, 21 Oct 2024 07:28:00 GMT→ Validate using modification date
```Setting Up Cache
```javapublic class CachedOkHttpClient {    private static OkHttpClient client;        public static OkHttpClient getClient(Context context) {        if (client == null) {            // Define cache directory and size            File cacheDirectory = new File(context.getCacheDir(), "http-cache");


# Page 14

            int cacheSize = 10 * 1024 * 1024;  // 10 MB                        Cache cache = new Cache(cacheDirectory, cacheSize);                        client = new OkHttpClient.Builder()                .cache(cache)                .connectTimeout(10, TimeUnit.SECONDS)                .readTimeout(30, TimeUnit.SECONDS)                .build();        }        return client;    }}
```How Cache Works
```Request sent    ↓Cache exists?    ↓ YesIs cached response fresh?    ↓ Yes → Return cached response (no network!)    ↓ NoSend conditional request (with If-None-Match or If-Modified-Since)    ↓Server responds    ↓304 Not Modified? → Return cached response    ↓ No200 OK → Store new response in cache, return it
```Cache Statistics
```javaOkHttpClient client = CachedOkHttpClient.getClient(this);// Get cacheCache cache = client.cache();


# Page 15

if (cache != null) {    // Cache statistics    long cacheSize = cache.size();  // Current size in bytes    long maxSize = cache.maxSize(); // Max size in bytes    int requestCount = cache.requestCount();  // Total requests    int networkCount = cache.networkCount();  // Requests that hit network    int hitCount = cache.hitCount();  // Requests served from cache        Log.d("Cache", "Cache size: " + cacheSize + " bytes");    Log.d("Cache", "Hit rate: " + (hitCount * 100 / requestCount) + "%");        // Clear cache    try {        cache.evictAll();  // Clear all cached responses    } catch (IOException e) {        e.printStackTrace();    }}
```Cache StrategiesStrategy 1: Default Caching
**Relies on server cache headers: **
```javaRequest request = new Request.Builder()    .url("https://api.example.com/articles")    .build();// OkHttp will cache based on server's Cache-Control headers
```
**How it works: **If server sends `Cache-Control: max-age=3600 `, response cached for 1 hourIf server sends `Cache-Control: no-cache `, must revalidate every time


# Page 16

If server sends `Cache-Control: no-store `, won't cache at allStrategy 2: Force Network (Bypass Cache)
**Always fetch from network: **
```javaRequest request = new Request.Builder()    .url("https://api.example.com/articles")    .cacheControl(new CacheControl.Builder()        .noCache()  // Don't use cached response        .build())    .build();
```
**Use when: ** You need the absolute latest data (real-time updates, stock prices)Strategy 3: Force Cache (Offline Mode)
**Only use cache, never network: **
```javaRequest request = new Request.Builder()    .url("https://api.example.com/articles")    .cacheControl(new CacheControl.Builder()        .onlyIfCached()  // Only return cached response        .build())    .build();client.newCall(request).enqueue(new Callback() {    @Override    public void onResponse(@NonNull Call call, @NonNull Response response) {        if (response.code() == 504) {  // Gateway Timeout = Not in cache            // No cached response available            showOfflineMessage();        } else {            // Got cached response            displayCachedData(response.body().string());        }    }


# Page 17

});
```
**Use when: ** Working in offline mode, no network availableStrategy 4: Cache with Network Fallback
**Try cache first, then network if needed: **
```javapublic void fetchArticles(boolean forceRefresh, ArticleCallback callback) {    CacheControl cacheControl;        if (forceRefresh) {        // Force network        cacheControl = new CacheControl.Builder()            .noCache()            .build();    } else {        // Use cache if available and fresh        cacheControl = new CacheControl.Builder()            .maxAge(1, TimeUnit.HOURS)  // Accept cached response up to 1 hour old            .build();    }        Request request = new Request.Builder()        .url("https://api.example.com/articles")        .cacheControl(cacheControl)        .build();        client.newCall(request).enqueue(new Callback() {        @Override        public void onResponse(@NonNull Call call, @NonNull Response response) {            if (response.isSuccessful()) {                String data = response.body().string();                boolean fromCache = response.cacheResponse() != null;                                callback.onSuccess(data, fromCache);            }        }


# Page 18

    });}
```Strategy 5: Stale-While-Revalidate
**Show cached data immediately, then update with fresh data: **
```javapublic void fetchArticlesWithUpdate(ArticleCallback callback) {    Request request = new Request.Builder()        .url("https://api.example.com/articles")        .cacheControl(new CacheControl.Builder()            .maxStale(7, TimeUnit.DAYS)  // Accept stale cache            .build())        .build();        // First call: Get cached data (might be stale)    client.newCall(request).enqueue(new Callback() {        @Override        public void onResponse(@NonNull Call call, @NonNull Response response)                 throws IOException {            if (response.isSuccessful()) {                String cachedData = response.body().string();                callback.onCachedData(cachedData);                                // Second call: Get fresh data                fetchFreshData(callback);            }        }    });}private void fetchFreshData(ArticleCallback callback) {    Request request = new Request.Builder()        .url("https://api.example.com/articles")        .cacheControl(new CacheControl.Builder()            .noCache()  // Force fresh data            .build())        .build();        client.newCall(request).enqueue(new Callback() {


# Page 19

        @Override        public void onResponse(@NonNull Call call, @NonNull Response response)                 throws IOException {            if (response.isSuccessful()) {                String freshData = response.body().string();                callback.onFreshData(freshData);            }        }    });}
```Strategy 6: Custom Cache Interceptor
**Override server cache headers: **
```javapublic class CacheInterceptor implements Interceptor {    private int maxAgeSeconds;        public CacheInterceptor(int maxAgeSeconds) {        this.maxAgeSeconds = maxAgeSeconds;    }        @NonNull    @Override    public Response intercept(@NonNull Chain chain) throws IOException {        Response response = chain.proceed(chain.request());                // Override cache headers        return response.newBuilder()            .header("Cache-Control", "public, max-age=" + maxAgeSeconds)            .removeHeader("Pragma")  // Remove no-cache directive            .build();    }}// Use interceptorOkHttpClient client = new OkHttpClient.Builder()    .cache(cache)    .addNetworkInterceptor(new CacheInterceptor(3600))  // Cache for 1 hour    .build();


# Page 20

```Strategy 7: Offline Cache Interceptor
**Provide cached response when offline: **
```javapublic class OfflineCacheInterceptor implements Interceptor {    private Context context;        public OfflineCacheInterceptor(Context context) {        this.context = context;    }        @NonNull    @Override    public Response intercept(@NonNull Chain chain) throws IOException {        Request request = chain.request();                // Check network availability        if (!isNetworkAvailable()) {            // No network - try to use cache            request = request.newBuilder()                .cacheControl(new CacheControl.Builder()                    .onlyIfCached()                    .maxStale(7, TimeUnit.DAYS)                    .build())                .build();        }                return chain.proceed(request);    }        private boolean isNetworkAvailable() {        ConnectivityManager cm = (ConnectivityManager)             context.getSystemService(Context.CONNECTIVITY_SERVICE);        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();    }}


# Page 21

// Use interceptorOkHttpClient client = new OkHttpClient.Builder()    .cache(cache)    .addInterceptor(new OfflineCacheInterceptor(context))    .build();
```Checking if Response Came from Cache
```java@Overridepublic void onResponse(@NonNull Call call, @NonNull Response response)         throws IOException {        // Check if response was served from cache    Response cacheResponse = response.cacheResponse();    Response networkResponse = response.networkResponse();        if (networkResponse != null) {        // Response came from network        Log.d("Cache", "Response from network");    } else if (cacheResponse != null) {        // Response came from cache        Log.d("Cache", "Response from cache");    }        // Check if cache was validated (304 Not Modified)    if (cacheResponse != null && networkResponse != null) {        if (networkResponse.code() == 304) {            Log.d("Cache", "Cache validated with 304");        }    }}
```InterceptorsLogging Interceptor


# Page 22

```javaHttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);OkHttpClient client = new OkHttpClient.Builder()    .addInterceptor(loggingInterceptor)    .build();
```
**Logging Levels: **
`NONE ` - No logging
`BASIC ` - Request/response line only
`HEADERS ` - Request/response line + headers
`BODY ` - Everything including body
**Example output: **
```--> GET https://api.example.com/articlesContent-Type: application/json--> END GET<-- 200 OK https://api.example.com/articles (245ms)Content-Type: application/json; charset=utf-8Cache-Control: public, max-age=3600{"articles": [...]}<-- END HTTP
```Authentication Interceptor
```javapublic class AuthInterceptor implements Interceptor {    private String authToken;        public AuthInterceptor(String token) {        this.authToken = token;    }        @NonNull


# Page 23

    @Override    public Response intercept(@NonNull Chain chain) throws IOException {        Request original = chain.request();                Request.Builder requestBuilder = original.newBuilder()            .header("Authorization", "Bearer " + authToken)            .header("Accept", "application/json")            .method(original.method(), original.body());                Request request = requestBuilder.build();        return chain.proceed(request);    }}// UsageOkHttpClient client = new OkHttpClient.Builder()    .addInterceptor(new AuthInterceptor(userToken))    .build();
```Retry Interceptor
```javapublic class RetryInterceptor implements Interceptor {    private int maxRetries;    private long retryDelayMillis;        public RetryInterceptor(int maxRetries, long retryDelayMillis) {        this.maxRetries = maxRetries;        this.retryDelayMillis = retryDelayMillis;    }        @NonNull    @Override    public Response intercept(@NonNull Chain chain) throws IOException {        Request request = chain.request();        Response response = null;        IOException exception = null;                for (int attempt = 0; attempt < maxRetries; attempt++) {            try {                response = chain.proceed(request);


# Page 24

                                if (response.isSuccessful()) {                    return response;                }                                // Close unsuccessful response                response.close();                                // Wait before retry                if (attempt < maxRetries - 1) {                    Thread.sleep(retryDelayMillis * (attempt + 1));                }                            } catch (IOException e) {                exception = e;                                // Wait before retry                if (attempt < maxRetries - 1) {                    try {                        Thread.sleep(retryDelayMillis * (attempt + 1));                    } catch (InterruptedException ie) {                        Thread.currentThread().interrupt();                        throw new IOException("Retry interrupted");                    }                }            } catch (InterruptedException e) {                Thread.currentThread().interrupt();                throw new IOException("Retry interrupted");            }        }                // All retries failed        if (exception != null) {            throw exception;        }                return response;    }}
```


# Page 25

Connection ManagementConnection PoolingOkHttp automatically pools connections for reuse:
```javaOkHttpClient client = new OkHttpClient.Builder()    .connectionPool(new ConnectionPool(        5,              // maxIdleConnections        5,              // keepAliveDuration        TimeUnit.MINUTES    ))    .build();
```
**Benefits: **Reuses TCP connectionsReduces latencySaves batteryTimeouts
```javaOkHttpClient client = new OkHttpClient.Builder()    .connectTimeout(10, TimeUnit.SECONDS)    // Time to establish connection    .readTimeout(30, TimeUnit.SECONDS)       // Time to read response    .writeTimeout(15, TimeUnit.SECONDS)      // Time to write request    .callTimeout(60, TimeUnit.SECONDS)       // Total time for call    .build();
```Error HandlingComprehensive Error Handling


# Page 26

```javapublic class NetworkErrorHandler {        public void handleError(Throwable error) {        if (error instanceof SocketTimeoutException) {            showError("Connection timeout. Please try again.");        } else if (error instanceof UnknownHostException) {            showError("No internet connection.");        } else if (error instanceof SSLException) {            showError("Security error. Please check your connection.");        } else if (error instanceof IOException) {            showError("Network error: " + error.getMessage());        } else {            showError("An error occurred: " + error.getMessage());        }    }        public void handleHttpError(int code, String message) {        switch (code) {            case 400:                showError("Invalid request");                break;            case 401:                handleUnauthorized();                break;            case 403:                showError("Access denied");                break;            case 404:                showError("Resource not found");                break;            case 429:                showError("Too many requests. Please wait.");                break;            case 500:            case 502:            case 503:                showError("Server error. Please try later.");                break;            default:                showError("Error: " + code + " - " + message);        }


# Page 27

    }        private void handleUnauthorized() {        // Redirect to login        // Or refresh token    }        private void showError(String message) {        // Show to user    }}
```Best Practices1. Singleton OkHttpClient
```java// 
✅
 GOODpublic class ApiClient {    private static OkHttpClient client;        public static synchronized OkHttpClient getClient(Context context) {        if (client == null) {            client = new OkHttpClient.Builder()                .cache(createCache(context))                .build();        }        return client;    }        private static Cache createCache(Context context) {        File cacheDir = new File(context.getCacheDir(), "http-cache");        return new Cache(cacheDir, 10 * 1024 * 1024);    }}
```


# Page 28

2. Always Close Responses
```java// 
✅
 GOOD - Using try-with-resourcestry (Response response = client.newCall(request).execute()) {    String body = response.body().string();    // Use body}// 
✅
 ALSO GOOD - Manual closeResponse response = client.newCall(request).execute();try {    String body = response.body().string();    // Use body} finally {    response.close();}
```3. Configure Cache Properly
```java// 
✅
 GOODFile cacheDirectory = new File(context.getCacheDir(), "http-cache");int cacheSize = 10 * 1024 * 1024;  // 10 MBCache cache = new Cache(cacheDirectory, cacheSize);OkHttpClient client = new OkHttpClient.Builder()    .cache(cache)    .build();
```4. Use Appropriate Cache Strategies
```java// For real-time dataCacheControl.Builder().noCache().build()// For static contentCacheControl.Builder().maxAge(7, TimeUnit.DAYS).build()


# Page 29

// For offline supportCacheControl.Builder().maxStale(30, TimeUnit.DAYS).build()
```5. Monitor Cache Performance
```javaCache cache = client.cache();if (cache != null) {    int hitRate = (cache.hitCount() * 100) / cache.requestCount();    Log.d("Cache", "Hit rate: " + hitRate + "%");        // If hit rate is low, adjust cache size or strategy}
```6. Handle Network Changes
```javapublic class NetworkStateReceiver extends BroadcastReceiver {    @Override    public void onReceive(Context context, Intent intent) {        if (isNetworkAvailable(context)) {            // Network available - sync data            syncPendingRequests();        } else {            // Network lost - use cache            enableOfflineMode();        }    }}
```7. Cancel Requests Appropriately
```javapublic class MyActivity extends AppCompatActivity {    private Call call;        private void makeRequest() {


# Page 30

        Request request = new Request.Builder()            .url("https://api.example.com/data")            .build();                call = client.newCall(request);        call.enqueue(callback);    }        @Override    protected void onDestroy() {        super.onDestroy();                // Cancel ongoing request        if (call != null && !call.isCanceled()) {            call.cancel();        }    }}
```SummaryCore Concepts1. **OkHttp Features **Automatic cachingConnection poolingInterceptorsHTTP/2 support2. **Request Types **GET with parametersPOST with JSON/Form dataFile uploadsCustom headers3. **Caching Strategies **


# Page 31

Default (server headers)Force networkForce cacheOffline supportStale-while-revalidateCustom interceptors4. **Cache Control **max-age, max-staleno-cache, no-storeonly-if-cachedETag validation5. **Best Practices **Singleton clientClose responsesProper cache configurationError handlingQuick Reference
**Setup Cache: **
```javaFile cacheDir = new File(context.getCacheDir(), "http-cache");Cache cache = new Cache(cacheDir, 10 * 1024 * 1024);OkHttpClient client = new OkHttpClient.Builder()    .cache(cache)    .build();
```
**Force Fresh Data: **
```javaRequest request = new Request.Builder()    .url(url)    .cacheControl(new CacheControl.Builder().noCache().build())    .build();
```


# Page 32

**Offline Mode: **
```javaRequest request = new Request.Builder()    .url(url)    .cacheControl(new CacheControl.Builder()        .onlyIfCached()        .maxStale(7, TimeUnit.DAYS)        .build())    .build();
```
**Check Cache Source: **
```javaif (response.cacheResponse() != null) {    // From cache} else if (response.networkResponse() != null) {    // From network}
```
**End of Advanced OkHttp with Caching **