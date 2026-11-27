package com.cookly.app.domain.repositories

import android.app.Activity
import com.cookly.app.core.utils.Resource
import com.cookly.app.domain.models.AiCookingGuide
import com.cookly.app.domain.models.ChatMessage
import com.cookly.app.domain.models.Recipe
import com.cookly.app.domain.models.UserProfile
import kotlinx.coroutines.flow.Flow

sealed interface AuthSessionState {
    data object Loading : AuthSessionState
    data class Authenticated(val profile: UserProfile) : AuthSessionState
    data object Unauthenticated : AuthSessionState
}

interface AuthRepository {
    val currentUid: String?
    fun observeAuthSession(): Flow<AuthSessionState>
    fun observeAuthState(): Flow<UserProfile?>
    suspend fun login(email: String, password: String): Resource<UserProfile>
    suspend fun register(email: String, password: String): Resource<UserProfile>
    suspend fun signInWithGoogle(activity: Activity): Resource<UserProfile>
    suspend fun sendPasswordReset(email: String): Resource<Unit>
    suspend fun markOnboardingCompleted(uid: String): Resource<Unit>
    suspend fun updateProfile(uid: String, displayName: String, avatarUrl: String): Resource<Unit>
    suspend fun updatePassword(newPassword: String): Resource<Unit>
    suspend fun incrementGuidesCooked(uid: String): Resource<Unit>
    suspend fun logout()
}

interface RecipeRepository {
    fun getAllRecipes(): List<Recipe>
    suspend fun loadCatalog(): List<Recipe>
    suspend fun searchRecipes(query: String, category: String? = null): Resource<List<Recipe>>
    fun getRecipeById(recipeId: String): Recipe?
    suspend fun fetchRecipeById(recipeId: String): Recipe?
}

interface SavedRecipesRepository {
    fun observeSavedRecipes(uid: String): Flow<List<Recipe>>
    suspend fun saveRecipe(uid: String, recipe: Recipe): Resource<Unit>
    suspend fun removeRecipe(uid: String, recipeId: String): Resource<Unit>
    suspend fun clearAll(uid: String): Resource<Unit>
}

interface AiRepository {
    suspend fun generateCookingGuide(
        recipe: Recipe,
        dietaryPreference: String? = null,
    ): Resource<AiCookingGuide>

    suspend fun loadChatHistory(
        uid: String,
        recipeId: String?,
    ): List<ChatMessage>

    suspend fun sendChatMessage(
        uid: String,
        recipe: Recipe?,
        history: List<ChatMessage>,
        message: String,
        userName: String,
    ): Resource<String>
}
