package com.adidimri.foody.ui.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adidimri.foody.MainActivity
import com.adidimri.foody.core.result.Outcome
import com.adidimri.foody.data.preferences.UserPreferences
import com.adidimri.foody.data.repository.JokeRepository
import com.adidimri.foody.data.repository.RecipeRepository
import com.adidimri.foody.di.RepositoryModule
import com.adidimri.foody.testing.FakeImagesRule
import com.adidimri.foody.testing.FakeJokeRepository
import com.adidimri.foody.testing.FakeRecipeRepository
import com.adidimri.foody.testing.FakeUserPreferences
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.UninstallModules
import com.adidimri.foody.testing.TestData
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The real app (MainActivity, navigation, Hilt-created ViewModels) with fake repositories,
 * on Android 8.0 (API 26) and Android 9 (API 28), the oldest versions it supports.
 */
@HiltAndroidTest
@UninstallModules(RepositoryModule::class)
@RunWith(AndroidJUnit4::class)
@Config(application = HiltTestApplication::class, sdk = [26, 28], qualifiers = "w411dp-h891dp")
class FoodyAppTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val images = FakeImagesRule()

    @get:Rule(order = 2)
    val composeRule = createAndroidComposeRule<MainActivity>()

    // In-memory fakes replace the real repositories for this test only.
    @BindValue
    @JvmField
    val recipeRepository: RecipeRepository = FakeRecipeRepository()

    @BindValue
    @JvmField
    val jokeRepository: JokeRepository = FakeJokeRepository().apply {
        results += Outcome.Success("Why did the tomato blush? Because it saw the salad dressing!")
        results += Outcome.Success("I'm on a seafood diet. I see food, and I eat it.")
    }

    @BindValue
    @JvmField
    val userPreferences: UserPreferences = FakeUserPreferences()

    @Test
    fun launch_loadsRecipes() {
        composeRule.onNodeWithText(TestData.shakshuka.title).assertIsDisplayed()
        composeRule.onNodeWithText("Main course").assertIsDisplayed()
    }

    @Test
    fun openRecipe_saveAsFavorite_showsUpInFavoritesTab() {
        composeRule.onNodeWithText(TestData.buddhaBowl.title).performClick()
        composeRule.onNodeWithTag("recipe_detail").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Add to favorites").performClick()
        composeRule.onNodeWithContentDescription("Remove from favorites").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithTag("tab_favorites").performClick()

        composeRule.onNodeWithTag("favorites_list").assertIsDisplayed()
        composeRule.onNodeWithText(TestData.buddhaBowl.title).assertIsDisplayed()
    }

    @Test
    fun recipeDetail_showsIngredientsAndSteps() {
        composeRule.onNodeWithText(TestData.shakshuka.title).performClick()

        composeRule.onNodeWithTag("recipe_detail").performScrollToNode(hasText("6 eggs"))
        composeRule.onNodeWithText("6 eggs").assertIsDisplayed()
        composeRule.onNodeWithTag("recipe_detail").performScrollToNode(hasText("Instructions"))
        composeRule.onNodeWithText("Instructions").assertIsDisplayed()
    }

    @Test
    fun jokeTab_loadsAJoke() {
        composeRule.onNodeWithTag("tab_joke").performClick()

        composeRule.onNodeWithTag("joke_text").assertIsDisplayed()
        composeRule.onNodeWithText("Another one").performClick()
        composeRule.onNodeWithText("seafood diet", substring = true).assertIsDisplayed()
    }

    @Test
    fun filters_canBeChangedFromTheSheet() {
        composeRule.onNodeWithTag("open_filters").performClick()
        composeRule.onNodeWithText("Dessert").performClick()
        composeRule.onNodeWithText("Apply").performClick()

        composeRule.waitUntil { composeRule.onAllNodes(hasTestTag("filter_sheet")).fetchSemanticsNodes().isEmpty() }
        composeRule.onNodeWithTag("meal_type_chip").assertIsDisplayed()
        composeRule.onNodeWithText("Dessert").assertIsDisplayed()
    }
}
