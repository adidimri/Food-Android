package com.adidimri.foody.data.remote

import com.adidimri.foody.data.remote.dto.JokeDto
import com.adidimri.foody.data.remote.dto.RecipeSearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/** The two Spoonacular endpoints the app uses. The API key is added by [ApiKeyInterceptor]. */
interface SpoonacularApi {

    @GET("recipes/complexSearch")
    suspend fun searchRecipes(
        @Query("query") query: String?,
        @Query("type") type: String?,
        @Query("diet") diet: String?,
        @Query("number") number: Int = PAGE_SIZE,
        @Query("addRecipeInformation") addRecipeInformation: Boolean = true,
        @Query("addRecipeInstructions") addRecipeInstructions: Boolean = true,
        @Query("fillIngredients") fillIngredients: Boolean = true,
    ): RecipeSearchResponseDto

    @GET("food/jokes/random")
    suspend fun randomJoke(): JokeDto

    companion object {
        /** Kept small: every result costs Spoonacular quota points. */
        const val PAGE_SIZE = 20
    }
}
