package com.adidimri.foody.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.adidimri.foody.BuildConfig
import com.adidimri.foody.data.local.FoodyDatabase
import com.adidimri.foody.data.local.RecipeDao
import com.adidimri.foody.data.preferences.DataStoreUserPreferences
import com.adidimri.foody.data.preferences.UserPreferences
import com.adidimri.foody.data.remote.ApiConfig
import com.adidimri.foody.data.remote.ApiKeyInterceptor
import com.adidimri.foody.data.remote.SpoonacularApi
import com.adidimri.foody.data.repository.DefaultJokeRepository
import com.adidimri.foody.data.repository.JokeRepository
import com.adidimri.foody.data.repository.OfflineFirstRecipeRepository
import com.adidimri.foody.data.repository.RecipeRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.time.Clock
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

// Top-level so there is exactly one DataStore per file in the process. v1 declared the
// delegate inside an @ActivityRetainedScoped class, which can create a second instance for the
// same file and crash with "There are multiple DataStores active for the same file".
private val Context.userPreferencesDataStore by preferencesDataStore(name = "foody_preferences")

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideApiConfig(): ApiConfig = ApiConfig(
        baseUrl = BuildConfig.SPOONACULAR_BASE_URL,
        apiKey = BuildConfig.SPOONACULAR_API_KEY,
    )

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(config: ApiConfig): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(ApiKeyInterceptor(config.apiKey))
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BASIC
                        redactHeader(ApiKeyInterceptor.HEADER)
                    },
                )
            }
        }
        .build()

    @Provides
    @Singleton
    fun provideSpoonacularApi(config: ApiConfig, client: OkHttpClient, json: Json): SpoonacularApi =
        Retrofit.Builder()
            .baseUrl(config.baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(SpoonacularApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FoodyDatabase =
        Room.databaseBuilder(context, FoodyDatabase::class.java, FoodyDatabase.NAME).build()

    @Provides
    fun provideRecipeDao(database: FoodyDatabase): RecipeDao = database.recipeDao()

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.userPreferencesDataStore

    @Provides
    @Singleton
    fun provideClock(): Clock = Clock.systemDefaultZone()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindRecipeRepository(impl: OfflineFirstRecipeRepository): RecipeRepository

    @Binds
    abstract fun bindJokeRepository(impl: DefaultJokeRepository): JokeRepository

    @Binds
    abstract fun bindUserPreferences(impl: DataStoreUserPreferences): UserPreferences
}
