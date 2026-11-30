package com.adidimri.foody.ui.joke

import com.adidimri.foody.core.result.DataError
import com.adidimri.foody.core.result.Outcome
import com.adidimri.foody.testing.FakeJokeRepository
import com.adidimri.foody.testing.MainDispatcherRule
import com.adidimri.foody.testing.collectInBackground
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class JokeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun noSavedJoke_fetchesOneOnStart() = runTest {
        val repository = FakeJokeRepository().apply { results += Outcome.Success("Lettuce celebrate!") }
        val vm = JokeViewModel(repository)
        collectInBackground(vm.uiState)

        assertThat(repository.fetchCount).isEqualTo(1)
        assertThat(vm.uiState.value).isEqualTo(JokeUiState(joke = "Lettuce celebrate!", isLoading = false, error = null))
    }

    @Test
    fun savedJoke_isShownWithoutFetching() = runTest {
        val repository = FakeJokeRepository(initialJoke = "Saved joke")
        val vm = JokeViewModel(repository)
        collectInBackground(vm.uiState)

        assertThat(repository.fetchCount).isEqualTo(0)
        assertThat(vm.uiState.value.joke).isEqualTo("Saved joke")
        assertThat(vm.uiState.value.isLoading).isFalse()
    }

    @Test
    fun failedFetch_keepsTheOldJokeAndShowsTheError() = runTest {
        val repository = FakeJokeRepository(initialJoke = "Saved joke").apply {
            results += Outcome.Failure(DataError.QuotaExceeded)
        }
        val vm = JokeViewModel(repository)
        collectInBackground(vm.uiState)

        vm.loadNewJoke()

        assertThat(vm.uiState.value).isEqualTo(JokeUiState("Saved joke", isLoading = false, error = DataError.QuotaExceeded))
    }

    @Test
    fun anotherJoke_replacesTheCurrentOne() = runTest {
        val repository = FakeJokeRepository(initialJoke = "First").apply { results += Outcome.Success("Second") }
        val vm = JokeViewModel(repository)
        collectInBackground(vm.uiState)

        vm.loadNewJoke()

        assertThat(vm.uiState.value.joke).isEqualTo("Second")
        assertThat(vm.uiState.value.error).isNull()
    }
}
