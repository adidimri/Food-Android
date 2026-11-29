package com.adidimri.foody.ui.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adidimri.foody.testing.FakeImagesRule
import com.adidimri.foody.testing.TestData
import com.adidimri.foody.ui.theme.FoodyTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
// Native graphics give real text measurement, needed to detect an overflowing summary.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp")
class RecipeDetailScreenTest {

    @get:Rule(order = 0)
    val images = FakeImagesRule()

    @get:Rule(order = 1)
    val composeRule = createComposeRule()

    private var favoriteToggles = 0
    private var openedUrl: String? = null

    private fun setContent(state: RecipeDetailUiState) {
        composeRule.setContent {
            FoodyTheme {
                RecipeDetailScreen(
                    uiState = state,
                    onBack = {},
                    onToggleFavorite = { favoriteToggles++ },
                    onOpenSource = { openedUrl = it },
                    onShare = {},
                )
            }
        }
    }

    @Test
    fun showsStatsBadgesAndSummary() {
        setContent(RecipeDetailUiState.Success(TestData.buddhaBowl, isFavorite = false))

        composeRule.onNodeWithText(TestData.buddhaBowl.title).assertIsDisplayed()
        composeRule.onNodeWithText("1290").assertIsDisplayed()
        composeRule.onNodeWithText("Vegan").assertIsDisplayed()
        composeRule.onNodeWithText("Dairy free").assertIsDisplayed()
    }

    @Test
    fun listsIngredientsAndNumberedSteps_andOpensTheSource() {
        setContent(RecipeDetailUiState.Success(TestData.shakshuka, isFavorite = false))

        composeRule.onNodeWithTag("recipe_detail").performScrollToNode(hasText("Ingredients (7)"))
        composeRule.onNodeWithTag("recipe_detail").performScrollToNode(hasText("100 g feta, crumbled"))
        composeRule.onNodeWithTag("recipe_detail").performScrollToNode(hasText(TestData.shakshuka.steps.last()))
        composeRule.onNodeWithTag("recipe_detail").performScrollToNode(hasText("Open full recipe"))
        composeRule.onNodeWithText("Open full recipe").performClick()

        assertThat(openedUrl).isEqualTo(TestData.shakshuka.sourceUrl)
    }

    @Test
    fun favoriteButton_reflectsStateAndToggles() {
        setContent(RecipeDetailUiState.Success(TestData.shakshuka, isFavorite = true))

        composeRule.onNodeWithContentDescription("Remove from favorites").performClick()
        assertThat(favoriteToggles).isEqualTo(1)
    }

    @Test
    fun notFound_explainsWhy() {
        setContent(RecipeDetailUiState.NotFound)

        composeRule.onNodeWithText("This recipe is no longer available offline.").assertIsDisplayed()
        composeRule.onNodeWithTag("favorite_button").assertDoesNotExist()
    }

    @Test
    fun longSummary_isCollapsedUntilReadMore() {
        val long = List(20) { "This sentence makes the summary much longer than four lines." }.joinToString(" ")
        setContent(RecipeDetailUiState.Success(TestData.shakshuka.copy(summary = long), isFavorite = false))

        composeRule.onNodeWithText("Read more").performClick()
        composeRule.onNodeWithTag("recipe_detail").performScrollToNode(hasText("Show less"))
        composeRule.onNodeWithText("Show less").assertIsDisplayed()
    }

    @Test
    fun shortSummary_hasNoReadMore() {
        setContent(RecipeDetailUiState.Success(TestData.pastaPomodoro, isFavorite = false))

        composeRule.onNodeWithText("Read more").assertDoesNotExist()
    }
}
