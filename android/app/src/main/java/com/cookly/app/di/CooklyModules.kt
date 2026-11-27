package com.cookly.app.di

import com.cookly.app.BuildConfig
import com.cookly.app.data.remote.CooklyAiBackendApi
import com.cookly.app.data.remote.FirebaseAuthInterceptor
import com.cookly.app.data.remote.TheMealDbApi
import com.cookly.app.data.repositories.AiRepositoryImpl
import com.cookly.app.data.repositories.AuthRepositoryImpl
import com.cookly.app.data.repositories.RecipeRepositoryImpl
import com.cookly.app.data.repositories.SavedRecipesRepositoryImpl
import com.cookly.app.domain.repositories.AiRepository
import com.cookly.app.domain.repositories.AuthRepository
import com.cookly.app.domain.repositories.RecipeRepository
import com.cookly.app.domain.repositories.SavedRecipesRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkAndFirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(firebaseAuth: FirebaseAuth): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        return OkHttpClient.Builder()
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(FirebaseAuthInterceptor(firebaseAuth))
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    @Named("mealdb")
    fun provideMealDbRetrofit(client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://www.themealdb.com/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    @Named("cooklyBackend")
    fun provideBackendRetrofit(client: OkHttpClient, json: Json): Retrofit {
        val rawUrl = BuildConfig.COOKLY_BACKEND_URL.trim().ifBlank { "http://10.0.2.2:3000/" }
        val baseUrl = if (rawUrl.endsWith("/")) rawUrl else "$rawUrl/"
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideTheMealDbApi(@Named("mealdb") retrofit: Retrofit): TheMealDbApi =
        retrofit.create(TheMealDbApi::class.java)

    @Provides
    @Singleton
    fun provideCooklyAiBackendApi(@Named("cooklyBackend") retrofit: Retrofit): CooklyAiBackendApi =
        retrofit.create(CooklyAiBackendApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindingsModule {
    @Binds
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    abstract fun bindRecipeRepository(impl: RecipeRepositoryImpl): RecipeRepository

    @Binds
    abstract fun bindSavedRecipesRepository(impl: SavedRecipesRepositoryImpl): SavedRecipesRepository

    @Binds
    abstract fun bindAiRepository(impl: AiRepositoryImpl): AiRepository
}
