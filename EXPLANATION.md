# How Foodis Recipies Works — A Full Walkthrough

This document explains **how** the app is wired together and, more importantly,
**why** every piece exists. It's written to be read top-to-bottom alongside the
heavily-commented source code. Once you've understood a section, feel free to
rewrite it in your own words — the structure below is just a starting point.

---

## 1. What the app does (in one paragraph)

Foodis Recipies is a native Android app that lets the user browse meal
categories from [TheMealDB](https://www.themealdb.com/api.php), search for
meals by name, open a full recipe (image, ingredients, instructions, country
of origin), save recipes to a local favourites list, remove them, and share a
recipe through Android's native share sheet. The favourites are stored on the
device, so they're available even when the phone has no internet connection.

---

## 2. The big picture: MVVM + Repository

The whole project follows the **MVVM** (Model–View–ViewModel) pattern, with a
**Repository** sitting between the ViewModels and the data sources. Here's the
shape of it:

```
┌────────────────────┐    observes    ┌──────────────────────┐    calls    ┌────────────────────┐
│ Fragment (View)    │ ─────────────▶ │ ViewModel            │ ──────────▶ │ RecipeRepository   │
│  - inflates XML    │ ◀───────────── │  - holds UiState     │ ◀────────── │  - one source of   │
│  - renders state   │   LiveData     │  - survives rotation │   callbacks │    truth           │
└────────────────────┘                └──────────────────────┘             └─────────┬──────────┘
                                                                                     │
                                            ┌────────────────────────────────────────┴──────────┐
                                            ▼                                                    ▼
                                  ┌──────────────────────┐                          ┌──────────────────────┐
                                  │ Retrofit + OkHttp    │                          │ Room (SQLite)        │
                                  │  TheMealDB API       │                          │  favourites table    │
                                  │  async, off-main     │                          │  writes on ExecutorSrv│
                                  └──────────────────────┘                          └──────────────────────┘
```

Why this shape?

- **Fragments are dumb on purpose.** They only know how to inflate XML, observe
  LiveData, and render whatever state the ViewModel hands them. They don't
  talk to the network and they don't talk to the database.
- **ViewModels survive screen rotation.** If you rotate the phone while a
  request is in flight, the new Fragment instance gets the same ViewModel
  back — so the data isn't refetched and the loading spinner doesn't restart.
- **The Repository hides where data comes from.** The ViewModel asks "give me
  the recipe for id 52772". It doesn't know or care that the Repository
  fired a Retrofit call to a public API. Tomorrow we could add a cache, or
  swap APIs, and the ViewModel wouldn't change.

---

## 3. Trace: what happens when the user taps a category

This is the single best way to understand the project — follow one user
action all the way down and back up again.

1. **Tap.** The user taps "Beef" in the Browse screen. The tap is on a
   `MaterialCardView` inside the `CategoryAdapter`'s ViewHolder. The
   ViewHolder calls back into the Fragment via `OnCategoryClickListener`.

2. **Navigate.** `BrowseFragment` asks the `MainActivity` to open the meals
   list: `((MainActivity) requireActivity()).openMeals(Mode.CATEGORY, "Beef", "Beef")`.
   `MainActivity` swaps the current Fragment for a new `MealsFragment`,
   pushing the swap onto the back stack so the user can press Back to
   return.

3. **Read arguments.** `MealsFragment` reads the `mode` ("CATEGORY") and the
   `argument` ("Beef") from its `Bundle`. It builds the screen: a toolbar
   with the title "Beef" and an empty 2-column `RecyclerView`.

4. **ViewModel starts.** The Fragment calls `viewModel.start(CATEGORY, "Beef")`.
   The ViewModel checks if it already has data (it doesn't — first time). It
   calls `load()`.

5. **Offline check.** `load()` calls `NetworkUtils.isOnline(context)`. If the
   device has no internet, it short-circuits to `UiState.offline()` and
   never even makes the request. (Why? Because firing a request you know
   will fail just wastes battery and gives a confusing "timed out" error.)

6. **Loading state.** Online — so the ViewModel publishes `UiState.loading()`
   to its `LiveData<UiState<List<MealDto>>>`. The Fragment, which is
   observing this LiveData, sees the new state and renders the
   `CircularProgressIndicator`.

7. **API call.** The ViewModel asks the Repository for meals by category.
   The Repository calls Retrofit's `api.getMealsByCategory("Beef").enqueue(...)`.
   `enqueue` sends the HTTP request **on a background thread** managed by
   OkHttp's dispatcher. The main (UI) thread is free.

8. **JSON arrives.** TheMealDB responds with JSON. Gson parses it into a
   `MealsResponse` (a wrapper holding a `List<MealDto>`). Retrofit hops back
   to the main thread and calls our callback's `onResponse`.

9. **Repository normalises.** TheMealDB sometimes returns `{"meals": null}`
   instead of `{"meals": []}`. The Repository hides this gotcha by passing
   an empty list back when `meals` is null. The ViewModel never has to
   know.

10. **Success state.** The ViewModel checks: empty list → `UiState.empty()`.
    Non-empty → `UiState.success(meals)`. It publishes that state.

11. **Render.** The Fragment, still observing, sees the new state and either
    submits the list into the `MealAdapter` (which uses `DiffUtil` to figure
    out exactly which rows changed) or shows the empty message.

12. **User taps a meal.** Round we go again, this time into `DetailFragment`.

That's the whole pattern. Every screen in the app uses the same flow.

---

## 4. Folder-by-folder tour

### `data/api/` — talking to TheMealDB

| File | What it does |
|------|-------------|
| `MealApiService.java` | A Retrofit **interface**. Each method on it represents one HTTP endpoint. Retrofit generates the actual networking code at runtime. |
| `RetrofitClient.java` | Builds a single, shared `MealApiService` instance using OkHttp + Gson. Uses double-checked locking so it's only built once. |

**Why an interface instead of writing the HTTP code by hand?** Retrofit reads
the `@GET("categories.php")` annotations and writes the boring parts (URL
assembly, query string encoding, JSON parsing, threading) for you. You write
the *shape* of the API; Retrofit handles the plumbing.

**Why the custom IPv4-first DNS resolver?** The Android emulator's user-mode
networking can't route IPv6 traffic. If `themealdb.com` returns both an IPv4
and an IPv6 address, OkHttp might try the IPv6 one first and hang until it
times out. The custom DNS sorts IPv4 addresses to the front, so the emulator
always picks a route that actually works.

### `data/db/` — Room database for favourites

| File | What it does |
|------|-------------|
| `FavoriteRecipeEntity.java` | Represents one row in the `favorite_recipes` table. The `@PrimaryKey` annotation on `mealId` makes Room create a unique index — meaning duplicates are physically impossible. |
| `FavoriteRecipeDao.java` | The query interface. `@Insert`, `@Delete`, `@Query("DELETE ...")` etc. are SQL written as method annotations. Room generates the implementation. |
| `AppDatabase.java` | The Room `RoomDatabase` subclass. Singleton via double-checked locking, so the app only opens the SQLite file once. |

**Why only store meal id + name + image, not the full recipe?** The
assignment instructions specifically asked for lightweight favourites. When
the user taps a saved favourite, the app re-fetches the full recipe from the
API by id. This keeps the local database small and keeps the recipe up to
date with whatever TheMealDB has now.

**Why `OnConflictStrategy.IGNORE`?** If the user double-taps the save button
faster than the LiveData can update, two `insert` calls might fire for the
same mealId. With IGNORE, the second one becomes a no-op instead of throwing
a `SQLiteConstraintException`. (REPLACE would also work but would briefly
overwrite the existing row.)

### `data/model/` — JSON ↔ Java

TheMealDB returns JSON like:

```json
{
  "meals": [
    {
      "idMeal": "52772",
      "strMeal": "Teriyaki Chicken Casserole",
      "strMealThumb": "https://....jpg",
      "strIngredient1": "soy sauce",
      "strMeasure1": "3/4 cup",
      "strIngredient2": "water",
      ...
    }
  ]
}
```

Each `Dto` class mirrors one of those JSON shapes. The `@SerializedName`
annotation tells Gson which JSON field maps to which Java field.

The interesting one is **`MealDetailsDto`**, because TheMealDB stores
ingredients as 20 separate fields (`strIngredient1` through `strIngredient20`)
plus 20 measure fields (`strMeasure1` through `strMeasure20`). The
`getIngredients()` helper loops through all 20 pairs, skips any whose
ingredient name is blank or null, and returns a clean `List<Ingredient>`
that the UI can render. Without this helper, every Fragment would have to
re-invent the 20-field unpacking and it would be easy to forget one.

### `data/repository/` — the single source of truth

`RecipeRepository` is a plain Java class that wraps both the Retrofit API
and the Room DAO. It exposes one method per data operation:

- `getCategories(callback)`
- `getMealsByCategory(category, callback)`
- `searchMeals(query, callback)`
- `getMealDetails(mealId, callback)`
- `getFavorites()` — returns `LiveData` (no callback needed)
- `insertFavorite(entity)`
- `deleteFavoriteById(mealId)`
- `isFavorite(mealId, callback)`

**Why callbacks instead of return values?** Because the underlying calls are
asynchronous. The method returns immediately, and the result arrives later
via `callback.onSuccess(...)` on the **main thread**. This is the same shape
as Retrofit's `Callback<T>` — we're just hiding Retrofit behind our own
interface so the ViewModels don't import any Retrofit classes.

**Why does `getFavorites()` not need a callback?** Because Room is special:
it can return a `LiveData<List<...>>` directly, and updates flow
automatically whenever the underlying table changes. The Fragment just
observes that LiveData and reacts.

### `ui/` — the screens

Four destinations, plus a host Activity.

#### `MainActivity.java`

A single-Activity app. It hosts:
- A `FragmentContainerView` where Fragments live.
- A `BottomNavigationView` with two tabs: Browse and Favourites.
- Two helper methods (`openMeals`, `openDetail`) that other Fragments call
  to navigate forward.

Bottom-nav taps **replace the root Fragment and clear the back stack** — so
switching tabs always lands you at the top of that tab, not somewhere
mid-flow. Pushing forward to Meals or Detail uses `addToBackStack(null)` so
the system Back button just works.

#### `browse/`

| File | Role |
|------|------|
| `BrowseFragment.java` | The view. Inflates `fragment_browse.xml`, sets up the search bar, wires the RecyclerView, observes the ViewModel. |
| `BrowseViewModel.java` | The brain. Calls `repository.getCategories(...)` and publishes the result as a `UiState`. |
| `CategoryAdapter.java` | `ListAdapter` + `DiffUtil` for the category list. Each row is one `MaterialCardView`. |

The search field uses two interchangeable triggers: tapping the **Search**
button, or pressing the **Search** action on the soft keyboard
(`IME_ACTION_SEARCH`). Either way it calls `submitSearch()`, which validates
the input and asks `MainActivity` to open the Meals screen in `SEARCH` mode.

#### `meals/`

This screen is shared by **two different user flows**: viewing meals in a
category, and viewing search results. The `Mode` enum on the ViewModel
distinguishes them. Reusing one screen for both keeps the navigation
consistent (same toolbar, same grid layout) and avoids duplicate code.

The RecyclerView uses a `GridLayoutManager(context, 2)` for a 2-column grid,
which gives meal cards a more "cookbook-like" feel than a tall single
column.

#### `detail/`

The richest screen. Shows the meal image, name, two `Chip`s for category
and area, a list of ingredients with measurements, instructions, an
`ExtendedFloatingActionButton` to save/remove the favourite, and a Share
button.

Two `LiveData` streams feed it:
- `state` — `UiState<MealDetailsDto>` for the recipe data.
- `favorite` — `Boolean` for whether this recipe is in the local
  favourites table. The FAB updates its text and icon when this flips.

The ingredients list is built **at bind time** by looping over
`meal.getIngredients()` and inflating one `item_ingredient.xml` per
non-empty ingredient. (It's not a RecyclerView because the list is small,
fixed, and never scrolls independently.)

#### `favourites/`

The local-only screen. Subscribes to a `LiveData<List<FavoriteRecipeEntity>>`
straight from Room. When the list is empty, an empty-state view appears
with a friendly message. When it's non-empty, the list shows each saved
recipe with a remove button.

This screen **works offline**. The list lives in the local SQLite database,
so the app can render it without any network access.

### `utils/` — small helpers

| File | Job |
|------|-----|
| `UiState.java` | An immutable wrapper around `{status, data, message}`. Java equivalent of Kotlin's sealed class. |
| `AppExecutors.java` | A singleton holding one single-threaded `ExecutorService` for disk I/O and a `Handler` to hop back to the main thread. |
| `NetworkUtils.java` | One method: `isOnline(context)`. Asks the system whether there's a validated internet connection. |
| `StateRenderer.java` | Toggles a shared `view_state.xml` overlay between loading / error / offline / empty / content. |
| `SettingsUtils.java` | Opens the system Wi-Fi settings screen (used by the "Open Settings" button in the offline state). |
| `Constants.java` | Static strings: base URL, bundle keys. |

---

## 5. The five UI states, in detail

Every screen that loads data from the network passes through (a subset of)
these states. The `UiState<T>` class encodes them as an enum + payload:

| Status   | When it shows                                              | What the UI does                          |
|----------|------------------------------------------------------------|-------------------------------------------|
| LOADING  | The ViewModel just started a network request                | Spinner; content view hidden               |
| SUCCESS  | The request succeeded **and** returned at least one item   | Content view visible; spinner gone         |
| EMPTY    | The request succeeded but returned zero results            | Friendly "no meals found" message          |
| ERROR    | The request failed for a non-network reason (server 500…)  | Generic error message + Retry button       |
| OFFLINE  | The device had no internet **before** the request fired    | Offline message + Retry + Open Settings    |

Splitting EMPTY and ERROR matters because they need different copy: an
empty search ("try a different word") is the user's problem to fix, while
an error ("something went wrong") is ours. Showing the same red error
message for both would be misleading.

OFFLINE is detected *before* the request, not from a request failure.
Why? Because a fast "you have no internet" message is much better UX than
a slow "request timed out after 20 seconds" message — and it saves
battery.

---

## 6. Threading model

Three threads/pools matter in this app:

### a) The main thread (a.k.a. the UI thread)

This is the only thread Android allows to touch the UI. The Fragments and
ViewModels run on it. Anything that takes more than ~16ms here will drop a
frame, so we never:
- Do network I/O on it.
- Do disk I/O on it (this includes Room reads/writes).
- Parse big JSON on it.

### b) OkHttp's dispatcher thread pool

When the Repository calls `api.getCategories().enqueue(callback)`, Retrofit
hands the request to OkHttp, which sends it on a background worker thread.
When the response arrives, Retrofit posts the callback back to the **main
thread** for us automatically.

So inside `onResponse(...)`, you can safely touch LiveData and the UI.

### c) `AppExecutors.diskIO()` — a single-threaded ExecutorService

This is required by the assignment brief: *"All database operations must
run off the main thread using `ExecutorService`."* `AppExecutors` creates
exactly one — `Executors.newSingleThreadExecutor()` — and the Repository
uses it for every Room write:

```java
executors.diskIO().execute(() -> favoriteDao.insert(recipe));
```

A single thread (rather than a pool) is deliberate: writes happen
sequentially, so two of them can't race.

For Room **reads**, Room itself handles threading: the
`LiveData<List<FavoriteRecipeEntity>>` returned by the DAO runs the query
on Room's own background thread and posts the result to the main thread.
We don't need our ExecutorService for those.

For the one synchronous read we do — `countById(mealId)` inside
`isFavorite(...)` — we manually wrap it in `executors.diskIO().execute(...)`
and post the result back to the main thread via
`executors.mainThread(callback)`. That's the textbook "callback-from-IO"
pattern.

---

## 7. Material Design 3 in this project

MD3 isn't just a coat of paint; it's a system. Here's how it shows up:

### Theme

`Theme.FoodisRecipies` extends `Theme.Material3.DayNight.NoActionBar`. It
maps the **MD3 colour roles** (`colorPrimary`, `colorOnPrimary`,
`colorPrimaryContainer`, `colorSurface`, `colorSurfaceVariant`, etc.) to
the warm terracotta palette in `values/colors.xml`. The dark variant lives
in `values-night/colors.xml`. Layouts and widgets use these roles via
`?attr/colorPrimary`, never hard-coded `#RRGGBB` values — so when dark
mode kicks in, the entire app re-themes itself.

### Components

| Where | Component | Why this one |
|-------|-----------|--------------|
| Bottom of every screen | `BottomNavigationView` | MD3's standard for top-level navigation in apps with 2–5 tabs. |
| Top of every screen | `MaterialToolbar` inside `AppBarLayout` | MD3 top app bar, with optional navigation icon on inner screens. |
| Lists (categories, meals, favourites) | `MaterialCardView` | Rounded corners + elevation; matches MD3 card spec. |
| Detail screen tags | `Chip` (Assist style) | Lightweight tag-like surface for metadata (category, area). |
| Buttons | `MaterialButton` | Filled, tonal, outlined and icon variants used as appropriate. |
| Save/Remove favourite | `ExtendedFloatingActionButton` | A primary action that follows the user — MD3 promoted-action pattern. |
| Search field | `TextInputLayout` + `TextInputEditText` | Outlined text field with leading icon. |
| Loading indicator | `CircularProgressIndicator` | Standard MD3 spinner. |

### Typography

Text views use `?attr/textAppearance*` references rather than hard-coded
`textSize`/`textStyle` pairs. That way every label, body and headline
matches the MD3 type scale and looks consistent.

---

## 8. Common questions answered

**Q: Why isn't this project written in Kotlin?**
Because the course materials (the Markdown notes in `all_markdown_exports/`)
are all written in Java, including the **`ExecutorService`** pattern the
assignment specifically requires. Using Java keeps every piece of code
visible alongside the lessons. The official brief never names a language —
it only says "Android platform" — so Java is fully compliant.

**Q: Why doesn't the app cache API results?**
Because the brief only asked for favourites to work offline, not the full
browsing experience. Adding a cache would be extra complexity that doesn't
earn extra marks against the rubric.

**Q: Why are the Fragments split out so much — couldn't this be one big Activity?**
Yes, but it would be miserable to maintain. Each Fragment owns one screen
and one ViewModel, which keeps each file small and easy to read. The
single-Activity / multi-Fragment pattern is also the modern Android default.

**Q: Why a Repository if the Repository just forwards calls?**
Because today it just forwards, but tomorrow it might decide *"is this
recipe already in Room? If yes, return the cached version; if no, fetch and
cache."* The Repository is a placeholder that future-proofs the design.
Even now, it's the only class that touches both Retrofit and Room — which
keeps the rest of the codebase from depending on either library directly.

**Q: How does the Snackbar know which message to show?**
Look at `DetailFragment`'s FAB click listener. We read
`viewModel.getFavorite().getValue()` **before** calling `toggleFavorite()`.
If the recipe was already a favourite, the user is removing it, so we
show "Removed". Otherwise, "Saved". The same trick works in
`FavouritesFragment`, where the user is always removing — so the message
is always "Removed".

**Q: What happens if I rotate the phone mid-request?**
The Fragment is destroyed and recreated, but the ViewModel survives.
The new Fragment instance attaches to the same ViewModel and re-observes
its LiveData. If the request was already complete, the cached success
state is delivered immediately. If it was still in flight, the new
Fragment sees the loading state and then the success — without a
duplicate network request.

---

## 9. Reading order suggestion

If you're trying to understand the code from scratch, read it in this
order — each step builds on the last:

1. `utils/UiState.java` — the type that everything else passes around.
2. `data/model/MealDto.java` — a simple DTO to get a feel for Gson.
3. `data/db/FavoriteRecipeEntity.java` and `FavoriteRecipeDao.java` —
   the simplest moving parts of Room.
4. `data/api/MealApiService.java` — what Retrofit calls look like.
5. `data/repository/RecipeRepository.java` — how the two are combined.
6. `ui/browse/BrowseViewModel.java` — the simplest ViewModel.
7. `ui/browse/BrowseFragment.java` — how the View reads the ViewModel.
8. `ui/browse/CategoryAdapter.java` — RecyclerView with ListAdapter.
9. `ui/detail/DetailFragment.java` — the most complex screen, but by now
   everything in it is familiar.

Once you've done that lap, the rest of the codebase will read itself.
