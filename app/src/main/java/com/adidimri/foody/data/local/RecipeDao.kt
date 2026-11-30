package com.adidimri.foody.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {

    @Query("SELECT * FROM cached_recipes ORDER BY position ASC")
    fun observeCachedRecipes(): Flow<List<CachedRecipeEntity>>

    @Query("SELECT * FROM cached_recipes WHERE id = :id")
    fun observeCachedRecipe(id: Int): Flow<CachedRecipeEntity?>

    /** Swaps the whole cache in one transaction, so observers never see a half-written list. */
    @Transaction
    suspend fun replaceCache(recipes: List<CachedRecipeEntity>) {
        clearCache()
        insertCached(recipes)
    }

    @Query("DELETE FROM cached_recipes")
    suspend fun clearCache()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCached(recipes: List<CachedRecipeEntity>)

    @Query("SELECT * FROM favorite_recipes ORDER BY saved_at DESC")
    fun observeFavorites(): Flow<List<FavoriteRecipeEntity>>

    @Query("SELECT * FROM favorite_recipes WHERE id = :id")
    fun observeFavorite(id: Int): Flow<FavoriteRecipeEntity?>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_recipes WHERE id = :id)")
    fun observeIsFavorite(id: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteRecipeEntity)

    @Query("DELETE FROM favorite_recipes WHERE id = :id")
    suspend fun deleteFavorite(id: Int)
}
