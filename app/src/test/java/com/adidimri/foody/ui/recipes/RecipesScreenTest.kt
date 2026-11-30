package com.adidimri.foody.ui.recipes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adidimri.foody.core.model.DietType
import com.adidimri.foody.core.model.MealType
import com.adidimri.foody.core.model.SearchParams
import com.adidimri.foody.core.result.DataError
import com.adidimri.foody.testing.FakeImagesRule
import com.adidimri.foody.testing.TestData
import com.adidimri.foody.ui.theme.FoodyTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp")
class RecipesScreenTest {

    @get:Rule(order = 0)
    val images = FakeImagesRule()

    @get:Rule(order = 1)
    val composeRule = createComposeRule()

    private var clickedId: Int? = null
    private var appliedFilters: Pair<MealType?, DietType?>? = null
    private var searched = false
    private var retried = false

    private fun setContent(state: RecipesUiState, query: String = "") {
        composeRule.setContent {
            var input by remember { mutableStateOf(query) }
            FoodyTheme {
                RecipesScreen(
                    uiState = state,
                    queryInput = input,
                    onQueryInputChange = { input = it },
                    onSearch = { searched = true },
                    onClearQuery = { input = "" },
                    onRefresh = { retried = true },
                    onApplyFilters = { meal, diet -> appliedFilters = meal to diet },
                    onRecipeClick = { clickedId = it },
                    onErrorMessageShown = {},
                )
            }
        }
    }

    @Test
    fun list_showsRecipes_andOpensOneOnClick() {
        setContent(RecipesUiState(recipes = TestData.all, isLoadingCache = false))

        composeRule.onNodeWithText(TestData.shakshuka.title).assertIsDisplayed()
        composeRule.onNodeWithText("30 min").assertIsDisplayed()
        composeRule.onNodeWithText(TestData.buddhaBowl.title).performClick()

        assertThat(clickedId).isEqualTo(TestData.buddhaBowl.id)
    }

    @Test
    fun loading_showsShimmerPlaceholders() {
        setContent(RecipesUiState(isLoadingCache = false, isRefreshing = true))

        composeRule.onNodeWithTag("recipes_loading").assertIsDisplayed()
    }

    @Test
    fun empty_offersToChangeFilters() {
        setContent(RecipesUiState(isLoadingCache = false))

        composeRule.onNodeWithText("No recipes found").assertIsDisplayed()
        composeRule.onNodeWithText("Change filters").performClick()
        composeRule.onNodeWithTag("filter_sheet").assertIsDisplayed()
    }

    @Test
    fun retryableError_showsRetry() {
        setContent(RecipesUiState(isLoadingCache = false, error = DataError.NoConnection))

        composeRule.onNodeWithText("No internet connection.").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").performClick()
        assertThat(retried).isTrue()
    }

    @Test
    fun missingApiKey_explainsHowToFixIt_withoutRetry() {
        setContent(RecipesUiState(isLoadingCache = false, error = DataError.MissingApiKey))

        composeRule.onNodeWithText("SPOONACULAR_API_KEY", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Retry").assertDoesNotExist()
    }

    @Test
    fun errorWithCachedRecipes_isShownAsSnackbar_andKeepsTheList() {
        setContent(
            RecipesUiState(
                recipes = TestData.all,
                isLoadingCache = false,
                error = DataError.QuotaExceeded,
                showErrorMessage = true,
            ),
        )

        composeRule.onNodeWithText("Daily Spoonacular quota reached. Try again tomorrow.").assertIsDisplayed()
        composeRule.onNodeWithText(TestData.shakshuka.title).assertIsDisplayed()
    }

    @Test
    fun filterChips_reflectTheCurrentParams() {
        setContent(RecipesUiState(params = SearchParams(MealType.DESSERT, DietType.VEGAN), isLoadingCache = false))

        composeRule.onNodeWithText("Dessert").assertIsDisplayed()
        composeRule.onNodeWithText("Vegan").assertIsDisplayed()
    }

    @Test
    fun filterSheet_appliesTheSelection() {
        setContent(RecipesUiState(recipes = TestData.all, isLoadingCache = false))

        composeRule.onNodeWithTag("open_filters").performClick()
        composeRule.onNodeWithText("Breakfast").performClick()
        composeRule.onNodeWithText("Vegetarian").performClick()
        composeRule.onNodeWithText("Apply").performClick()

        assertThat(appliedFilters).isEqualTo(MealType.BREAKFAST to DietType.VEGETARIAN)
    }

    @Test
    fun search_submitsFromTheKeyboard() {
        setContent(RecipesUiState(recipes = TestData.all, isLoadingCache = false))

        composeRule.onNodeWithTag("search_field").performTextInput("curry")
        composeRule.onNodeWithTag("search_field").performImeAction()

        assertThat(searched).isTrue()
        composeRule.onNodeWithText("curry").assertIsDisplayed()
    }
}
