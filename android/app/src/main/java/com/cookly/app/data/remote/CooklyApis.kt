package com.cookly.app.data.remote

import com.cookly.app.data.models.ChatRequestDto
import com.cookly.app.data.models.ChatResponseDto
import com.cookly.app.data.models.CookingGuideRequestDto
import com.cookly.app.data.models.MealDbSearchResponse
import com.cookly.app.domain.models.AiCookingGuide
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface TheMealDbApi {
    @GET("api/json/v1/1/search.php")
    suspend fun searchMeals(@Query("s") query: String): MealDbSearchResponse

    @GET("api/json/v1/1/lookup.php")
    suspend fun lookupMeal(@Query("i") id: String): MealDbSearchResponse

    @GET("api/json/v1/1/filter.php")
    suspend fun filterByCategory(@Query("c") category: String): MealDbSearchResponse
}

interface CooklyAiBackendApi {
    @POST("api/cooking-guide")
    suspend fun generateCookingGuide(@Body request: CookingGuideRequestDto): AiCookingGuide

    @POST("api/chat")
    suspend fun sendChatMessage(@Body request: ChatRequestDto): ChatResponseDto
}

class FirebaseAuthInterceptor(
    private val firebaseAuth: FirebaseAuth,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        // Only attach Firebase ID tokens to Cookly's own backend, never to third-party APIs like TheMealDB.
        val isMealDbRequest = original.url.host.contains("themealdb.com", ignoreCase = true)
        val user = if (isMealDbRequest) null else firebaseAuth.currentUser
        val token = if (user != null) {
            try {
                runBlocking { user.getIdToken(false).await().token }
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }

        val request = if (!token.isNullOrBlank()) {
            original.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        return chain.proceed(request)
    }
}
