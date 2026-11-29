package com.adidimri.foody.testing

import com.adidimri.foody.core.model.Recipe
import com.adidimri.foody.core.model.SearchParams
import com.adidimri.foody.core.result.DataError
import com.adidimri.foody.core.result.Outcome
import com.adidimri.foody.data.preferences.UserPreferences
import com.adidimri.foody.data.repository.JokeRepository
import com.adidimri.foody.data.repository.RecipeRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/** In-memory [RecipeRepository]. [refreshResult] decides what the next refresh returns. */
class FakeRecipeRepository(
    initialCache: List<Recipe> = emptyList(),
    initialFavorites: List<Recipe> = emptyList(),
) : RecipeRepository {

    private val cache = MutableStateFlow(initialCache)
    private val favoriteList = MutableStateFlow(initialFavorites)

    /** What the next [refresh] returns: recipes, or an error. */
    var refreshResult: Result = Result.Recipes(TestData.all)
    val refreshCalls = mutableListOf<SearchParams>()

    /** When set, [refresh] suspends until it is completed (to observe the loading state). */
    var refreshGate: CompletableDeferred<Unit>? = null

    sealed interface Result {
        data class Recipes(val recipes: List<Recipe>) : Result
        data class Error(val error: DataError) : Result
    }

    override val recipes: Flow<List<Recipe>> = cache

    override suspend fun refresh(params: SearchParams): Outcome<Int> {
        refreshCalls += params
        refreshGate?.await()
        return when (val result = refreshResult) {
            is Result.Recipes -> {
                cache.value = result.recipes
                Outcome.Success(result.recipes.size)
            }
            is Result.Error -> Outcome.Failure(result.error)
        }
    }

    override fun observeRecipe(id: Int): Flow<Recipe?> =
        combine(cache, favoriteList) { cached, favorites ->
            cached.firstOrNull { it.id == id } ?: favorites.firstOrNull { it.id == id }
        }

    override val favorites: Flow<List<Recipe>> = favoriteList

    override fun observeIsFavorite(id: Int): Flow<Boolean> = favoriteList.map { list -> list.any { it.id == id } }

    override suspend fun addFavorite(recipe: Recipe) {
        favoriteList.value = listOf(recipe) + favoriteList.value.filterNot { it.id == recipe.id }
    }

    override suspend fun removeFavorite(id: Int) {
        favoriteList.value = favoriteList.value.filterNot { it.id == id }
    }
}

class FakeUserPreferences(
    initialParams: SearchParams = SearchParams(),
    initialJoke: String? = null,
) : UserPreferences {
    private val params = MutableStateFlow(initialParams)
    private val joke = MutableStateFlow(initialJoke)

    override val searchParams: Flow<SearchParams> = params
    override suspend fun saveSearchParams(params: SearchParams) {
        this.params.value = params
    }

    override val lastJoke: Flow<String?> = joke
    override suspend fun saveLastJoke(joke: String) {
        this.joke.value = joke
    }
}

class FakeJokeRepository(initialJoke: String? = null) : JokeRepository {
    private val joke = MutableStateFlow(initialJoke)

    /** Queued results for [fetchNewJoke]; when empty it fails with no connection. */
    val results = ArrayDeque<Outcome<String>>()
    var fetchCount = 0
        private set

    override val lastJoke: Flow<String?> = joke

    override suspend fun fetchNewJoke(): Outcome<String> {
        fetchCount++
        val next = results.removeFirstOrNull() ?: Outcome.Failure(DataError.NoConnection)
        if (next is Outcome.Success) joke.value = next.value
        return next
    }
}
