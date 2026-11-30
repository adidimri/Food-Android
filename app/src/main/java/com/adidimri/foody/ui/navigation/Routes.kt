package com.adidimri.foody.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.ui.graphics.vector.ImageVector
import com.adidimri.foody.R
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

// Type-safe Navigation Compose routes (replaces v1's XML nav graph + Safe Args).

@Serializable data object RecipesRoute
@Serializable data object FavoritesRoute
@Serializable data object JokeRoute

@Serializable
data class RecipeDetailRoute(val recipeId: Int) {
    companion object {
        /** Key under which Navigation stores [recipeId] in the SavedStateHandle. */
        const val ARG_RECIPE_ID = "recipeId"
    }
}

enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @StringRes val label: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    RECIPES(RecipesRoute, RecipesRoute::class, R.string.tab_recipes, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "tab_recipes"),
    FAVORITES(FavoritesRoute, FavoritesRoute::class, R.string.tab_favorites, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "tab_favorites"),
    JOKE(JokeRoute, JokeRoute::class, R.string.tab_joke, Icons.Filled.EmojiEmotions, Icons.Outlined.EmojiEmotions, "tab_joke"),
}
