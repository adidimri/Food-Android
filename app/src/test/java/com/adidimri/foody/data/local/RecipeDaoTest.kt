package com.adidimri.foody.data.local

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adidimri.foody.data.mapper.toCachedEntity
import com.adidimri.foody.data.mapper.toDomain
import com.adidimri.foody.data.mapper.toFavoriteEntity
import com.adidimri.foody.testing.TestData
import com.adidimri.foody.testing.inMemoryDatabase
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Real SQL against an in-memory Room database, on Android 8.0, 9 and 16. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [26, 28, 36])
class RecipeDaoTest {

    private lateinit var database: FoodyDatabase
    private lateinit var dao: RecipeDao

    @Before
    fun setUp() {
        database = inMemoryDatabase()
        dao = database.recipeDao()
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun cachedRecipes_areReturnedInApiOrder() = runTest {
        val recipes = listOf(TestData.pancakes, TestData.shakshuka, TestData.buddhaBowl)
        dao.replaceCache(recipes.mapIndexed { i, r -> r.toCachedEntity(i) })

        val ids = dao.observeCachedRecipes().first().map { it.recipe.id }
        assertThat(ids).containsExactly(TestData.pancakes.id, TestData.shakshuka.id, TestData.buddhaBowl.id).inOrder()
    }

    @Test
    fun replaceCache_dropsPreviousResults() = runTest {
        dao.replaceCache(listOf(TestData.shakshuka.toCachedEntity(0), TestData.pancakes.toCachedEntity(1)))
        dao.replaceCache(listOf(TestData.lemonSalmon.toCachedEntity(0)))

        val cached = dao.observeCachedRecipes().first()
        assertThat(cached.map { it.recipe.id }).containsExactly(TestData.lemonSalmon.id)
    }

    @Test
    fun ingredientsAndSteps_surviveTheRoundTrip() = runTest {
        dao.replaceCache(listOf(TestData.shakshuka.toCachedEntity(0)))

        val stored = dao.observeCachedRecipe(TestData.shakshuka.id).first()
        assertThat(stored?.recipe?.toDomain()).isEqualTo(TestData.shakshuka)
    }

    @Test
    fun favorites_newestFirst_andIndependentFromCache() = runTest {
        dao.insertFavorite(TestData.shakshuka.toFavoriteEntity(savedAt = 1_000))
        dao.insertFavorite(TestData.pancakes.toFavoriteEntity(savedAt = 2_000))
        dao.clearCache()

        val ids = dao.observeFavorites().first().map { it.recipe.id }
        assertThat(ids).containsExactly(TestData.pancakes.id, TestData.shakshuka.id).inOrder()
    }

    @Test
    fun isFavorite_tracksInsertAndDelete() = runTest {
        val id = TestData.buddhaBowl.id
        assertThat(dao.observeIsFavorite(id).first()).isFalse()

        dao.insertFavorite(TestData.buddhaBowl.toFavoriteEntity(savedAt = 1))
        assertThat(dao.observeIsFavorite(id).first()).isTrue()

        dao.deleteFavorite(id)
        assertThat(dao.observeIsFavorite(id).first()).isFalse()
    }

    @Test
    fun savingTheSameFavoriteTwice_keepsOneRow() = runTest {
        dao.insertFavorite(TestData.buddhaBowl.toFavoriteEntity(savedAt = 1))
        dao.insertFavorite(TestData.buddhaBowl.toFavoriteEntity(savedAt = 2))

        val favorites = dao.observeFavorites().first()
        assertThat(favorites).hasSize(1)
        assertThat(favorites.single().savedAt).isEqualTo(2)
    }
}
