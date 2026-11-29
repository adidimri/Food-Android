package com.adidimri.foody.data.repository

import com.adidimri.foody.core.model.Recipe
import com.adidimri.foody.core.model.SearchParams
import com.adidimri.foody.core.result.DataError
import com.adidimri.foody.core.result.Outcome
import com.adidimri.foody.data.local.RecipeDao
import com.adidimri.foody.data.mapper.toCachedEntity
import com.adidimri.foody.data.mapper.toDomain
import com.adidimri.foody.data.mapper.toFavoriteEntity
import com.adidimri.foody.data.preferences.UserPreferences
import com.adidimri.foody.data.remote.ApiConfig
import com.adidimri.foody.data.remote.SpoonacularApi
import com.adidimri.foody.data.remote.toDataError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineFirstRecipeRepository @Inject constructor(
    private val api: SpoonacularApi,
    private val dao: RecipeDao,
    private val config: ApiConfig,
    private val clock: Clock,
) : RecipeRepository {

    override val recipes: Flow<List<Recipe>> =
        dao.observeCachedRecipes().map { list -> list.map { it.recipe.toDomain() } }

    override suspend fun refresh(params: SearchParams): Outcome<Int> {
        if (!config.hasApiKey) return Outcome.Failure(DataError.MissingApiKey)
        return try {
            val response = api.searchRecipes(
                query = params.query.trim().ifEmpty { null },
                type = params.mealType?.apiValue,
                diet = params.dietType?.apiValue,
            )
            val results = response.results.map { it.toDomain() }.distinctBy { it.id }
            // An empty result is a valid answer ("nothing matches"), not an error as in v1.
            dao.replaceCache(results.mapIndexed { index, recipe -> recipe.toCachedEntity(index) })
            Outcome.Success(results.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Outcome.Failure(e.toDataError())
        }
    }

    override fun observeRecipe(id: Int): Flow<Recipe?> =
        combine(dao.observeCachedRecipe(id), dao.observeFavorite(id)) { cached, favorite ->
            (cached?.recipe ?: favorite?.recipe)?.toDomain()
        }.distinctUntilChanged()

    override val favorites: Flow<List<Recipe>> =
        dao.observeFavorites().map { list -> list.map { it.recipe.toDomain() } }

    override fun observeIsFavorite(id: Int): Flow<Boolean> = dao.observeIsFavorite(id)

    override suspend fun addFavorite(recipe: Recipe) {
        dao.insertFavorite(recipe.toFavoriteEntity(savedAt = clock.millis()))
    }

    override suspend fun removeFavorite(id: Int) {
        dao.deleteFavorite(id)
    }
}

@Singleton
class DefaultJokeRepository @Inject constructor(
    private val api: SpoonacularApi,
    private val preferences: UserPreferences,
    private val config: ApiConfig,
) : JokeRepository {

    override val lastJoke: Flow<String?> = preferences.lastJoke

    override suspend fun fetchNewJoke(): Outcome<String> {
        if (!config.hasApiKey) return Outcome.Failure(DataError.MissingApiKey)
        return try {
            val text = api.randomJoke().text?.trim()
            if (text.isNullOrEmpty()) {
                Outcome.Failure(DataError.Unknown)
            } else {
                preferences.saveLastJoke(text)
                Outcome.Success(text)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Outcome.Failure(e.toDataError())
        }
    }
}
