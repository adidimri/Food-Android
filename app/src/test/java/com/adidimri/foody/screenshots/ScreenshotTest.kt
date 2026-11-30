package com.adidimri.foody.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adidimri.foody.core.model.DietType
import com.adidimri.foody.core.model.MealType
import com.adidimri.foody.core.model.SearchParams
import com.adidimri.foody.core.result.DataError
import com.adidimri.foody.testing.FakeImagesRule
import com.adidimri.foody.testing.TestData
import com.adidimri.foody.ui.detail.RecipeDetailScreen
import com.adidimri.foody.ui.detail.RecipeDetailUiState
import com.adidimri.foody.ui.favorites.FavoritesScreen
import com.adidimri.foody.ui.favorites.FavoritesUiState
import com.adidimri.foody.ui.joke.JokeScreen
import com.adidimri.foody.ui.joke.JokeUiState
import com.adidimri.foody.ui.recipes.RecipesScreen
import com.adidimri.foody.ui.recipes.RecipesUiState
import com.adidimri.foody.ui.theme.FoodyTheme
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the real screens with hand-written sample data on the JVM (Robolectric native
 * graphics), with no network. Runs in CI on every build to catch rendering crashes; when
 * recording, images go to app/build/screenshots/sample for review. The README images come
 * from [LiveScreenshotTest] instead.
 */
@OptIn(ExperimentalRoborazziApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = Screenshots.QUALIFIERS)
class ScreenshotTest {

    @get:Rule(order = 0)
    val images = FakeImagesRule()

    @get:Rule(order = 1)
    val composeRule = createComposeRule()

    private val listState = RecipesUiState(
        recipes = TestData.all,
        params = SearchParams(MealType.MAIN_COURSE, null),
        isLoadingCache = false,
    )

    private fun capture(name: String, darkTheme: Boolean = false, content: @Composable () -> Unit) {
        composeRule.setContent { FoodyTheme(darkTheme = darkTheme) { content() } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage(Screenshots.sample(name))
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

    @Test
    fun recipes() = capture("recipes") { Recipes(listState) }

    @Test
    fun recipesDark() = capture("recipes_dark", darkTheme = true) { Recipes(listState) }

    @Test
    fun filters() {
        composeRule.setContent {
            FoodyTheme { Recipes(listState.copy(params = SearchParams(MealType.BREAKFAST, DietType.VEGETARIAN)), showFilters = true) }
        }
        composeRule.waitForIdle()
        // The bottom sheet lives in its own window, so capture the whole screen.
        captureScreenRoboImage(Screenshots.sample("filters"))
    }

    @Test
    fun details() = capture("details") {
        RecipeDetailScreen(
            uiState = RecipeDetailUiState.Success(TestData.shakshuka, isFavorite = true),
            onBack = {},
            onToggleFavorite = {},
            onOpenSource = {},
            onShare = {},
        )
    }

    @Test
    fun favorites() = capture("favorites") {
        FavoritesScreen(
            uiState = FavoritesUiState(favorites = listOf(TestData.buddhaBowl, TestData.pancakes), isLoading = false),
            onRecipeClick = {},
            onRemove = {},
            onUndo = {},
            onUndoDismissed = {},
        )
    }

    @Test
    fun joke() = capture("joke") {
        JokeScreen(
            uiState = JokeUiState(joke = "Why did the tomato blush? Because it saw the salad dressing!", isLoading = false),
            onNewJoke = {},
            onShare = {},
        )
    }

    @Test
    fun missingApiKey() = capture("missing_api_key") {
        Recipes(RecipesUiState(isLoadingCache = false, error = DataError.MissingApiKey))
    }
}
