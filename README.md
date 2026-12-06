<div align="center">

# Foody

**A recipe finder that keeps working offline.** Search thousands of recipes by meal and diet, read the ingredients and steps, and save favorites that stay on your phone.

<!-- showcase:badges:start -->
[![CI](https://github.com/adidimri/Food-Android/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/adidimri/Food-Android/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/adidimri/Food-Android)](https://github.com/adidimri/Food-Android/releases/latest)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-26-3DDC84?logo=android&logoColor=white)
![Target SDK](https://img.shields.io/badge/targetSdk-37-3DDC84?logo=android&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![License](https://img.shields.io/badge/license-Apache--2.0-blue)
![Last commit](https://img.shields.io/github/last-commit/adidimri/Food-Android/develop)
<!-- showcase:badges:end -->

<img src="docs/demo.gif" width="300" alt="Demo: filtering for vegetarian breakfasts, opening a recipe, saving it to favorites and reading a food joke">

</div>

## Screenshots

| Recipes | Filters | Recipe details | Favorites |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/recipes.png" width="200"> | <img src="docs/screenshots/filters.png" width="200"> | <img src="docs/screenshots/details.png" width="200"> | <img src="docs/screenshots/favorites.png" width="200"> |

| Food joke | Dark theme | No API key configured |
|:---:|:---:|:---:|
| <img src="docs/screenshots/joke.png" width="200"> | <img src="docs/screenshots/recipes_dark.png" width="200"> | <img src="docs/screenshots/missing_api_key.png" width="200"> |

> The screenshots and the GIF are rendered by tests from the real Compose UI with **live data from the Spoonacular API** (see [Testing](#testing)), so they always match the code. Recipe photos belong to their original sources via Spoonacular.

## Features

- **Search and filter.** Search by keyword and narrow results by meal type (main course, dessert, breakfast, …) and diet (vegan, ketogenic, gluten free, …). Filters are remembered between launches.
- **Offline first.** The last search is cached in a Room database and shown instantly on the next launch, even without a connection. Pull to refresh fetches new results.
- **Recipe details.** A large photo, cooking time, servings, likes, diet badges, a readable summary (collapsed, with **Read more**), the full ingredient list and numbered steps (when Spoonacular provides them), plus buttons to open the original recipe in a Custom Tab or share it.
- **Favorites.** Save any recipe with the heart button. Favorites are stored as full copies, so they open offline even after the search results change. Removing one offers **Undo**.
- **Food joke.** A random food joke from Spoonacular, kept for offline use, with a share button.
- **Clear loading, empty and error states.** Shimmer placeholders while loading; specific messages for no connection, timeouts, an exhausted API quota, a rejected key or a missing key. If cached recipes are on screen, errors appear as a snackbar instead of replacing them.
- **Material 3** with light and dark themes and edge-to-edge layout.

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin 2.4, Coroutines and Flow |
| UI | Jetpack Compose, Material 3, Navigation Compose with type-safe routes, Coil 3 for images |
| Architecture | MVVM + Repository, unidirectional data flow with `StateFlow`, offline-first (Room is the single source of truth) |
| Dependency injection | Hilt (KSP) |
| Networking | Retrofit 3, OkHttp 5, kotlinx.serialization |
| Persistence | Room 2.8 with an exported schema, DataStore Preferences |
| Testing | JUnit 4, Truth, kotlinx-coroutines-test, MockWebServer, Robolectric, Compose UI tests, Hilt testing, Roborazzi |
| Build | Gradle 9.6 (Kotlin DSL), AGP 9.5, version catalog, KSP, R8 minification |
| CI/CD | GitHub Actions: lint, tests, APK and an Android 9 emulator smoke test on every PR; each new `versionName` on `master` publishes an APK; a weekly job promotes `develop` to `master` when CI passes |

## Architecture

```mermaid
flowchart LR
    subgraph UI["UI (Compose)"]
        S[Screens] -- events --> VM[ViewModels]
        VM -- StateFlow&lt;UiState&gt; --> S
    end
    subgraph Data
        R[RecipeRepository] --> DAO[RecipeDao] --> DB[(Room)]
        R --> API[SpoonacularApi] --> NET((Spoonacular))
        J[JokeRepository] --> API
        P[UserPreferences] --> DS[(DataStore)]
    end
    VM --> R
    VM --> J
    VM --> P
```

- **Screens only render state.** Each screen is a stateless composable (`RecipesScreen(uiState, onX…)`) wrapped by a small `…Route` that connects it to its Hilt `ViewModel`. That makes every screen easy to preview, test and screenshot.
- **Room is the single source of truth.** The UI never shows network responses directly. A refresh writes the results to Room, and the list updates because it observes the database. Offline support comes for free.
- **Errors are data.** Network failures become a small `DataError` type (missing key, invalid key, quota, no connection, timeout, server, unknown), which each screen turns into the right message.
- **Testable by design.** ViewModels depend on interfaces (`RecipeRepository`, `JokeRepository`, `UserPreferences`), so tests use in-memory fakes; the whole app can run under Hilt with those fakes swapped in.

More detail, including the data flow, database schema and key design decisions, is in **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)**.

## Getting started

### Download

Grab the latest APK from the **[Releases](https://github.com/adidimri/Food-Android/releases)** page and install it on any device running Android 8.0 (API 26) or newer. Every pull request is also smoke-tested on an **Android 9 emulator** in CI.

### Build from source

**Prerequisites**

- [Android Studio](https://developer.android.com/studio) (a recent stable version that supports AGP 9.5), or the command-line tools
- JDK 17 or newer (Android Studio ships one)
- Android SDK Platform 37 (Android Studio installs it on first sync)
- A free **Spoonacular API key** (optional for building and testing, needed to load real recipes)

**1. Get an API key**

Sign up at [spoonacular.com/food-api](https://spoonacular.com/food-api/console#Dashboard) and copy your key from the console. The free plan has a daily quota, which is plenty for trying the app.

**2. Add it to `local.properties`**

```properties
# local.properties (in the project root, never committed)
SPOONACULAR_API_KEY=your-key-here
```

Alternatively, set a `SPOONACULAR_API_KEY` environment variable. The key is compiled into `BuildConfig` and sent as an `x-api-key` header. Without a key the app still builds and runs, and the Recipes tab explains how to add one.

**3. Build and run**

```bash
git clone https://github.com/adidimri/Food-Android.git
cd Food-Android
./gradlew assembleDebug        # APK in app/build/outputs/apk/debug/
./gradlew installDebug         # or install straight to a connected device / emulator
```

Or open the folder in Android Studio and press **Run**.

## Using the app

1. The **Recipes** tab loads main courses on first launch. Type in the search field and press the search key to look for something specific.
2. Tap the **filter icon** (or one of the filter chips) to choose a meal type and diet, then **Apply**.
3. **Pull down** on the list to refresh it.
4. Tap a recipe to see its details. Use **Open full recipe** for the original page, the **share** icon to send it, and the **heart** to save it.
5. The **Favorites** tab lists everything you saved, newest first. Tap the heart to remove one, and **Undo** if that was a mistake.
6. The **Joke** tab shows a random food joke. Tap **Another one** for a new one.

## Testing

```bash
./gradlew testDebugUnitTest    # 110 tests: data layer, ViewModels, Room, Compose UI, Android 8.0/9
./gradlew lintDebug
```

The regular suite (and CI) never talks to the real Spoonacular API: network tests use OkHttp's `MockWebServer` and everything else uses in-memory fakes. Only the opt-in live screenshot tests below call the real API.

| Suite | What it covers |
|---|---|
| `RecipeMappersTest` | HTML summaries to plain text, null handling, duplicate ingredients, steps, database round-trip |
| `ErrorMappingTest` | HTTP codes and I/O exceptions to `DataError` |
| `SpoonacularApiTest` | the real Retrofit setup against `MockWebServer`: query parameters, key header, lenient JSON parsing |
| `OfflineFirstRecipeRepositoryTest` | real Room + Retrofit: cache replacement, failed refresh keeps the cache, missing key makes no request, favorites survive refreshes |
| `RecipeDaoTest` | SQL on an in-memory database on Android 8.0, 9 and 16 (API 26, 28, 36) |
| `DataStoreUserPreferencesTest` | defaults, "any" filters, trimming, last joke |
| `RecipesViewModelTest` and three more ViewModel suites | loading, error, empty and content states, filters, search, cancellation, favorites, undo |
| `RecipesScreenTest`, `RecipeDetailScreenTest`, `FavoritesScreenTest`, `JokeScreenTest` | Compose UI behaviour of every screen |
| `FoodyAppTest` | the whole app (MainActivity, navigation, Hilt ViewModels) with fake repositories on **Android 8.0 (API 26) and Android 9 (API 28)** |
| `ScreenshotTest` | renders every screen with sample data on every run, catching rendering crashes |
| `LiveScreenshotTest`, `LiveDemoFlowTest` | opt-in (`-PliveScreenshots`): the README images and GIF from real Spoonacular data, skipped otherwise |

**Regenerating the screenshots and GIF** (needs `SPOONACULAR_API_KEY` and Python 3 with Pillow; uses a few API points):

```bash
./scripts/record_screenshots.sh
```

This runs `./gradlew :app:recordRoborazziDebug -PliveScreenshots` for the live screenshot tests and then `scripts/make_demo_gif.py`.

## Project structure

```text
app/src/main/java/com/adidimri/foody/
├── FoodyApp.kt, MainActivity.kt   # Hilt application (+ Coil image loader) and the single activity
├── core/
│   ├── model/        # Recipe, Ingredient, SearchParams, MealType, DietType
│   └── result/       # Outcome and DataError
├── data/
│   ├── remote/       # SpoonacularApi (Retrofit), DTOs, API key interceptor, error mapping
│   ├── local/        # Room: entities, RecipeDao, FoodyDatabase, converters
│   ├── preferences/  # DataStore-backed UserPreferences
│   ├── mapper/       # DTO -> domain -> entity mappers
│   └── repository/   # RecipeRepository / JokeRepository and their implementations
├── di/               # Hilt modules
└── ui/
    ├── FoodyApp.kt   # Scaffold, bottom navigation and NavHost
    ├── navigation/   # Type-safe routes
    ├── recipes/      # List, search, filter sheet, ViewModel
    ├── detail/       # Recipe details, ViewModel
    ├── favorites/    # Favorites, ViewModel
    ├── joke/         # Food joke, ViewModel
    ├── components/   # Recipe card, image, shimmer, badges, empty/error states
    └── theme/        # Material 3 theme
app/schemas/          # Exported Room schema
docs/                 # Architecture notes, screenshots, demo GIF
scripts/              # Screenshot/GIF generation and the emulator smoke test
.github/workflows/    # CI and release pipelines
```

## Roadmap

- Paging for longer result lists (the API returns 20 recipes per search to save quota)
- Similar recipes and nutrition information on the details screen
- Tablet and foldable layouts (list and details side by side)
- Material You dynamic color as a user setting (already supported by the theme)
- Baseline profile for faster startup

## Credits

- Recipe data, images and jokes are provided by the **[Spoonacular API](https://spoonacular.com/food-api)**. Foody is not affiliated with Spoonacular, and recipes belong to their original authors, which the app links to.
- Icons are from [Material Symbols](https://fonts.google.com/icons) (Apache-2.0).
- This project is based on the Udemy course
**"Modern Food Recipes App - Android Development with Kotlin"**
by [Stefan Jovanovic](https://www.udemy.com/user/432ccf97-0b71-49ed-bb6f-2fe606116148/).

> Note: The course is no longer available on Udemy.

The app architecture and core features follow the course material.

## License

[Apache License 2.0](LICENSE)
