package com.adidimri.foody.ui.joke

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adidimri.foody.core.result.DataError
import com.adidimri.foody.core.result.Outcome
import com.adidimri.foody.data.repository.JokeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class JokeUiState(
    val joke: String? = null,
    val isLoading: Boolean = true,
    val error: DataError? = null,
)

@HiltViewModel
class JokeViewModel @Inject constructor(
    private val repository: JokeRepository,
) : ViewModel() {

    private data class RequestState(val isLoading: Boolean = false, val error: DataError? = null)

    private val request = MutableStateFlow(RequestState(isLoading = true))
    private var job: Job? = null

    val uiState: StateFlow<JokeUiState> = combine(repository.lastJoke, request) { joke, req ->
        JokeUiState(joke = joke, isLoading = req.isLoading, error = req.error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), JokeUiState())

    init {
        viewModelScope.launch {
            // Show the saved joke immediately; only fetch automatically when there is none.
            if (repository.lastJoke.first() == null) loadNewJoke() else request.value = RequestState()
        }
    }

    fun loadNewJoke() {
        if (job?.isActive == true) return
        job = viewModelScope.launch {
            request.update { it.copy(isLoading = true) }
            request.value = when (val result = repository.fetchNewJoke()) {
                is Outcome.Success -> RequestState()
                is Outcome.Failure -> RequestState(error = result.error)
            }
        }
    }
}
