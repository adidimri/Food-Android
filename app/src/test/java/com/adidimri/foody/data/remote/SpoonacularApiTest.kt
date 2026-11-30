package com.adidimri.foody.data.remote

import com.adidimri.foody.testing.readResource
import com.adidimri.foody.testing.spoonacularApi
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException

/** Exercises the real Retrofit + kotlinx.serialization setup against a local fake server. */
class SpoonacularApiTest {

    private val server = MockWebServer()
    private lateinit var api: SpoonacularApi

    @Before
    fun setUp() {
        server.start()
        api = server.spoonacularApi(apiKey = "secret-key")
    }

    @After
    fun tearDown() = server.close()

    @Test
    fun `search sends filters, recipe details flags and the key as a header`() = runTest {
        server.enqueue(MockResponse.Builder().body("""{"results": []}""").build())

        api.searchRecipes(query = "pasta", type = "main course", diet = "vegan")

        val request = server.takeRequest()
        assertThat(request.url.encodedPath).isEqualTo("/recipes/complexSearch")
        assertThat(request.url.queryParameter("query")).isEqualTo("pasta")
        assertThat(request.url.queryParameter("type")).isEqualTo("main course")
        assertThat(request.url.queryParameter("diet")).isEqualTo("vegan")
        assertThat(request.url.queryParameter("number")).isEqualTo(SpoonacularApi.PAGE_SIZE.toString())
        assertThat(request.url.queryParameter("addRecipeInformation")).isEqualTo("true")
        assertThat(request.url.queryParameter("fillIngredients")).isEqualTo("true")
        assertThat(request.headers[ApiKeyInterceptor.HEADER]).isEqualTo("secret-key")
        // The key must never end up in the URL (and therefore in logs).
        assertThat(request.url.toString()).doesNotContain("secret-key")
    }

    @Test
    fun `null filters are left out of the query`() = runTest {
        server.enqueue(MockResponse.Builder().body("""{"results": []}""").build())

        api.searchRecipes(query = null, type = null, diet = null)

        val url = server.takeRequest().url
        assertThat(url.queryParameterNames).containsNoneOf("query", "type", "diet")
    }

    @Test
    fun `parses a realistic response, tolerating nulls and unknown fields`() = runTest {
        server.enqueue(MockResponse.Builder().body(readResource("complex_search.json")).build())

        val response = api.searchRecipes(query = null, type = null, diet = null)

        assertThat(response.totalResults).isEqualTo(86)
        assertThat(response.results).hasSize(2)
        assertThat(response.results[0].extendedIngredients).hasSize(4)
        assertThat(response.results[1].title).isNull()
        assertThat(response.results[1].vegan).isFalse()
    }

    @Test
    fun `random joke endpoint`() = runTest {
        server.enqueue(MockResponse.Builder().body("""{"text": "Why did the tomato blush?"}""").build())

        assertThat(api.randomJoke().text).isEqualTo("Why did the tomato blush?")
        assertThat(server.takeRequest().url.encodedPath).isEqualTo("/food/jokes/random")
    }

    @Test(expected = HttpException::class)
    fun `http errors are thrown for the repository to map`() = runTest {
        server.enqueue(MockResponse.Builder().code(402).body("""{"message": "quota"}""").build())
        api.randomJoke()
    }
}
