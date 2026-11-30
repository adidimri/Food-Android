package com.adidimri.foody.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.adidimri.foody.core.model.DietType
import com.adidimri.foody.core.model.MealType
import com.adidimri.foody.core.model.SearchParams
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

interface UserPreferences {
    val searchParams: Flow<SearchParams>
    suspend fun saveSearchParams(params: SearchParams)

    /** The last joke that loaded, so the Joke tab has something to show offline. */
    val lastJoke: Flow<String?>
    suspend fun saveLastJoke(joke: String)
}

/**
 * DataStore-backed preferences. Filters are stored by their API value ("main course"), not by
 * a view ID as in v1, because generated view IDs change between builds and restored the wrong chip.
 */
@Singleton
class DataStoreUserPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : UserPreferences {

    private val data: Flow<Preferences> = dataStore.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    override val searchParams: Flow<SearchParams> = data.map { prefs ->
        SearchParams(
            // A missing key means "never chosen": use the default. An empty string means "any".
            mealType = prefs[Keys.MEAL_TYPE]?.let(MealType::fromApiValue)
                ?: if (prefs[Keys.MEAL_TYPE] == null) SearchParams.DEFAULT_MEAL_TYPE else null,
            dietType = prefs[Keys.DIET_TYPE]?.let(DietType::fromApiValue),
            query = prefs[Keys.QUERY].orEmpty(),
        )
    }.distinctUntilChanged()

    override suspend fun saveSearchParams(params: SearchParams) {
        dataStore.edit { prefs ->
            prefs[Keys.MEAL_TYPE] = params.mealType?.apiValue.orEmpty()
            prefs[Keys.DIET_TYPE] = params.dietType?.apiValue.orEmpty()
            prefs[Keys.QUERY] = params.query.trim()
        }
    }

    override val lastJoke: Flow<String?> = data.map { it[Keys.LAST_JOKE] }.distinctUntilChanged()

    override suspend fun saveLastJoke(joke: String) {
        dataStore.edit { it[Keys.LAST_JOKE] = joke }
    }

    private object Keys {
        val MEAL_TYPE = stringPreferencesKey("meal_type")
        val DIET_TYPE = stringPreferencesKey("diet_type")
        val QUERY = stringPreferencesKey("query")
        val LAST_JOKE = stringPreferencesKey("last_joke")
    }
}
