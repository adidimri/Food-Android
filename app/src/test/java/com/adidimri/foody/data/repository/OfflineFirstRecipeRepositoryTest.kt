package com.adidimri.foody.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adidimri.foody.core.model.DietType
import com.adidimri.foody.core.model.MealType
import com.adidimri.foody.core.model.SearchParams
import com.adidimri.foody.core.result.DataError
import com.adidimri.foody.core.result.Outcome
import com.adidimri.foody.data.local.FoodyDatabase
import com.adidimri.foody.data.remote.ApiConfig
import com.adidimri.foody.testing.FakeUserPreferences
import com.adidimri.foody.testing.TestData
import com.adidimri.foody.testing.inMemoryDatabase
import com.adidimri.foody.testing.readResource
import com.adidimri.foody.testing.spoonacularApi
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.SocketEffect
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

/** Repository + real Room (in memory) + real Retrofit against MockWebServer. */
@RunWith(AndroidJUnit4::class)
class OfflineFirstRecipeRepositoryTest {

    private val server = MockWebServer()
    private lateinit var database: FoodyDatabase
    private lateinit var repository: OfflineFirstRecipeRepository
    private val clock = Clock.fixed(Instant.parse("2026-11-29T10:00:00Z"), ZoneOffset.UTC)

    @Before
    fun setUp() {
        server.start()
        database = inMemoryDatabase()
        repository = createRepository(apiKey = "key")
    }

    private fun createRepository(apiKey: String) = OfflineFirstRecipeRepository(
        api = server.spoonacularApi(apiKey),
        dao = database.recipeDao(),
        config = ApiConfig(baseUrl = server.url("/").toString(), apiKey = apiKey),
        clock = clock,
    )

    @After
    fun tearDown() {
        database.close()
        server.close()
    }

    private fun enqueueSearchResponse() =
        server.enqueue(MockResponse.Builder().body(readResource("complex_search.json")).build())

    @Test
    fun refresh_storesMappedResultsInOrder() = runTest {
        enqueueSearchResponse()

        val result = repository.refresh(SearchParams(MealType.MAIN_COURSE, DietType.VEGETARIAN, "pasta"))

        assertThat(result).isEqualTo(Outcome.Success(2))
        val recipes = repository.recipes.first()
        assertThat(recipes.map { it.id }).containsExactly(716429, 715538).inOrder()
        val pasta = recipes.first()
        assertThat(pasta.title).isEqualTo("Pasta with Garlic, Scallions, Cauliflower & Breadcrumbs")
        assertThat(pasta.summary).doesNotContain("<b>")
        assertThat(pasta.summary).contains("Fish & chips")
        assertThat(pasta.ingredients).hasSize(2)
        assertThat(pasta.steps).hasSize(2)

        val url = server.takeRequest().url
        assertThat(url.queryParameter("type")).isEqualTo("main course")
        assertThat(url.queryParameter("diet")).isEqualTo("vegetarian")
        assertThat(url.queryParameter("query")).isEqualTo("pasta")
    }

    @Test
    fun refresh_withEmptyResults_clearsTheCache() = runTest {
        enqueueSearchResponse()
        repository.refresh(SearchParams())
        server.enqueue(MockResponse.Builder().body("""{"results": []}""").build())

        val result = repository.refresh(SearchParams(query = "nothing matches"))

        assertThat(result).isEqualTo(Outcome.Success(0))
        assertThat(repository.recipes.first()).isEmpty()
    }

    @Test
    fun failedRefresh_keepsThePreviousCache() = runTest {
        enqueueSearchResponse()
        repository.refresh(SearchParams())
        server.enqueue(MockResponse.Builder().code(402).build())

        val result = repository.refresh(SearchParams(dietType = DietType.VEGAN))

        assertThat(result).isEqualTo(Outcome.Failure(DataError.QuotaExceeded))
        assertThat(repository.recipes.first()).hasSize(2)
    }

    @Test
    fun invalidKey_isReported() = runTest {
        server.enqueue(MockResponse.Builder().code(401).build())

        assertThat(repository.refresh(SearchParams())).isEqualTo(Outcome.Failure(DataError.InvalidApiKey))
    }

    @Test
    fun brokenConnection_isReportedAsNoConnection() = runTest {
        server.enqueue(MockResponse.Builder().onRequestStart(SocketEffect.CloseSocket()).build())

        assertThat(repository.refresh(SearchParams())).isEqualTo(Outcome.Failure(DataError.NoConnection))
    }

    @Test
    fun malformedJson_isReportedAsUnknown() = runTest {
        server.enqueue(MockResponse.Builder().body("{ not json").build())

        assertThat(repository.refresh(SearchParams())).isEqualTo(Outcome.Failure(DataError.Unknown))
    }

    @Test
    fun missingApiKey_failsWithoutAnyRequest() = runTest {
        val repository = createRepository(apiKey = "")

        assertThat(repository.refresh(SearchParams())).isEqualTo(Outcome.Failure(DataError.MissingApiKey))
        assertThat(server.requestCount).isEqualTo(0)
    }

    @Test
    fun favorites_surviveACacheRefresh_andStillOpenInDetails() = runTest {
        repository.addFavorite(TestData.shakshuka)
        server.enqueue(MockResponse.Builder().body("""{"results": []}""").build())
        repository.refresh(SearchParams())

        assertThat(repository.favorites.first()).containsExactly(TestData.shakshuka)
        assertThat(repository.observeIsFavorite(TestData.shakshuka.id).first()).isTrue()
        assertThat(repository.observeRecipe(TestData.shakshuka.id).first()).isEqualTo(TestData.shakshuka)

        repository.removeFavorite(TestData.shakshuka.id)
        assertThat(repository.favorites.first()).isEmpty()
        assertThat(repository.observeRecipe(TestData.shakshuka.id).first()).isNull()
    }

    @Test
    fun jokeRepository_savesTheLastJoke() = runTest {
        val preferences = FakeUserPreferences()
        val jokes = DefaultJokeRepository(server.spoonacularApi(), preferences, ApiConfig("unused", "key"))
        server.enqueue(MockResponse.Builder().body("""{"text": " Lettuce celebrate! "}""").build())

        assertThat(jokes.fetchNewJoke()).isEqualTo(Outcome.Success("Lettuce celebrate!"))
        assertThat(jokes.lastJoke.first()).isEqualTo("Lettuce celebrate!")
    }

    @Test
    fun jokeRepository_emptyJokeIsAnError_andKeepsThePreviousOne() = runTest {
        val preferences = FakeUserPreferences(initialJoke = "Old joke")
        val jokes = DefaultJokeRepository(server.spoonacularApi(), preferences, ApiConfig("unused", "key"))
        server.enqueue(MockResponse.Builder().body("""{"text": ""}""").build())

        assertThat(jokes.fetchNewJoke()).isEqualTo(Outcome.Failure(DataError.Unknown))
        assertThat(jokes.lastJoke.first()).isEqualTo("Old joke")
    }
}
