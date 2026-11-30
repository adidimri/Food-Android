package com.adidimri.foody.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adidimri.foody.core.model.DietType
import com.adidimri.foody.core.model.MealType
import com.adidimri.foody.core.model.Recipe
import com.adidimri.foody.core.model.SearchParams
import com.adidimri.foody.core.result.DataError
import com.adidimri.foody.core.result.Outcome
import com.adidimri.foody.data.local.FoodyDatabase
import com.adidimri.foody.testing.LiveApi
import com.adidimri.foody.testing.LiveImagesRule
import com.adidimri.foody.testing.inMemoryDatabase
import com.adidimri.foody.ui.detail.RecipeDetailScreen
import com.adidimri.foody.ui.detail.RecipeDetailUiState
import com.adidimri.foody.ui.favorites.FavoritesScreen
import com.adidimri.foody.ui.favorites.FavoritesUiState
import com.adidimri.foody.ui.joke.JokeScreen
import com.adidimri.foody.ui.joke.JokeUiState
import com.adidimri.foody.ui.recipes.RecipesScreen
import com.adidimri.foody.ui.recipes.RecipesUiState
import com.adidimri.foody.ui.theme.FoodyTheme
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * README screenshots rendered from **real Spoonacular data** (recipes, photos and a joke),
 * through the production Retrofit and Room code. Opt-in only:
 *
 *     ./gradlew :app:recordRoborazziDebug --tests '*LiveScreenshotTest*' -PliveScreenshots
 *
 * Needs SPOONACULAR_API_KEY (local.properties or env) and uses a few API points per run.
 * Skipped in normal builds and in CI.
 */
@OptIn(ExperimentalRoborazziApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = Screenshots.QUALIFIERS)
class LiveScreenshotTest {

    @get:Rule(order = 0)
    val images = LiveImagesRule()

    @get:Rule(order = 1)
    val composeRule = createComposeRule()

    private lateinit var database: FoodyDatabase

    @Before
    fun setUp() {
        LiveApi.assumeEnabled()
        database = inMemoryDatabase()
    }

    @After
    fun tearDown() {
        if (::database.isInitialized) database.close()
    }

    private fun search(params: SearchParams): List<Recipe> = runBlocking {
        val repository = LiveApi.recipeRepository(database)
        val result = repository.refresh(params)
        assertThat(result).isInstanceOf(Outcome.Success::class.java)
        repository.recipes.first()
    }

    private fun capture(name: String, darkTheme: Boolean = false, content: @Composable () -> Unit) {
        composeRule.setContent { FoodyTheme(darkTheme = darkTheme) { content() } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage(Screenshots.readme(name))
    }

    @Composable
    private fun Recipes(state: RecipesUiState, showFilters: Boolean = false) = RecipesScreen(
        uiState = state,
        queryInput = state.params.query,
        onQueryInputChange = {},
        onSearch = {},
        onClearQuery = {},
        onRefresh = {},
        onApplyFilters = { _, _ -> },
        onRecipeClick = {},
        onErrorMessageShown = {},
        initiallyShowFilters = showFilters,
    )

    private fun mainCourses(): RecipesUiState {
        val params = SearchParams(MealType.MAIN_COURSE, null)
        return RecipesUiState(recipes = search(params), params = params, isLoadingCache = false)
    }

    @Test
    fun recipes() {
        val state = mainCourses()
        capture("recipes") { Recipes(state) }
    }

    @Test
    fun recipesDark() {
        val state = mainCourses()
        capture("recipes_dark", darkTheme = true) { Recipes(state) }
    }

    @Test
    fun filters() {
        val params = SearchParams(MealType.BREAKFAST, DietType.VEGETARIAN)
        val state = RecipesUiState(recipes = search(params), params = params, isLoadingCache = false)
        composeRule.setContent { FoodyTheme { Recipes(state, showFilters = true) } }
        composeRule.waitForIdle()
        captureScreenRoboImage(Screenshots.readme("filters"))
    }

    @Test
    fun details() {
        // The richest recipe makes the best example: most steps, then most ingredients.
        val recipe = search(SearchParams(MealType.MAIN_COURSE, null))
            .filter { it.imageUrl != null && it.summary.isNotEmpty() }
            .maxWith(compareBy({ it.steps.size.coerceAtMost(6) }, { it.ingredients.size }))
        capture("details") {
            RecipeDetailScreen(
                uiState = RecipeDetailUiState.Success(recipe, isFavorite = true),
                onBack = {},
                onToggleFavorite = {},
                onOpenSource = {},
                onShare = {},
            )
        }
    }

    @Test
    fun favorites() {
        val saved = search(SearchParams(MealType.DESSERT, null)).filter { it.imageUrl != null }.take(3)
        capture("favorites") {
            FavoritesScreen(
                uiState = FavoritesUiState(favorites = saved, isLoading = false),
                onRecipeClick = {},
                onRemove = {},
                onUndo = {},
                onUndoDismissed = {},
            )
        }
    }

    @Test
    fun joke() {
        val text = LiveApi.portfolioJoke
        capture("joke") { JokeScreen(uiState = JokeUiState(joke = text, isLoading = false), onNewJoke = {}, onShare = {}) }
    }

    @Test
    fun missingApiKey() = capture("missing_api_key") {
        Recipes(RecipesUiState(isLoadingCache = false, error = DataError.MissingApiKey))
    }
}
