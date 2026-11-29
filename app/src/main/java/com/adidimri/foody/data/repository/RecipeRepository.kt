package com.adidimri.foody.data.repository

import com.adidimri.foody.core.model.Recipe
import com.adidimri.foody.core.model.SearchParams
import com.adidimri.foody.core.result.Outcome
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for recipes. The UI only ever reads from Room; the network is used
 * to refresh the cache. That makes the app work offline with whatever it loaded last.
 */
interface RecipeRepository {
    /** The cached results of the last successful search, in API order. */
    val recipes: Flow<List<Recipe>>

    /** Fetches recipes for [params] and replaces the cache. Returns the number of results. */
    suspend fun refresh(params: SearchParams): Outcome<Int>

    /** A recipe from the cache or from favorites, so details also open for saved recipes. */
    fun observeRecipe(id: Int): Flow<Recipe?>

    /** Saved recipes, newest first. */
    val favorites: Flow<List<Recipe>>
    fun observeIsFavorite(id: Int): Flow<Boolean>
    suspend fun addFavorite(recipe: Recipe)
    suspend fun removeFavorite(id: Int)
}

interface JokeRepository {
    /** The last joke that loaded successfully, or null before the first one. */
    val lastJoke: Flow<String?>
    suspend fun fetchNewJoke(): Outcome<String>
}
