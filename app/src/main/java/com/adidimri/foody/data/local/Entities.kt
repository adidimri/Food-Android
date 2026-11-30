package com.adidimri.foody.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index

/** Columns shared by the search cache and favorites. Embedded in both tables. */
data class RecipeColumns(
    val id: Int,
    val title: String,
    @ColumnInfo(name = "image_url") val imageUrl: String?,
    val summary: String,
    @ColumnInfo(name = "ready_in_minutes") val readyInMinutes: Int,
    val servings: Int,
    val likes: Int,
    @ColumnInfo(name = "source_name") val sourceName: String?,
    @ColumnInfo(name = "source_url") val sourceUrl: String?,
    val vegan: Boolean,
    val vegetarian: Boolean,
    @ColumnInfo(name = "gluten_free") val glutenFree: Boolean,
    @ColumnInfo(name = "dairy_free") val dairyFree: Boolean,
    @ColumnInfo(name = "very_healthy") val veryHealthy: Boolean,
    val cheap: Boolean,
    /** JSON, see [Converters]. Only ever read together with the recipe. */
    val ingredients: List<StoredIngredient>,
    val steps: List<String>,
)

/**
 * The results of the last successful search, in API order. Replaced as a whole on every
 * refresh, so it never mixes results from different filters.
 */
@Entity(tableName = "cached_recipes", primaryKeys = ["id"], indices = [Index("position")])
data class CachedRecipeEntity(
    @Embedded val recipe: RecipeColumns,
    val position: Int,
)

/**
 * A full snapshot of every recipe the user saved. Independent from the cache, so favorites
 * keep working offline after the search results change.
 */
@Entity(tableName = "favorite_recipes", primaryKeys = ["id"], indices = [Index("saved_at")])
data class FavoriteRecipeEntity(
    @Embedded val recipe: RecipeColumns,
    @ColumnInfo(name = "saved_at") val savedAt: Long,
)

@kotlinx.serialization.Serializable
data class StoredIngredient(
    val name: String,
    val original: String,
    val amount: Double,
    val unit: String,
)
