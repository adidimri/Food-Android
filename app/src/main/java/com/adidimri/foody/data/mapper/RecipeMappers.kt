package com.adidimri.foody.data.mapper

import com.adidimri.foody.core.model.DietFlags
import com.adidimri.foody.core.model.Ingredient
import com.adidimri.foody.core.model.Recipe
import com.adidimri.foody.data.local.CachedRecipeEntity
import com.adidimri.foody.data.local.FavoriteRecipeEntity
import com.adidimri.foody.data.local.RecipeColumns
import com.adidimri.foody.data.local.StoredIngredient
import com.adidimri.foody.data.remote.dto.RecipeDto
import org.jsoup.Jsoup

// Network -> domain

fun RecipeDto.toDomain(): Recipe = Recipe(
    id = id,
    title = title?.trim().orEmpty(),
    imageUrl = image?.takeIf { it.isNotBlank() },
    summary = summary?.let(::htmlToPlainText).orEmpty(),
    readyInMinutes = readyInMinutes?.coerceAtLeast(0) ?: 0,
    servings = servings?.coerceAtLeast(0) ?: 0,
    likes = aggregateLikes?.coerceAtLeast(0) ?: 0,
    sourceName = sourceName?.takeIf { it.isNotBlank() },
    sourceUrl = sourceUrl?.takeIf { it.startsWith("http") },
    diet = DietFlags(
        vegan = vegan,
        vegetarian = vegetarian,
        glutenFree = glutenFree,
        dairyFree = dairyFree,
        veryHealthy = veryHealthy,
        cheap = cheap,
    ),
    ingredients = extendedIngredients.orEmpty()
        .mapNotNull { dto ->
            val name = dto.name?.trim().orEmpty()
            val original = dto.original?.trim().orEmpty().ifEmpty { name }
            if (original.isEmpty()) null
            else Ingredient(name = name, original = original, amount = dto.amount ?: 0.0, unit = dto.unit.orEmpty())
        }
        // The API repeats an ingredient when it is used in several steps.
        .distinctBy { it.original.lowercase() },
    steps = analyzedInstructions.orEmpty()
        .flatMap { it.steps }
        .mapNotNull { it.step?.trim()?.takeIf(String::isNotEmpty) },
)

/**
 * Spoonacular summaries are HTML (`<b>`, `<a href>`, entities). v1 rendered the raw tags.
 * Jsoup parses them properly, including entities such as `&amp;`.
 */
fun htmlToPlainText(html: String): String =
    Jsoup.parse(html).text().replace(Regex("\\s+"), " ").trim()

// Domain <-> database

fun Recipe.toColumns(): RecipeColumns = RecipeColumns(
    id = id,
    title = title,
    imageUrl = imageUrl,
    summary = summary,
    readyInMinutes = readyInMinutes,
    servings = servings,
    likes = likes,
    sourceName = sourceName,
    sourceUrl = sourceUrl,
    vegan = diet.vegan,
    vegetarian = diet.vegetarian,
    glutenFree = diet.glutenFree,
    dairyFree = diet.dairyFree,
    veryHealthy = diet.veryHealthy,
    cheap = diet.cheap,
    ingredients = ingredients.map { StoredIngredient(it.name, it.original, it.amount, it.unit) },
    steps = steps,
)

fun RecipeColumns.toDomain(): Recipe = Recipe(
    id = id,
    title = title,
    imageUrl = imageUrl,
    summary = summary,
    readyInMinutes = readyInMinutes,
    servings = servings,
    likes = likes,
    sourceName = sourceName,
    sourceUrl = sourceUrl,
    diet = DietFlags(vegan, vegetarian, glutenFree, dairyFree, veryHealthy, cheap),
    ingredients = ingredients.map { Ingredient(it.name, it.original, it.amount, it.unit) },
    steps = steps,
)

fun Recipe.toCachedEntity(position: Int) = CachedRecipeEntity(toColumns(), position)

fun Recipe.toFavoriteEntity(savedAt: Long) = FavoriteRecipeEntity(toColumns(), savedAt)
