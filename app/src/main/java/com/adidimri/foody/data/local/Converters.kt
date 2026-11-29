package com.adidimri.foody.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

/** Stores small lists as JSON. They are never queried individually, so a join table isn't worth it. */
class Converters {
    @TypeConverter
    fun ingredientsToJson(value: List<StoredIngredient>): String = json.encodeToString(value)

    @TypeConverter
    fun jsonToIngredients(value: String): List<StoredIngredient> = json.decodeFromString(value)

    @TypeConverter
    fun stepsToJson(value: List<String>): String = json.encodeToString(value)

    @TypeConverter
    fun jsonToSteps(value: String): List<String> = json.decodeFromString(value)

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
