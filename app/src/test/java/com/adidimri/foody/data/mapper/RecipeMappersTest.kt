package com.adidimri.foody.data.mapper

import com.adidimri.foody.data.remote.dto.IngredientDto
import com.adidimri.foody.data.remote.dto.InstructionDto
import com.adidimri.foody.data.remote.dto.RecipeDto
import com.adidimri.foody.data.remote.dto.StepDto
import com.adidimri.foody.testing.TestData
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RecipeMappersTest {

    @Test
    fun `html summary becomes plain text with entities decoded`() {
        val text = htmlToPlainText("Try <b>this</b> &amp; <a href=\"x\">that</a>.\n\n  Done")
        assertThat(text).isEqualTo("Try this & that. Done")
    }

    @Test
    fun `missing optional fields get safe defaults`() {
        val recipe = RecipeDto(id = 7).toDomain()

        assertThat(recipe.title).isEmpty()
        assertThat(recipe.imageUrl).isNull()
        assertThat(recipe.summary).isEmpty()
        assertThat(recipe.readyInMinutes).isEqualTo(0)
        assertThat(recipe.likes).isEqualTo(0)
        assertThat(recipe.ingredients).isEmpty()
        assertThat(recipe.steps).isEmpty()
    }

    @Test
    fun `negative numbers are clamped and invalid source urls dropped`() {
        val recipe = RecipeDto(id = 1, readyInMinutes = -5, aggregateLikes = -1, sourceUrl = "javascript:alert(1)").toDomain()

        assertThat(recipe.readyInMinutes).isEqualTo(0)
        assertThat(recipe.likes).isEqualTo(0)
        assertThat(recipe.sourceUrl).isNull()
    }

    @Test
    fun `duplicate and empty ingredients are removed`() {
        val recipe = RecipeDto(
            id = 1,
            extendedIngredients = listOf(
                IngredientDto(name = "salt", original = "1 tsp Salt"),
                IngredientDto(name = "salt", original = "1 tsp salt"),
                IngredientDto(name = "pepper", original = null),
                IngredientDto(name = null, original = null),
            ),
        ).toDomain()

        assertThat(recipe.ingredients.map { it.original }).containsExactly("1 tsp Salt", "pepper").inOrder()
    }

    @Test
    fun `steps from every instruction block are flattened in order and blanks skipped`() {
        val recipe = RecipeDto(
            id = 1,
            analyzedInstructions = listOf(
                InstructionDto(listOf(StepDto(1, "Boil water."), StepDto(2, " "))),
                InstructionDto(listOf(StepDto(1, "Make the sauce."))),
            ),
        ).toDomain()

        assertThat(recipe.steps).containsExactly("Boil water.", "Make the sauce.").inOrder()
    }

    @Test
    fun `diet flags are mapped`() {
        val diet = RecipeDto(id = 1, vegan = true, glutenFree = true, cheap = true).toDomain().diet

        assertThat(diet.vegan).isTrue()
        assertThat(diet.glutenFree).isTrue()
        assertThat(diet.cheap).isTrue()
        assertThat(diet.vegetarian).isFalse()
    }

    @Test
    fun `domain to database and back is lossless`() {
        TestData.all.forEach { recipe ->
            assertThat(recipe.toColumns().toDomain()).isEqualTo(recipe)
        }
    }

    @Test
    fun `cached and favorite entities carry position and timestamp`() {
        assertThat(TestData.shakshuka.toCachedEntity(position = 3).position).isEqualTo(3)
        assertThat(TestData.shakshuka.toFavoriteEntity(savedAt = 42L).savedAt).isEqualTo(42L)
    }
}
