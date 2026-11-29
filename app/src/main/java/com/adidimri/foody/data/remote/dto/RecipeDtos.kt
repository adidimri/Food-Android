package com.adidimri.foody.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Network models for https://spoonacular.com/food-api/docs. Every field has a default so a
// missing or null value in a response never crashes parsing (v1 declared them non-null).

@Serializable
data class RecipeSearchResponseDto(
    val results: List<RecipeDto> = emptyList(),
    val totalResults: Int = 0,
)

@Serializable
data class RecipeDto(
    val id: Int,
    val title: String? = null,
    val image: String? = null,
    val summary: String? = null,
    val readyInMinutes: Int? = null,
    val servings: Int? = null,
    val aggregateLikes: Int? = null,
    val sourceName: String? = null,
    val sourceUrl: String? = null,
    val vegan: Boolean = false,
    val vegetarian: Boolean = false,
    val glutenFree: Boolean = false,
    val dairyFree: Boolean = false,
    val veryHealthy: Boolean = false,
    val cheap: Boolean = false,
    val extendedIngredients: List<IngredientDto>? = null,
    val analyzedInstructions: List<InstructionDto>? = null,
)

@Serializable
data class IngredientDto(
    val name: String? = null,
    val original: String? = null,
    val amount: Double? = null,
    val unit: String? = null,
)

@Serializable
data class InstructionDto(
    val steps: List<StepDto> = emptyList(),
)

@Serializable
data class StepDto(
    val number: Int = 0,
    val step: String? = null,
)

@Serializable
data class JokeDto(
    @SerialName("text") val text: String? = null,
)
