package com.adidimri.foody.ui.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adidimri.foody.R
import com.adidimri.foody.core.model.DietType
import com.adidimri.foody.core.model.MealType
import com.adidimri.foody.core.model.Recipe
import com.adidimri.foody.ui.components.MessageState
import com.adidimri.foody.ui.components.RecipeCard
import com.adidimri.foody.ui.components.RecipeCardPlaceholder
import com.adidimri.foody.ui.components.isRetryable
import com.adidimri.foody.ui.components.message

@Composable
fun RecipesRoute(
    onRecipeClick: (Int) -> Unit,
    viewModel: RecipesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val queryInput by viewModel.queryInput.collectAsStateWithLifecycle()
    RecipesScreen(
        uiState = uiState,
        queryInput = queryInput,
        onQueryInputChange = viewModel::onQueryInputChange,
        onSearch = viewModel::submitQuery,
        onClearQuery = viewModel::clearQuery,
        onRefresh = viewModel::refresh,
        onApplyFilters = viewModel::applyFilters,
        onRecipeClick = onRecipeClick,
        onErrorMessageShown = viewModel::onErrorMessageShown,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
    uiState: RecipesUiState,
    queryInput: String,
    onQueryInputChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClearQuery: () -> Unit,
    onRefresh: () -> Unit,
    onApplyFilters: (MealType?, DietType?) -> Unit,
    onRecipeClick: (Int) -> Unit,
    onErrorMessageShown: () -> Unit,
    modifier: Modifier = Modifier,
    initiallyShowFilters: Boolean = false,
) {
    var showFilters by rememberSaveable { mutableStateOf(initiallyShowFilters) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Errors while cached recipes are on screen are shown as a snackbar instead of replacing them.
    val snackbarError = uiState.error?.takeIf { uiState.showErrorMessage && uiState.recipes.isNotEmpty() }
    val errorText = snackbarError?.message()
    LaunchedEffect(errorText) {
        if (errorText != null) {
            snackbarHostState.showSnackbar(errorText)
            onErrorMessageShown()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = { showFilters = true }, modifier = Modifier.testTag("open_filters")) {
                        Icon(Icons.Filled.Tune, contentDescription = stringResource(R.string.filters))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            SearchField(queryInput, onQueryInputChange, onSearch, onClearQuery)
            FilterSummary(uiState.params.mealType, uiState.params.dietType, onClick = { showFilters = true })
            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing && uiState.recipes.isNotEmpty(),
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                when (uiState.content) {
                    RecipesContent.Loading -> LoadingList()
                    RecipesContent.List -> RecipeList(uiState.recipes, onRecipeClick)
                    RecipesContent.Empty -> MessageState(
                        icon = Icons.Outlined.SearchOff,
                        title = stringResource(R.string.recipes_empty_title),
                        body = stringResource(R.string.recipes_empty_body),
                        actionLabel = stringResource(R.string.change_filters),
                        onAction = { showFilters = true },
                    )
                    RecipesContent.Error -> {
                        val error = checkNotNull(uiState.error)
                        MessageState(
                            icon = Icons.Outlined.CloudOff,
                            title = error.message(),
                            body = null,
                            actionLabel = if (error.isRetryable) stringResource(R.string.retry) else null,
                            onAction = onRefresh,
                            modifier = Modifier.testTag("recipes_error"),
                        )
                    }
                }
            }
        }
    }

    if (showFilters) {
        FilterSheet(
            initialMealType = uiState.params.mealType,
            initialDietType = uiState.params.dietType,
            onApply = { meal, diet ->
                showFilters = false
                onApplyFilters(meal, diet)
            },
            onDismiss = { showFilters = false },
        )
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("search_field"),
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.clear_search))
                }
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.extraLarge,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            keyboard?.hide()
            onSearch()
        }),
    )
}

@Composable
private fun FilterSummary(mealType: MealType?, dietType: DietType?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AssistChip(
            onClick = onClick,
            label = { Text(stringResource(mealType?.labelRes ?: R.string.any_meal)) },
            modifier = Modifier.testTag("meal_type_chip"),
        )
        AssistChip(
            onClick = onClick,
            label = { Text(stringResource(dietType?.labelRes ?: R.string.any_diet)) },
            modifier = Modifier.testTag("diet_type_chip"),
        )
    }
}

@Composable
private fun RecipeList(recipes: List<Recipe>, onRecipeClick: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("recipe_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(recipes, key = { it.id }) { recipe ->
            RecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
        }
        item {
            Box(Modifier.fillMaxWidth().padding(8.dp)) {
                Text(
                    stringResource(R.string.powered_by),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(androidx.compose.ui.Alignment.Center),
                )
            }
        }
    }
}

@Composable
private fun LoadingList() {
    Column(
        Modifier.fillMaxSize().padding(16.dp).testTag("recipes_loading"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(5) { RecipeCardPlaceholder() }
    }
}
