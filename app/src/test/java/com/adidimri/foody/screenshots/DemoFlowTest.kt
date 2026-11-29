package com.adidimri.foody.screenshots

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adidimri.foody.MainActivity
import com.adidimri.foody.testing.FakeImagesRule
import com.adidimri.foody.testing.FakeRecipeRepository
import com.adidimri.foody.testing.TestData
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import javax.inject.Inject

/**
 * Drives the real app (fake repositories) through the main flow and captures a frame per step.
 * `scripts/make_demo_gif.py` turns the frames into docs/demo.gif.
 */
@HiltAndroidTest
@OptIn(ExperimentalRoborazziApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = HiltTestApplication::class, sdk = [36], qualifiers = Screenshots.QUALIFIERS)
class DemoFlowTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val images = FakeImagesRule()

    @get:Rule(order = 2)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var recipes: FakeRecipeRepository

    private var frame = 0

    private fun frame() {
        composeRule.waitForIdle()
        captureScreenRoboImage(Screenshots.demoFrame(++frame))
    }

    @Test
    fun mainFlow() {
        hiltRule.inject()
        composeRule.onNodeWithText(TestData.shakshuka.title).assertIsDisplayed()
        frame()

        // Filter for vegetarian breakfasts.
        recipes.refreshResult = FakeRecipeRepository.Result.Recipes(listOf(TestData.pancakes, TestData.buddhaBowl, TestData.shakshuka))
        composeRule.onNodeWithTag("open_filters").performClick()
        frame()
        composeRule.onNodeWithText("Breakfast").performClick()
        composeRule.onNodeWithText("Vegetarian").performClick()
        frame()
        composeRule.onNodeWithText("Apply").performClick()
        frame()

        // Open a recipe and save it.
        composeRule.onNodeWithText(TestData.pancakes.title).performClick()
        frame()
        composeRule.onNodeWithContentDescription("Add to favorites").performClick()
        frame()

        // It shows up in Favorites.
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithTag("tab_favorites").performClick()
        frame()

        // And a joke to finish.
        composeRule.onNodeWithTag("tab_joke").performClick()
        frame()
    }
}
