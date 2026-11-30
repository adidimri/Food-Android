# Architecture

This document explains how Foody is put together and why. For setup and usage, see the [README](../README.md).

## Overview

Foody is a single-activity Compose app built with **MVVM + Repository**, **unidirectional data flow** and an **offline-first** data layer: the UI always reads from Room, and the network is only used to refresh it.

```mermaid
sequenceDiagram
    participant U as User
    participant S as RecipesScreen
    participant VM as RecipesViewModel
    participant P as UserPreferences (DataStore)
    participant R as OfflineFirstRecipeRepository
    participant API as Spoonacular API
    participant DB as Room

    U->>S: picks "Breakfast" + "Vegetarian", taps Apply
    S->>VM: applyFilters(BREAKFAST, VEGETARIAN)
    VM->>P: saveSearchParams(...)
    VM->>VM: cancel previous refresh, isRefreshing = true
    VM->>R: refresh(params)
    R->>API: GET recipes/complexSearch?type=breakfast&diet=vegetarian
    API-->>R: JSON
    R->>R: map DTOs to Recipe (HTML to text, dedupe, defaults)
    R->>DB: replaceCache(...) in one transaction
    DB-->>R: Flow re-emits cached_recipes
    R-->>VM: recipes: Flow<List<Recipe>>
    VM-->>S: StateFlow<RecipesUiState>
    S->>S: render list
```

If the request fails, the cache is left untouched. The ViewModel stores the `DataError`, and the screen shows it full-screen when there is nothing cached, or as a snackbar on top of the cached list.

## Layers

| Layer | Package | Responsibility | Android dependencies |
|---|---|---|---|
| UI | `ui.*` (screens, components, theme, navigation) | Render state, forward events | Compose |
| State | `ui.*.*ViewModel` | Combine flows into one `UiState` per screen, start refreshes | Lifecycle only |
| Model | `core.model`, `core.result` | `Recipe`, `SearchParams`, `Outcome`, `DataError` | **None** |
| Data | `data.repository`, `data.remote`, `data.local`, `data.preferences`, `data.mapper` | Fetch, map, persist, observe | Room, DataStore, Retrofit |
| DI | `di` | Hilt modules: network, storage, repository bindings | Hilt |

### UI

- Each destination has a **stateless screen** (`RecipesScreen`, `RecipeDetailScreen`, `FavoritesScreen`, `JokeScreen`) that takes a `UiState` and lambdas, plus a thin `…Route` composable that gets its ViewModel with `hiltViewModel()` and collects state with `collectAsStateWithLifecycle()`.
- `ui/FoodyApp.kt` holds the `Scaffold`, the bottom `NavigationBar` and a `NavHost` with **type-safe routes** (`@Serializable` objects and `RecipeDetailRoute(recipeId)`). Tabs save and restore their state; the bottom bar is hidden on the details screen.
- One-off messages (an error while cached results are shown, "Removed from favorites") are part of the state and acknowledged by the screen (`onErrorMessageShown`, `onUndoDismissed`), following the Android guidance for UI events.
- Images load with Coil 3. A shimmer placeholder shows while loading, and a neutral placeholder replaces missing or broken images. The details screen requests Spoonacular's larger 636x393 photo instead of the list thumbnail.
- Long Spoonacular summaries are collapsed to four lines with **Read more**, so the ingredients are visible without scrolling far.

### State

```text
RecipesViewModel
  repository.recipes ───────┐
  preferences.searchParams ─┼─ combine ─▶ StateFlow<RecipesUiState> ─▶ content = Loading | List | Empty | Error
  refreshState ─────────────┘
  queryInput (text being typed, submitted on the keyboard's search action)

RecipeDetailViewModel
  repository.observeRecipe(id) + repository.observeIsFavorite(id) ─▶ Loading | NotFound | Success(recipe, isFavorite)

FavoritesViewModel
  repository.favorites + recentlyRemoved ─▶ FavoritesUiState (with undo)

JokeViewModel
  repository.lastJoke + requestState ─▶ JokeUiState
```

- On start, `RecipesViewModel` refreshes only if the cache is empty, so a relaunch shows the last results instantly without spending API quota. Changing filters or submitting a search always refreshes.
- Only one refresh runs at a time. A new search **cancels** the one in flight, so a slow, older response can never overwrite newer results.
- All flows use `stateIn(viewModelScope, WhileSubscribed(5_000), …)`, so work stops shortly after the screen leaves the foreground but survives configuration changes.

### Data

