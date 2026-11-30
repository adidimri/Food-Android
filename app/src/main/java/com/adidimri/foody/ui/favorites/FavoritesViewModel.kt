package com.adidimri.foody.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adidimri.foody.core.model.Recipe
import com.adidimri.foody.data.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FavoritesUiState(
    val favorites: List<Recipe> = emptyList(),
    val isLoading: Boolean = true,
    /** The recipe that was just removed, offered for undo. */
    val recentlyRemoved: Recipe? = null,
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: RecipeRepository,
) : ViewModel() {

    private val recentlyRemoved = MutableStateFlow<Recipe?>(null)

    val uiState: StateFlow<FavoritesUiState> =
        combine(repository.favorites, recentlyRemoved) { favorites, removed ->
            FavoritesUiState(favorites = favorites, isLoading = false, recentlyRemoved = removed)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

    fun remove(recipe: Recipe) {
        recentlyRemoved.value = recipe
        viewModelScope.launch { repository.removeFavorite(recipe.id) }
    }

    fun undoRemove() {
        val recipe = recentlyRemoved.value ?: return
        recentlyRemoved.value = null
        viewModelScope.launch { repository.addFavorite(recipe) }
    }

    fun onUndoDismissed() {
        recentlyRemoved.value = null
    }
}
