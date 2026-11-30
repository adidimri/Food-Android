package com.adidimri.foody.ui.detail

import androidx.lifecycle.SavedStateHandle
import com.adidimri.foody.testing.FakeRecipeRepository
import com.adidimri.foody.testing.MainDispatcherRule
import com.adidimri.foody.testing.TestData
import com.adidimri.foody.testing.collectInBackground
import com.adidimri.foody.ui.navigation.RecipeDetailRoute
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class RecipeDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun viewModel(repository: FakeRecipeRepository, id: Int) =
        RecipeDetailViewModel(SavedStateHandle(mapOf(RecipeDetailRoute.ARG_RECIPE_ID to id)), repository)

    @Test
    fun showsTheCachedRecipe() = runTest {
        val vm = viewModel(FakeRecipeRepository(initialCache = TestData.all), TestData.shakshuka.id)
        collectInBackground(vm.uiState)

        assertThat(vm.uiState.value).isEqualTo(RecipeDetailUiState.Success(TestData.shakshuka, isFavorite = false))
    }

    @Test
    fun opensAFavoriteThatIsNoLongerInTheCache() = runTest {
        val vm = viewModel(FakeRecipeRepository(initialFavorites = listOf(TestData.pancakes)), TestData.pancakes.id)
        collectInBackground(vm.uiState)

        assertThat(vm.uiState.value).isEqualTo(RecipeDetailUiState.Success(TestData.pancakes, isFavorite = true))
    }

    @Test
    fun unknownId_isNotFound() = runTest {
        val vm = viewModel(FakeRecipeRepository(), id = 42)
        collectInBackground(vm.uiState)

        assertThat(vm.uiState.value).isEqualTo(RecipeDetailUiState.NotFound)
    }

    @Test
    fun toggleFavorite_addsThenRemoves() = runTest {
        val repository = FakeRecipeRepository(initialCache = TestData.all)
        val vm = viewModel(repository, TestData.buddhaBowl.id)
        collectInBackground(vm.uiState)

        vm.toggleFavorite()
        assertThat(repository.favorites.first()).containsExactly(TestData.buddhaBowl)
        assertThat((vm.uiState.value as RecipeDetailUiState.Success).isFavorite).isTrue()

        vm.toggleFavorite()
        assertThat(repository.favorites.first()).isEmpty()
        assertThat((vm.uiState.value as RecipeDetailUiState.Success).isFavorite).isFalse()
    }
}
