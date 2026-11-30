package com.adidimri.foody.ui.recipes

import com.adidimri.foody.core.model.DietType
import com.adidimri.foody.core.model.MealType
import com.adidimri.foody.core.model.SearchParams
import com.adidimri.foody.core.result.DataError
import com.adidimri.foody.testing.FakeRecipeRepository
import com.adidimri.foody.testing.FakeRecipeRepository.Result
import com.adidimri.foody.testing.FakeUserPreferences
import com.adidimri.foody.testing.MainDispatcherRule
import com.adidimri.foody.testing.TestData
import com.adidimri.foody.testing.collectInBackground
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class RecipesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeRecipeRepository()
    private val preferences = FakeUserPreferences()

    private fun createViewModel() = RecipesViewModel(repository, preferences)

    @Test
    fun emptyCache_refreshesOnStart_withSavedParams() = runTest {
        val saved = SearchParams(MealType.SOUP, DietType.VEGAN, "lentil")
        preferences.saveSearchParams(saved)

        val viewModel = createViewModel()
        collectInBackground(viewModel.uiState)

        assertThat(repository.refreshCalls).containsExactly(saved)
        assertThat(viewModel.uiState.value.recipes).isEqualTo(TestData.all)
        assertThat(viewModel.uiState.value.content).isEqualTo(RecipesContent.List)
        assertThat(viewModel.queryInput.value).isEqualTo("lentil")
    }

    @Test
    fun cachedRecipes_areShownWithoutANetworkCall() = runTest {
        val repository = FakeRecipeRepository(initialCache = listOf(TestData.shakshuka))
        val viewModel = RecipesViewModel(repository, preferences)
        collectInBackground(viewModel.uiState)

        assertThat(repository.refreshCalls).isEmpty()
        assertThat(viewModel.uiState.value.recipes).containsExactly(TestData.shakshuka)
    }

    @Test
    fun showsLoadingWhileTheFirstRefreshIsRunning() = runTest {
        val gate = CompletableDeferred<Unit>()
        repository.refreshGate = gate

        val viewModel = createViewModel()
        collectInBackground(viewModel.uiState)

        assertThat(viewModel.uiState.value.isRefreshing).isTrue()
        assertThat(viewModel.uiState.value.content).isEqualTo(RecipesContent.Loading)

        gate.complete(Unit)
        assertThat(viewModel.uiState.value.isRefreshing).isFalse()
        assertThat(viewModel.uiState.value.content).isEqualTo(RecipesContent.List)
    }

    @Test
    fun errorWithNothingCached_showsTheErrorState() = runTest {
        repository.refreshResult = Result.Error(DataError.NoConnection)

        val viewModel = createViewModel()
        collectInBackground(viewModel.uiState)

        assertThat(viewModel.uiState.value.content).isEqualTo(RecipesContent.Error)
        assertThat(viewModel.uiState.value.error).isEqualTo(DataError.NoConnection)
    }

    @Test
    fun errorWithCachedRecipes_keepsThemAndRaisesAOneOffMessage() = runTest {
        val repository = FakeRecipeRepository(initialCache = listOf(TestData.pancakes))
        repository.refreshResult = Result.Error(DataError.QuotaExceeded)
        val viewModel = RecipesViewModel(repository, preferences)
        collectInBackground(viewModel.uiState)

        viewModel.refresh()

        val state = viewModel.uiState.value
        assertThat(state.content).isEqualTo(RecipesContent.List)
        assertThat(state.recipes).containsExactly(TestData.pancakes)
        assertThat(state.showErrorMessage).isTrue()

        viewModel.onErrorMessageShown()
        assertThat(viewModel.uiState.value.showErrorMessage).isFalse()
    }

    @Test
    fun emptyResult_showsTheEmptyState() = runTest {
        repository.refreshResult = Result.Recipes(emptyList())

        val viewModel = createViewModel()
        collectInBackground(viewModel.uiState)

        assertThat(viewModel.uiState.value.content).isEqualTo(RecipesContent.Empty)
    }

    @Test
    fun applyingFilters_savesThemAndRefetches() = runTest {
        // Regression: in v1 "Apply" saved the chips but the list never reloaded.
        val viewModel = createViewModel()
        collectInBackground(viewModel.uiState)
        repository.refreshResult = Result.Recipes(listOf(TestData.buddhaBowl))

        viewModel.applyFilters(MealType.SALAD, DietType.VEGAN)

        val expected = SearchParams(MealType.SALAD, DietType.VEGAN, "")
        assertThat(preferences.searchParams.first()).isEqualTo(expected)
        assertThat(repository.refreshCalls.last()).isEqualTo(expected)
        assertThat(viewModel.uiState.value.params).isEqualTo(expected)
        assertThat(viewModel.uiState.value.recipes).containsExactly(TestData.buddhaBowl)
    }

    @Test
    fun applyingTheSameFilters_doesNotRefetch() = runTest {
        val viewModel = createViewModel()
        collectInBackground(viewModel.uiState)
        val calls = repository.refreshCalls.size

        viewModel.applyFilters(SearchParams.DEFAULT_MEAL_TYPE, null)

        assertThat(repository.refreshCalls).hasSize(calls)
    }

    @Test
    fun submittingAQuery_trimsItAndSearches() = runTest {
        val viewModel = createViewModel()
        collectInBackground(viewModel.uiState)

        viewModel.onQueryInputChange("  curry ")
        viewModel.submitQuery()

        assertThat(repository.refreshCalls.last().query).isEqualTo("curry")
    }

    @Test
    fun clearingTheQuery_resetsInputAndSearchesAgain() = runTest {
        preferences.saveSearchParams(SearchParams(query = "curry"))
        val viewModel = createViewModel()
        collectInBackground(viewModel.uiState)

        viewModel.clearQuery()

        assertThat(viewModel.queryInput.value).isEmpty()
        assertThat(repository.refreshCalls.last().query).isEmpty()
    }

    @Test
    fun aNewSearchCancelsTheOneInFlight() = runTest {
        val viewModel = createViewModel()
        collectInBackground(viewModel.uiState)
        val gate = CompletableDeferred<Unit>()
        repository.refreshGate = gate

        viewModel.applyFilters(MealType.DESSERT, null)
        viewModel.applyFilters(MealType.BREAKFAST, null)
        repository.refreshGate = null
        gate.complete(Unit)

        assertThat(viewModel.uiState.value.params.mealType).isEqualTo(MealType.BREAKFAST)
        assertThat(viewModel.uiState.value.isRefreshing).isFalse()
    }
}
