# Foodis Recipies

A native **Android** recipe app. Browse meal categories, search meals by name, view full
recipe details, save recipes to favourites (stored locally), remove them, and share a recipe
through Android's native share sheet.

Built for an Android development assignment. Data comes from the free
[TheMealDB](https://www.themealdb.com/api.php) API.

---

## Tech stack

| Area | Choice |
|------|--------|
| Language | **Java** |
| UI | XML layouts + **Material Design 3** (light & dark) |
| Architecture | **MVVM** (Repository → ViewModel → Fragment) |
| Navigation | Single `Activity` + Fragments via `FragmentManager`, with a Material `BottomNavigationView` |
| Networking | **Retrofit 2** + Gson (TheMealDB JSON API) |
| Local storage | **Room** database for favourites |
| Background work | **`ExecutorService`** for all Room writes |
| Lists | `RecyclerView` with `ListAdapter` + `DiffUtil` |
| Images | **Glide** |
| Min / Target / Compile SDK | 23 / 34 / 34 |

> **Note on language:** The written brief asked for Kotlin, but the course reference
> materials are all in Java, so this project is implemented in **Java** to match what the
> course teaches (including the required `ExecutorService` for database work).

---

## How to run it

### Option A — Android Studio (recommended)

1. Install **Android Studio** (Koala / Ladybug or newer). It bundles a compatible JDK (17+).
2. **File → Open** and select this project's root folder (the one containing `settings.gradle`).
3. Wait for **Gradle sync** to finish (it downloads Gradle 8.7 and all dependencies the first time).
4. Pick a device:
   - a physical phone with **USB debugging** on, or
   - an emulator (**Device Manager → Create Device**, any API ≥ 23).
5. Press **Run ▶** (`Shift+F10`).

`local.properties` already points at the SDK on this machine. On a different machine, Android
Studio regenerates it automatically on first open.

### Option B — Command line

You need a **JDK 17+** and the Android SDK (API 34 + build-tools 34) installed.

```bash
# from the project root
# Windows (PowerShell):
.\gradlew.bat :app:assembleDebug

# macOS / Linux / Git Bash:
./gradlew :app:assembleDebug
```

The debug APK is written to:

```
app/build/outputs/apk/debug/app-debug.apk
```

Install it on a connected device with:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Project structure

```
app/src/main/java/com/foodis/recipies/
├── data/
│   ├── api/          Retrofit service + singleton client
│   │   ├── MealApiService.java
│   │   └── RetrofitClient.java
│   ├── db/           Room: entity, DAO, database
│   │   ├── AppDatabase.java
│   │   ├── FavoriteRecipeDao.java
│   │   └── FavoriteRecipeEntity.java
│   ├── model/        Gson DTOs + Ingredient helper
│   │   ├── CategoriesResponse.java / CategoryDto.java
│   │   ├── MealsResponse.java / MealDto.java
│   │   ├── MealDetailsResponse.java / MealDetailsDto.java
│   │   └── Ingredient.java
│   └── repository/
│       ├── RecipeRepository.java   coordinates API + Room
│       └── RepositoryCallback.java
├── ui/
│   ├── MainActivity.java           hosts bottom nav + fragment back stack
│   ├── browse/      BrowseFragment, BrowseViewModel, CategoryAdapter
│   ├── meals/       MealsFragment, MealsViewModel, MealAdapter
│   ├── detail/      DetailFragment, DetailViewModel
│   └── favourites/  FavouritesFragment, FavouritesViewModel, FavoriteAdapter
└── utils/
    ├── UiState.java        loading / success / error / offline / empty
    ├── AppExecutors.java   the ExecutorService used for Room
    ├── NetworkUtils.java   offline detection
    ├── StateRenderer.java  toggles the shared state overlay
    ├── SettingsUtils.java  "Open Settings" action
    └── Constants.java
```

---

## How it works

### MVVM data flow

```
Fragment  ──observes──▶  ViewModel (LiveData<UiState<T>>)  ──calls──▶  RecipeRepository
                                                                          │
                                          ┌───────────────────────────────┴──────────────┐
                                          ▼                                                ▼
                                 Retrofit (TheMealDB)                            Room (favourites)
                                 async enqueue, main-thread callback             reads = LiveData
                                                                                 writes = ExecutorService
```

- **ViewModels** hold screen state as `LiveData<UiState<T>>`. Fragments only observe and render.
- **`RecipeRepository`** is the single source of truth. API calls use Retrofit's async
  `enqueue`; favourite writes (insert/delete) run on an `ExecutorService` (`AppExecutors`).
- **`UiState`** is a small Java state holder (the Java equivalent of the brief's sealed class)
  with statuses `LOADING / SUCCESS / ERROR / OFFLINE / EMPTY`.

### Network states

Every screen that hits the API shows clear states via a shared `view_state.xml` overlay,
driven by `StateRenderer`:

- **Loading** – a `CircularProgressIndicator` (never a blank screen).
- **Success** – the content (`RecyclerView` / detail).
- **Error** – a friendly message + **Retry** (no raw HTTP codes or stack traces).
- **Offline** – detected *before* the request is made; shows **Retry + Open Settings**.
- **Empty** – a "no results" message when TheMealDB returns no meals.

### Screens

1. **Browse** – loads categories on open (`RecyclerView`). A search field (search button **or**
   the keyboard's Search action) searches meals by name.
2. **Meals / Search results** – a 2-column grid of meals for the chosen category or query.
3. **Recipe detail** – image, name, category & area chips, the combined
   ingredient + measurement list (empty fields skipped), instructions, a **Save / Remove
   favourite** button, and a **Share** button.
4. **Favourites** – the saved recipes from Room (works **offline**), each removable, with a
   friendly empty state. Tapping one re-fetches full details by `mealId`.

### Favourites (Room + ExecutorService)

- Entity `favorite_recipes` stores only `mealId` (primary key), `mealName`, `mealImageUrl`.
- Duplicates are prevented by the `mealId` primary key + `OnConflictStrategy.IGNORE`.
- The list is exposed as `LiveData` (Room reads off the main thread automatically); inserts
  and deletes run on the `ExecutorService`.
- Favourites can be removed from **both** the detail screen and the favourites screen.

### Share

The detail screen fires an `ACTION_SEND` intent with the recipe name and a link
(`strSource` if the API provides one, otherwise a `themealdb.com/meal/{id}` fallback).

---

## TheMealDB endpoints used

```
Categories            categories.php
Meals by category     filter.php?c={category}
Search by name        search.php?s={name}
Full details by id    lookup.php?i={id}
```

Base URL: `https://www.themealdb.com/api/json/v1/1/` (free public test key `1`).

---

## Permissions

- `INTERNET` – API calls and image loading.
- `ACCESS_NETWORK_STATE` – offline detection before requests.
