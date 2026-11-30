package com.adidimri.foody.testing

import com.adidimri.foody.BuildConfig
import com.adidimri.foody.data.local.FoodyDatabase
import com.adidimri.foody.data.remote.ApiConfig
import com.adidimri.foody.data.remote.ApiKeyInterceptor
import com.adidimri.foody.data.repository.DefaultJokeRepository
import com.adidimri.foody.data.repository.OfflineFirstRecipeRepository
import com.adidimri.foody.di.NetworkModule
import com.adidimri.foody.core.result.Outcome
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.junit.Assume.assumeTrue
import java.time.Clock
import java.util.concurrent.TimeUnit

/**
 * The production repositories, talking to the real Spoonacular API. Only for the opt-in
 * live screenshot tests: they are skipped unless Gradle runs with -PliveScreenshots.
 */
object LiveApi {

    fun assumeEnabled() {
        assumeTrue("Live screenshots are opt-in: run with -PliveScreenshots", System.getProperty("foody.live") == "true")
        assumeTrue("Live screenshots need SPOONACULAR_API_KEY", apiKey().isNotBlank())
    }

    private fun apiKey(): String = System.getProperty("foody.apiKey").orEmpty()

    private val config by lazy { ApiConfig(baseUrl = BuildConfig.SPOONACULAR_BASE_URL, apiKey = apiKey()) }

    private val api by lazy {
        val client = OkHttpClient.Builder()
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(ApiKeyInterceptor(config.apiKey))
            .build()
        NetworkModule.provideSpoonacularApi(config, client, NetworkModule.provideJson())
    }

    fun recipeRepository(database: FoodyDatabase) =
        OfflineFirstRecipeRepository(api, database.recipeDao(), config, Clock.systemUTC())

    fun jokeRepository(preferences: FakeUserPreferences) = DefaultJokeRepository(api, preferences, config)

    /**
     * Spoonacular's random jokes vary a lot, and some are crude. For README images, fetch a few
     * and keep a short one that passes a small word filter. The result is still reviewed by eye
     * before committing.
     */
    val portfolioJoke: String by lazy {
        runBlocking {
            val repository = jokeRepository(FakeUserPreferences())
            val candidates = (1..8).mapNotNull { (repository.fetchNewJoke() as? Outcome.Success)?.value }
            candidates
                .filter { joke -> joke.length in 20..170 && !BLOCKLIST.containsMatchIn(joke) }
                .minByOrNull { it.length }
                ?: error("No suitable joke among ${candidates.size} candidates; run again")
        }
    }

    // Whole words only, so "diet" or "glass" don't match.
    private val BLOCKLIST = Regex(
        "\\b(sex\\w*|penis|gay|boobs?|breasts?|naked|drunk|beers?|wine|vodka|bars?|kill\\w*|dead|die|guns?|" +
            "hunt\\w*|blondes?|wife|husband|fat|ugly|stupid|hell|damn|ass|religio\\w*|god|jesus|nuns?|priests?)\\b",
        RegexOption.IGNORE_CASE,
    )
}
