package com.adidimri.foody.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.adidimri.foody.core.model.DietType
import com.adidimri.foody.core.model.MealType
import com.adidimri.foody.core.model.SearchParams
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Runs the real DataStore on a temp file (plain JVM, no Android needed). */
@OptIn(ExperimentalCoroutinesApi::class)
class DataStoreUserPreferencesTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun TestScope.preferences(): DataStoreUserPreferences {
        val dataStore = PreferenceDataStoreFactory.create(scope = backgroundScope) {
            tempFolder.newFile("prefs.preferences_pb").also { it.delete() }
        }
        return DataStoreUserPreferences(dataStore)
    }

    @Test
    fun defaults_whenNothingWasSaved() = runTest(UnconfinedTestDispatcher()) {
        assertThat(preferences().searchParams.first()).isEqualTo(SearchParams(MealType.MAIN_COURSE, null, ""))
    }

    @Test
    fun savedParams_roundTrip() = runTest(UnconfinedTestDispatcher()) {
        val prefs = preferences()
        val params = SearchParams(MealType.DESSERT, DietType.KETOGENIC, "cheesecake")

        prefs.saveSearchParams(params)

        assertThat(prefs.searchParams.first()).isEqualTo(params)
    }

    @Test
    fun anyMealType_isDistinctFromNeverChosen() = runTest(UnconfinedTestDispatcher()) {
        val prefs = preferences()

        prefs.saveSearchParams(SearchParams(mealType = null, dietType = null))

        assertThat(prefs.searchParams.first().mealType).isNull()
    }

    @Test
    fun query_isTrimmedWhenSaved() = runTest(UnconfinedTestDispatcher()) {
        val prefs = preferences()

        prefs.saveSearchParams(SearchParams(query = "  soup  "))

        assertThat(prefs.searchParams.first().query).isEqualTo("soup")
    }

    @Test
    fun lastJoke_roundTrip() = runTest(UnconfinedTestDispatcher()) {
        val prefs = preferences()
        assertThat(prefs.lastJoke.first()).isNull()

        prefs.saveLastJoke("Why do mushrooms get invited to parties? They're fungi.")

        assertThat(prefs.lastJoke.first()).isEqualTo("Why do mushrooms get invited to parties? They're fungi.")
    }
}
