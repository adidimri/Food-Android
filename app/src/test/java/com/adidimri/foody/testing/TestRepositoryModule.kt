package com.adidimri.foody.testing

import com.adidimri.foody.core.result.Outcome
import com.adidimri.foody.data.preferences.UserPreferences
import com.adidimri.foody.data.repository.JokeRepository
import com.adidimri.foody.data.repository.RecipeRepository
import com.adidimri.foody.di.RepositoryModule
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/**
 * Replaces the real repositories in every @HiltAndroidTest, so the whole app runs against
 * in-memory fakes: no network, no real database.
 */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [RepositoryModule::class])
object TestRepositoryModule {

    @Provides
    @Singleton
    fun provideFakeRecipeRepository(): FakeRecipeRepository = FakeRecipeRepository()

    @Provides
    fun provideRecipeRepository(fake: FakeRecipeRepository): RecipeRepository = fake

    @Provides
    @Singleton
    fun provideJokeRepository(): JokeRepository = FakeJokeRepository().apply {
        results += Outcome.Success("Why did the tomato blush? Because it saw the salad dressing!")
        results += Outcome.Success("I'm on a seafood diet. I see food, and I eat it.")
    }

    @Provides
    @Singleton
    fun provideUserPreferences(): UserPreferences = FakeUserPreferences()
}
