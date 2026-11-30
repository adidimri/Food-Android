package com.adidimri.foody.ui.favorites

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adidimri.foody.testing.FakeImagesRule
import com.adidimri.foody.testing.FakeRecipeRepository
import com.adidimri.foody.testing.TestData
import com.adidimri.foody.ui.theme.FoodyTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Screen + real ViewModel + fake repository, to cover the remove -> snackbar -> undo loop. */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp")
class FavoritesScreenTest {

    @get:Rule(order = 0)
    val images = FakeImagesRule()

    @get:Rule(order = 1)
    val composeRule = createComposeRule()

    private fun setContent(viewModel: FavoritesViewModel) {
        composeRule.setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            FoodyTheme {
                FavoritesScreen(
                    uiState = state,
                    onRecipeClick = {},
                    onRemove = viewModel::remove,
                    onUndo = viewModel::undoRemove,
                    onUndoDismissed = viewModel::onUndoDismissed,
                )
            }
        }
    }

    @Test
    fun empty_showsHint() {
        setContent(FavoritesViewModel(FakeRecipeRepository()))

        composeRule.onNodeWithTag("favorites_empty").assertIsDisplayed()
        composeRule.onNodeWithText("No favorites yet").assertIsDisplayed()
    }

    @Test
    fun remove_thenUndo_restoresTheRecipe() {
        val repository = FakeRecipeRepository(initialFavorites = listOf(TestData.pancakes))
        setContent(FavoritesViewModel(repository))

        composeRule.onNodeWithTag("remove_favorite_${TestData.pancakes.id}").performClick()
        composeRule.onNodeWithText("Removed from favorites").assertIsDisplayed()
        composeRule.onNodeWithTag("favorites_empty").assertIsDisplayed()

        composeRule.onNodeWithText("Undo").performClick()

        composeRule.onNodeWithText(TestData.pancakes.title).assertIsDisplayed()
        composeRule.waitForIdle()
        assertThat(composeRule.onNodeWithText("Removed from favorites").isNotDisplayedOrAbsent()).isTrue()
    }

    private fun androidx.compose.ui.test.SemanticsNodeInteraction.isNotDisplayedOrAbsent(): Boolean =
        runCatching { assertIsDisplayed() }.isFailure
}
