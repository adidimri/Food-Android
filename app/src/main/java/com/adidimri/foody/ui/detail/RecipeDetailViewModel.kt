package com.adidimri.foody.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adidimri.foody.core.model.Recipe
import com.adidimri.foody.data.repository.RecipeRepository
import com.adidimri.foody.ui.navigation.RecipeDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface RecipeDetailUiState {
    data object Loading : RecipeDetailUiState
    data object NotFound : RecipeDetailUiState
    data class Success(val recipe: Recipe, val isFavorite: Boolean) : RecipeDetailUiState
}

@HiltViewModel
class RecipeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: RecipeRepository,
) : ViewModel() {

    // The type-safe route stores its properties under their names.
    private val recipeId: Int = checkNotNull(savedStateHandle[RecipeDetailRoute.ARG_RECIPE_ID])

    val uiState: StateFlow<RecipeDetailUiState> = combine(
        repository.observeRecipe(recipeId),
        repository.observeIsFavorite(recipeId),
    ) { recipe, isFavorite ->
        if (recipe == null) RecipeDetailUiState.NotFound
        else RecipeDetailUiState.Success(recipe, isFavorite)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeDetailUiState.Loading)

    fun toggleFavorite() {
        val state = uiState.value as? RecipeDetailUiState.Success ?: return
        viewModelScope.launch {
            if (state.isFavorite) repository.removeFavorite(state.recipe.id)
            else repository.addFavorite(state.recipe)
        }
    }
}
