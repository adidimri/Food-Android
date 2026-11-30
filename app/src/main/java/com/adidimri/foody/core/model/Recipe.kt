package com.adidimri.foody.core.model

/** A recipe as the UI sees it. Free of any network, database or Android types. */
data class Recipe(
    val id: Int,
    val title: String,
    val imageUrl: String?,
    /** Plain-text summary. The API returns HTML; it is converted once, in the mapper. */
    val summary: String,
    val readyInMinutes: Int,
    val servings: Int,
    val likes: Int,
    val sourceName: String?,
    val sourceUrl: String?,
    val diet: DietFlags,
    val ingredients: List<Ingredient>,
    val steps: List<String>,
)

data class DietFlags(
    val vegan: Boolean = false,
    val vegetarian: Boolean = false,
    val glutenFree: Boolean = false,
    val dairyFree: Boolean = false,
    val veryHealthy: Boolean = false,
    val cheap: Boolean = false,
)

data class Ingredient(
    val name: String,
    /** The ingredient line as written in the recipe, e.g. "2 cups of flour". */
    val original: String,
    val amount: Double,
    val unit: String,
)
