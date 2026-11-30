package com.adidimri.foody.screenshots

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adidimri.foody.MainActivity
import com.adidimri.foody.data.local.FoodyDatabase
import com.adidimri.foody.data.preferences.UserPreferences
import com.adidimri.foody.data.repository.JokeRepository
import com.adidimri.foody.data.repository.RecipeRepository
import com.adidimri.foody.di.RepositoryModule
import com.adidimri.foody.testing.FakeUserPreferences
import com.adidimri.foody.testing.LiveApi
import com.adidimri.foody.testing.LiveImagesRule
import com.adidimri.foody.testing.inMemoryDatabase
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import dagger.hilt.android.testing.UninstallModules
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Drives the real app against the real Spoonacular API and captures a frame per step.
 * `scripts/make_demo_gif.py` turns the frames into docs/demo.gif. Opt-in (-PliveScreenshots).
 */
@OptIn(ExperimentalRoborazziApi::class)
@HiltAndroidTest
@UninstallModules(RepositoryModule::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = HiltTestApplication::class, sdk = [36], qualifiers = Screenshots.QUALIFIERS)
class LiveDemoFlowTest {

    // Skip before the activity starts (and makes its first request) when live mode is off.
    @get:Rule(order = 0)
    val liveOnly = TestRule { base, _ ->
        object : org.junit.runners.model.Statement() {
            override fun evaluate() {
                LiveApi.assumeEnabled()
                // Pre-pick a clean joke; the Joke tab shows a saved joke without fetching.
                runBlocking { preferences.saveLastJoke(LiveApi.portfolioJoke) }
                base.evaluate()
            }
        }
    }

    @get:Rule(order = 1)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 2)
    val images = LiveImagesRule()

    @get:Rule(order = 3)
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val database: FoodyDatabase = inMemoryDatabase()
    private val preferences = FakeUserPreferences()

    @BindValue
    @JvmField
    val recipeRepository: RecipeRepository = LiveApi.recipeRepository(database)

    @BindValue
    @JvmField
    val jokeRepository: JokeRepository = LiveApi.jokeRepository(preferences)

    @BindValue
    @JvmField
    val userPreferences: UserPreferences = preferences

    private var frame = 0

    @After
    fun tearDown() = database.close()

    private fun frame() {
        composeRule.waitForIdle()
        captureScreenRoboImage(Screenshots.demoFrame(++frame))
    }

    private val recipeCard = SemanticsMatcher("is a recipe card") { node ->
        node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("recipe_card_") == true
    }

    /** Test tags of the recipe cards on screen, read from the UI (never block on the database here). */
    private fun cardTags(): List<String> =
        composeRule.onAllNodes(recipeCard).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }

    private fun waitFor(matcher: SemanticsMatcher) =
        composeRule.waitUntil(30_000) { composeRule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    private fun waitForList(previous: List<String> = emptyList()) {
        composeRule.waitUntil(60_000) { cardTags().let { it.isNotEmpty() && it != previous } }
    }

    @Test
    fun mainFlow() {
        waitForList()
        frame()

        // Filter for vegetarian breakfasts.
        val before = cardTags()
        composeRule.onNodeWithTag("open_filters").performClick()
        frame()
        composeRule.onNodeWithText("Breakfast").performClick()
        composeRule.onNodeWithText("Vegetarian").performClick()
        frame()
        composeRule.onNodeWithText("Apply").performClick()
        waitForList(previous = before)
        frame()

        // Open the first result and save it.
        composeRule.onNodeWithTag(cardTags().first()).performClick()
        waitFor(hasTestTag("recipe_detail"))
        frame()
        composeRule.onNodeWithContentDescription("Add to favorites").performClick()
        waitFor(hasContentDescription("Remove from favorites"))
        frame()

        // It shows up in Favorites.
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithTag("tab_favorites").performClick()
        waitFor(hasTestTag("favorites_list"))
        frame()

        // And a real food joke to finish.
        composeRule.onNodeWithTag("tab_joke").performClick()
        waitFor(hasTestTag("joke_text"))
        frame()
    }
}