**Network.** `SpoonacularApi` (Retrofit 3 + kotlinx.serialization) has two endpoints: `recipes/complexSearch` (with `addRecipeInformation`, `addRecipeInstructions` and `fillIngredients`, 20 results per call) and `food/jokes/random`. Every DTO field is optional with a default, and unknown fields are ignored, so an unexpected response never crashes parsing. `ApiKeyInterceptor` adds the key as an `x-api-key` header, and the debug-only HTTP logger redacts it.

**Mapping.** `data/mapper/RecipeMappers.kt` turns DTOs into `Recipe`: HTML summaries become plain text with Jsoup, negative numbers are clamped, non-HTTP source URLs are dropped, duplicate ingredients and blank steps are removed.

**Database.** Room schema v1, exported to `app/schemas/`:

```text
cached_recipes                        favorite_recipes
├── id            INTEGER PK          ├── id            INTEGER PK
├── position      INTEGER (indexed)   ├── saved_at      INTEGER (indexed)
├── title, image_url, summary         ├── title, image_url, summary
├── ready_in_minutes, servings, likes ├── ready_in_minutes, servings, likes
├── source_name, source_url           ├── source_name, source_url
├── vegan, vegetarian, gluten_free,   ├── vegan, vegetarian, gluten_free,
│   dairy_free, very_healthy, cheap   │   dairy_free, very_healthy, cheap
├── ingredients   TEXT (JSON)         ├── ingredients   TEXT (JSON)
└── steps         TEXT (JSON)         └── steps         TEXT (JSON)
```

Both tables embed the same `RecipeColumns` class. `cached_recipes` holds exactly the last successful search and is replaced in one `@Transaction`, so observers never see a half-written list. `favorite_recipes` holds full snapshots, independent of the cache.

**Preferences.** `DataStoreUserPreferences` stores the search (meal type, diet, query) by API value, and the last joke. A missing meal type means "never chosen" (default: main course); an empty string means "any".

### Error model

```kotlin
sealed interface DataError {
    MissingApiKey   // no key at build time: no request is made
    InvalidApiKey   // HTTP 401/403
    QuotaExceeded   // HTTP 402/429 (Spoonacular's daily points)
    NoConnection    // IOException
    Timeout         // SocketTimeoutException / InterruptedIOException
    Server(code)    // other HTTP errors
    Unknown         // parsing errors and anything else
}
```

Repositories return `Outcome.Success` or `Outcome.Failure(DataError)` and never throw (except for coroutine cancellation). The UI maps each error to a message and an icon, and hides **Retry** for errors that retrying can't fix (missing or invalid key).

## Key decisions

| Decision | Why |
|---|---|
| **Offline-first, Room as the single source of truth** | The app works without a connection, a relaunch is instant, and the UI has one place to observe. v1 had the same idea but read the cache once and never again. |
| **Cache table and favorites table are separate** | Favorites must survive when the search results change. Storing a full snapshot (instead of a flag on the cache) keeps them viewable offline. |
| **Lists as JSON columns** | Ingredients and steps are always read together with their recipe and never queried on their own. A join table would add complexity without a benefit. |
| **API key as a header, from `local.properties` or an env var** | It keeps the key out of git and out of logged URLs. Defaulting to `""` lets fresh clones and CI build and run all tests without one, and the app explains what to do. |
| **Filters stored by API value** | v1 stored the chip's generated view ID, which can change between builds and then restores the wrong chip. |
| **Empty results are not an error** | "Nothing matches these filters" is a valid answer with its own empty state. v1 showed it as an error. |
| **Stateless screens + `…Route` wrappers** | Screens can be previewed, tested and screenshotted with plain data, without Hilt or ViewModels. |
| **Hilt** | Several ViewModels share repositories, Retrofit, Room and DataStore with different lifetimes. Hilt also makes it easy to swap in fakes for whole-app tests with `@TestInstallIn`. |
| **kotlinx.serialization instead of Gson** | Compile-time serializers, Kotlin defaults and nullability respected (Gson can put `null` into non-null Kotlin fields), and no reflection to keep for R8. |
| **20 results per search** | Each recipe with full information costs Spoonacular quota points. 20 is a full screen and a half and keeps the free plan usable. |
| **Screenshots rendered by tests** | Robolectric native graphics + Roborazzi render the real Compose UI on the JVM. README images come from live API data so they show real recipes; a sample-data copy of the same screens runs in CI to catch rendering crashes without a key. |
| **`minSdk 26`** | Covers the vast majority of active devices and allows `java.time` without desugaring. CI and tests explicitly cover Android 8.0 and 9. |

## Testing strategy

