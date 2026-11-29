package com.adidimri.foody.ui.joke

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adidimri.foody.core.result.DataError
import com.adidimri.foody.ui.theme.FoodyTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JokeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var requests = 0
    private var shared: String? = null

    private fun setContent(state: JokeUiState) {
        composeRule.setContent {
            FoodyTheme { JokeScreen(uiState = state, onNewJoke = { requests++ }, onShare = { shared = it }) }
        }
    }

    @Test
    fun showsTheJoke_andCanShareAndRequestAnother() {
        setContent(JokeUiState(joke = "Lettuce celebrate!", isLoading = false))

        composeRule.onNodeWithText("Lettuce celebrate!", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Another one").performClick()
        composeRule.onNodeWithText("Share").performClick()

        assertThat(requests).isEqualTo(1)
        assertThat(shared).isEqualTo("Lettuce celebrate!")
    }

    @Test
    fun error_isShownBelowTheLastJoke() {
        setContent(JokeUiState(joke = "Old joke", isLoading = false, error = DataError.Timeout))

        composeRule.onNodeWithText("Old joke", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("joke_error").assertIsDisplayed()
    }

    @Test
    fun whileLoading_theButtonIsDisabled() {
        setContent(JokeUiState(joke = null, isLoading = true))

        composeRule.onNodeWithText("Another one").assertIsNotEnabled()
        composeRule.onNodeWithText("Share").assertDoesNotExist()
    }
}
