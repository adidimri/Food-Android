package com.adidimri.foody.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.adidimri.foody.ui.detail.RecipeDetailRoute as RecipeDetailScreenRoute
import com.adidimri.foody.ui.favorites.FavoritesRoute as FavoritesScreenRoute
import com.adidimri.foody.ui.joke.JokeRoute as JokeScreenRoute
import com.adidimri.foody.ui.navigation.FavoritesRoute
import com.adidimri.foody.ui.navigation.JokeRoute
import com.adidimri.foody.ui.navigation.RecipeDetailRoute
import com.adidimri.foody.ui.navigation.RecipesRoute
import com.adidimri.foody.ui.navigation.TopLevelDestination
import com.adidimri.foody.ui.recipes.RecipesRoute as RecipesScreenRoute

@Composable
fun FoodyApp(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = TopLevelDestination.entries.any { dest ->
        currentDestination?.hasRoute(dest.routeClass) == true
    }

    Scaffold(
        // Each screen draws its own top bar, so only the bottom inset is handled here.
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { dest ->
                        val selected = currentDestination?.hierarchy?.any { it.hasRoute(dest.routeClass) } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(if (selected) dest.selectedIcon else dest.unselectedIcon, contentDescription = null) },
                            label = { Text(stringResource(dest.label)) },
                            modifier = Modifier.testTag(dest.testTag),
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = RecipesRoute,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            val openRecipe: (Int) -> Unit = { id -> navController.navigate(RecipeDetailRoute(id)) }
            composable<RecipesRoute> { RecipesScreenRoute(onRecipeClick = openRecipe) }
            composable<FavoritesRoute> { FavoritesScreenRoute(onRecipeClick = openRecipe) }
            composable<JokeRoute> { JokeScreenRoute() }
            composable<RecipeDetailRoute> { RecipeDetailScreenRoute(onBack = navController::navigateUp) }
        }
    }
}