| Level | Tool | Example |
|---|---|---|
| Pure logic | JUnit + Truth | `RecipeMappersTest`: HTML to text, deduplication, defaults |
| Network | `MockWebServer` + the production Retrofit/Json setup | `SpoonacularApiTest`: query parameters, key header, lenient parsing |
| Database | Robolectric + in-memory Room | `RecipeDaoTest` on API 26, 28 and 36 |
| Repository | real Room + real Retrofit + `MockWebServer` | errors keep the cache, missing key makes no request |
| Preferences | real DataStore on a temp file | defaults, "any" filters |
| ViewModel | fakes + `kotlinx-coroutines-test` | loading, empty, error, cancellation, undo |
| UI | Compose UI tests on Robolectric | filters sheet, search, retry, snackbar, undo |
| Whole app | Hilt `@TestInstallIn` fakes + `MainActivity` | open → favorite → Favorites tab, on Android 8.0 and 9 |
| Screenshots | Roborazzi | sample-data renders on every run; README images and GIF from live data (opt-in) |
| Real device | Android 9 emulator in CI | install, launch, visit all tabs, fail on any crash |

The regular suite never calls the real Spoonacular API: everything uses `MockWebServer` or in-memory fakes, and sample-data screenshots use pictures drawn by `FoodArt`. The README images come from `LiveScreenshotTest` and `LiveDemoFlowTest`, which use the production Retrofit and Room code against the real API. They only run with `-PliveScreenshots` and a key, and are skipped in CI.

CI runs lint, all tests, a debug APK build and the emulator smoke test on every pull request ([`.github/workflows/ci.yml`](../.github/workflows/ci.yml)). When `master` changes, [`release.yml`](../.github/workflows/release.yml) reads `versionName` and, if tag `v<versionName>` doesn't exist yet, builds a minified release APK (signed with the debug key) and publishes it as a GitHub Release. Every Sunday [`weekly-promote.yml`](../.github/workflows/weekly-promote.yml) opens a PR from `develop` to `master`, runs CI on `develop` and merges the PR when it passes.

## What changed from v1

| Area | v1 | v2 |
|---|---|---|
| Build | AGP 4.0, Gradle 7.4, Groovy, kapt, jcenter + JitPack | AGP 9.5, Gradle 9.6, Kotlin DSL, version catalog, KSP |
| SDK | compile/target 34, min 23 | compile 37.2, target 37, min 26 |
| Package | `com.example.foody` | `com.adidimri.foody` |
| UI | Fragments, XML layouts, data binding, RecyclerView | Jetpack Compose, Material 3, Navigation Compose with type-safe routes |
| State | `LiveData`, `observeOnce`, manual cache-or-network decision in the Fragment | `StateFlow` UI state per screen, decisions in ViewModels |
| Network | Gson, key as a query parameter | kotlinx.serialization, key as a redacted header, typed errors |
| Storage | Whole response as one JSON row | Normalized recipe rows in API order + separate favorites table |
| Features | Recipe list and filter sheet (Favorites and Joke tabs were empty) | Search, pull to refresh, details with ingredients and steps, favorites, food joke, dark theme |
| Tests | Template tests only | 110 tests, including Android 8.0/9 runs and screenshots, plus opt-in live screenshot tests |
| CI/CD | None | GitHub Actions CI, Android 9 emulator, release pipeline |

### Bugs fixed

- **Crash on "navigate up".** `MainActivity` declared a local `navController` that shadowed the `lateinit` property, so `onSupportNavigateUp()` threw `UninitializedPropertyAccessException`.
- **Filters were ignored.** `applyQueries()` launched a DataStore collector and returned immediately, so requests used default or stale filters, and every call leaked another collector that never finished.
- **"Apply" did nothing visible.** The filter sheet saved the choice but never reloaded, and since a cache existed the app kept showing the first results forever.
- **HTTP errors reported as "Recipes not found".** `response.body()!!` was evaluated before checking `isSuccessful`, so a 401 or 500 threw a `NullPointerException` that the generic catch turned into the wrong message. The timeout check looked at `response.message()`, which never contains timeouts.
- **Wrong chip restored after an update.** Filters were stored as generated view IDs.
- **Raw HTML in summaries** (`<b>`, `<a href>`, `&amp;`).
- **Green text on non-vegan recipes.** The vegan color was applied but never reset on recycled rows.
- **Possible "multiple DataStores active" crash.** The DataStore delegate was declared inside an `@ActivityRetainedScoped` class, so a second instance could open the same file.
- **Leaked views.** `RecipesFragment` cleared its binding in `onDestroy` instead of `onDestroyView`.
- **Null values from the API** could end up in non-null Kotlin fields through Gson and crash later.
- **Full list redraws.** `DiffUtil` compared items by identity, so every update rebound every row.

> **Note:** v2 uses a new application ID (`com.adidimri.foody`) and a new database, so it installs alongside v1 rather than upgrading it.
