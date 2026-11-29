package com.adidimri.foody.ui.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adidimri.foody.core.model.DietType
import com.adidimri.foody.core.model.MealType
import com.adidimri.foody.core.model.Recipe
import com.adidimri.foody.core.model.SearchParams
import com.adidimri.foody.core.result.DataError
import com.adidimri.foody.core.result.Outcome
import com.adidimri.foody.data.preferences.UserPreferences
import com.adidimri.foody.data.repository.RecipeRepository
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

data class RecipesUiState(
    val recipes: List<Recipe> = emptyList(),
    val params: SearchParams = SearchParams(),
    /** True until the cache has been read for the first time. */
    val isLoadingCache: Boolean = true,
    val isRefreshing: Boolean = false,
    /** The last refresh failed. Shown full-screen when there is nothing cached, otherwise as a snackbar. */
    val error: DataError? = null,
    val showErrorMessage: Boolean = false,
) {
    val content: RecipesContent
        get() = when {
            recipes.isNotEmpty() -> RecipesContent.List
            isLoadingCache || isRefreshing -> RecipesContent.Loading
            error != null -> RecipesContent.Error
            else -> RecipesContent.Empty
        }
}

enum class RecipesContent { Loading, List, Empty, Error }

@HiltViewModel
class RecipesViewModel @Inject constructor(
    private val repository: RecipeRepository,
    private val preferences: UserPreferences,
) : ViewModel() {

    private data class RefreshState(
        val isRefreshing: Boolean = false,
        val error: DataError? = null,
        val showErrorMessage: Boolean = false,
    )

    private val refreshState = MutableStateFlow(RefreshState())
    private var refreshJob: Job? = null

    /** What the user is typing. Only becomes part of [SearchParams] when submitted. */
    private val _queryInput = MutableStateFlow("")
    val queryInput: StateFlow<String> = _queryInput

    val uiState: StateFlow<RecipesUiState> = combine(
        repository.recipes,
        preferences.searchParams,
        refreshState,
    ) { recipes, params, refresh ->
        RecipesUiState(
            recipes = recipes,
            params = params,
            isLoadingCache = false,
            isRefreshing = refresh.isRefreshing,
            error = refresh.error,
            showErrorMessage = refresh.showErrorMessage,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipesUiState())

    init {
        viewModelScope.launch {
            val params = preferences.searchParams.first()
            _queryInput.value = params.query
            // v1 only hit the network when the cache was empty, and then never again, so new
            // filters were silently ignored. Now: load on first start, and on every filter change.
            if (repository.recipes.first().isEmpty()) refresh(params)
        }
    }

    fun refresh() {
        viewModelScope.launch { refresh(preferences.searchParams.first()) }
    }

    fun onQueryInputChange(text: String) {
        _queryInput.value = text
    }

    fun submitQuery() = updateParams { it.copy(query = _queryInput.value.trim()) }

    fun clearQuery() {
        _queryInput.value = ""
        updateParams { it.copy(query = "") }
    }

    fun applyFilters(mealType: MealType?, dietType: DietType?) =
        updateParams { it.copy(mealType = mealType, dietType = dietType) }

    fun onErrorMessageShown() = refreshState.update { it.copy(showErrorMessage = false) }

    private fun updateParams(transform: (SearchParams) -> SearchParams) {
        viewModelScope.launch {
            val current = preferences.searchParams.first()
            val updated = transform(current)
            if (updated == current && uiState.value.recipes.isNotEmpty()) return@launch
            preferences.saveSearchParams(updated)
            refresh(updated)
        }
    }

    private fun refresh(params: SearchParams) {
        // A newer search always wins; v1 could show the results of an older, slower request.
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            refreshState.update { it.copy(isRefreshing = true) }
            refreshState.value = when (val result = repository.refresh(params)) {
                is Outcome.Success -> RefreshState()
                is Outcome.Failure -> RefreshState(error = result.error, showErrorMessage = true)
            }
        }
    }
}
