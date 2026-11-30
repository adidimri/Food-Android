package com.adidimri.foody.ui.favorites

import com.adidimri.foody.testing.FakeRecipeRepository
import com.adidimri.foody.testing.MainDispatcherRule
import com.adidimri.foody.testing.TestData
import com.adidimri.foody.testing.collectInBackground
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class FavoritesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeRecipeRepository(initialFavorites = listOf(TestData.shakshuka, TestData.pancakes))

    @Test
    fun listsFavorites() = runTest {
        val vm = FavoritesViewModel(repository)
        collectInBackground(vm.uiState)

        assertThat(vm.uiState.value.isLoading).isFalse()
        assertThat(vm.uiState.value.favorites).containsExactly(TestData.shakshuka, TestData.pancakes).inOrder()
    }

    @Test
    fun remove_thenUndo_restoresTheRecipe() = runTest {
        val vm = FavoritesViewModel(repository)
        collectInBackground(vm.uiState)

        vm.remove(TestData.shakshuka)
        assertThat(vm.uiState.value.favorites).containsExactly(TestData.pancakes)
        assertThat(vm.uiState.value.recentlyRemoved).isEqualTo(TestData.shakshuka)

        vm.undoRemove()
        assertThat(vm.uiState.value.favorites).contains(TestData.shakshuka)
        assertThat(vm.uiState.value.recentlyRemoved).isNull()
    }

    @Test
    fun dismissingTheUndo_forgetsTheRemovedRecipe() = runTest {
        val vm = FavoritesViewModel(repository)
        collectInBackground(vm.uiState)

        vm.remove(TestData.pancakes)
        vm.onUndoDismissed()
        vm.undoRemove()

        assertThat(vm.uiState.value.favorites).containsExactly(TestData.shakshuka)
    }
}
