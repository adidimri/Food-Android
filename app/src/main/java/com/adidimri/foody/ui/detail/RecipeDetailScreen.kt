package com.adidimri.foody.ui.detail

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adidimri.foody.R
import com.adidimri.foody.core.model.Recipe
import com.adidimri.foody.ui.components.DietBadges
import com.adidimri.foody.ui.components.MessageState
import com.adidimri.foody.ui.components.RecipeImage
import com.adidimri.foody.ui.components.largeRecipeImageUrl
import com.adidimri.foody.ui.theme.LocalFoodyAccents

@Composable
fun RecipeDetailRoute(
    onBack: () -> Unit,
    viewModel: RecipeDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    RecipeDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onToggleFavorite = viewModel::toggleFavorite,
        onOpenSource = { url -> context.openUrl(url) },
        onShare = { recipe -> context.shareRecipe(recipe) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    uiState: RecipeDetailUiState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenSource: (String) -> Unit,
    onShare: (Recipe) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (uiState is RecipeDetailUiState.Success) {
                        if (uiState.recipe.sourceUrl != null) {
                            IconButton(onClick = { onShare(uiState.recipe) }) {
                                Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.share))
                            }
                        }
                        IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("favorite_button")) {
                            if (uiState.isFavorite) {
                                Icon(
                                    Icons.Filled.Favorite,
                                    contentDescription = stringResource(R.string.remove_from_favorites),
                                    tint = LocalFoodyAccents.current.likes,
                                )
                            } else {
                                Icon(Icons.Filled.FavoriteBorder, contentDescription = stringResource(R.string.add_to_favorites))
                            }
                        }
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (uiState) {
                RecipeDetailUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                RecipeDetailUiState.NotFound -> MessageState(
                    icon = Icons.Outlined.Restaurant,
                    title = stringResource(R.string.recipe_not_found),
                    body = null,
                )
                is RecipeDetailUiState.Success -> RecipeDetailContent(uiState.recipe, onOpenSource)
            }
        }
    }
}

@Composable
private fun RecipeDetailContent(recipe: Recipe, onOpenSource: (String) -> Unit) {
    val accents = LocalFoodyAccents.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("recipe_detail"),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth().aspectRatio(16f / 10f),
            ) {
                RecipeImage(largeRecipeImageUrl(recipe.imageUrl), Modifier.fillMaxSize())
            }
        }
        item {
            Column(Modifier.padding(16.dp)) {
                Text(recipe.title, style = MaterialTheme.typography.headlineSmall)
                if (recipe.sourceName != null) {
                    Text(
                        stringResource(R.string.by_source, recipe.sourceName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatTile(Icons.Outlined.Schedule, recipe.readyInMinutes.toString(), stringResource(R.string.stat_minutes), accents.time)
                    if (recipe.servings > 0) {
                        StatTile(Icons.Outlined.People, recipe.servings.toString(), stringResource(R.string.stat_servings), MaterialTheme.colorScheme.primary)
                    }
                    StatTile(Icons.Outlined.ThumbUp, recipe.likes.toString(), stringResource(R.string.stat_likes), accents.likes)
                }
                Spacer(Modifier.height(12.dp))
                DietBadges(recipe.diet)
                if (recipe.summary.isNotEmpty()) {
                    SectionTitle(stringResource(R.string.about))
                    ExpandableText(recipe.summary)
                }
                if (recipe.ingredients.isNotEmpty()) {
                    SectionTitle(stringResource(R.string.ingredients_count, recipe.ingredients.size))
                }
            }
        }
        itemsIndexed(recipe.ingredients, key = { index, it -> "ingredient_${index}_${it.original}" }) { index, ingredient ->
            Column(Modifier.padding(horizontal = 16.dp)) {
                Row(Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(8.dp).padding(0.dp),
                    ) { Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxSize()) {} }
                    Spacer(Modifier.width(12.dp))
                    Text(ingredient.original, style = MaterialTheme.typography.bodyLarge)
                }
                if (index < recipe.ingredients.lastIndex) HorizontalDivider()
            }
        }
        if (recipe.steps.isNotEmpty()) {
            item { Box(Modifier.padding(horizontal = 16.dp)) { SectionTitle(stringResource(R.string.instructions)) } }
            itemsIndexed(recipe.steps, key = { index, _ -> "step_$index" }) { index, step ->
                Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(28.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("${index + 1}", style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(step, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                }
            }
        }
        if (recipe.sourceUrl != null) {
            item {
                Button(
                    onClick = { onOpenSource(recipe.sourceUrl) },
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.open_full_recipe))
                }
            }
        }
    }
}

/** Spoonacular summaries can run to a dozen lines; show the start and let the user expand it. */
@Composable
private fun ExpandableText(text: String, collapsedLines: Int = 4) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var overflows by remember { mutableStateOf(false) }
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = if (expanded) Int.MAX_VALUE else collapsedLines,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { if (!expanded) overflows = it.hasVisualOverflow },
        modifier = Modifier.testTag("recipe_summary"),
    )
    if (overflows || expanded) {
        TextButton(onClick = { expanded = !expanded }, contentPadding = PaddingValues(0.dp)) {
            Text(stringResource(if (expanded) R.string.show_less else R.string.read_more))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp),
    )
}

@Composable
private fun StatTile(icon: ImageVector, value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = color)
        Text(value, style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun Context.openUrl(url: String) {
    try {
        CustomTabsIntent.Builder().setShowTitle(true).build().launchUrl(this, url.toUri())
    } catch (_: ActivityNotFoundException) {
        // No browser installed: nothing sensible to do.
    }
}

private fun Context.shareRecipe(recipe: Recipe) {
    val url = recipe.sourceUrl ?: return
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, recipe.title, url))
    }
    startActivity(Intent.createChooser(send, null))
}
