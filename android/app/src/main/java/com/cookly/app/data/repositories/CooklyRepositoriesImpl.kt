package com.cookly.app.data.repositories

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.cookly.app.BuildConfig
import com.cookly.app.core.utils.Resource
import com.cookly.app.data.local.SeedRecipes
import com.cookly.app.data.local.StitchImages
import com.cookly.app.data.models.AiIngredientRequestDto
import com.cookly.app.data.models.ChatHistoryItemDto
import com.cookly.app.data.models.ChatRecipeContextDto
import com.cookly.app.data.models.ChatRequestDto
import com.cookly.app.data.models.CookingGuideRequestDto
import com.cookly.app.data.models.MealDbMealDto
import com.cookly.app.data.remote.CooklyAiBackendApi
import com.cookly.app.data.remote.TheMealDbApi
import com.cookly.app.domain.models.AiCookingGuide
import com.cookly.app.domain.models.ChatMessage
import com.cookly.app.domain.models.CookingStep
import com.cookly.app.domain.models.Ingredient
import com.cookly.app.domain.models.Recipe
import com.cookly.app.domain.models.UserProfile
import com.cookly.app.domain.repositories.AiRepository
import com.cookly.app.domain.repositories.AuthRepository
import com.cookly.app.domain.repositories.AuthSessionState
import com.cookly.app.domain.repositories.RecipeRepository
import com.cookly.app.domain.repositories.SavedRecipesRepository
import com.cookly.app.domain.usecases.FilterRecipesUseCase
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json
import org.json.JSONObject
import retrofit2.HttpException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

private fun sanitizeFirestoreId(raw: String, fallback: String = "item"): String =
    raw.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        .trim('_')
        .ifBlank { fallback }
        .take(128)

private fun formatMemberYear(timestamp: Timestamp?): String {
    val cal = Calendar.getInstance()
    if (timestamp != null) {
        cal.time = timestamp.toDate()
    }
    return cal.get(Calendar.YEAR).toString()
}

private fun parseFirestoreIngredients(raw: Any?): List<Ingredient> {
    val list = raw as? List<*> ?: return emptyList()
    return list.mapNotNull { entry ->
        when (entry) {
            is Map<*, *> -> {
                val name = entry["name"]?.toString()?.trim().orEmpty()
                if (name.isEmpty()) null
                else Ingredient(
                    name = name,
                    quantity = entry["quantity"]?.toString()?.trim().orEmpty().ifBlank { "to taste" },
                    iconKey = entry["iconKey"]?.toString()?.trim().orEmpty().ifBlank { "restaurant" },
                )
            }
            is String -> entry.trim().takeIf { it.isNotEmpty() }?.let { Ingredient(it, "to taste") }
            else -> null
        }
    }
}

private fun parseFirestoreSteps(raw: Any?): List<CookingStep> {
    val list = raw as? List<*> ?: return emptyList()
    return list.mapIndexedNotNull { index, entry ->
        when (entry) {
            is Map<*, *> -> {
                val instruction = entry["instruction"]?.toString()?.trim().orEmpty()
                if (instruction.isEmpty()) null
                else CookingStep(
                    stepNumber = (entry["stepNumber"] as? Number)?.toInt() ?: (index + 1),
                    title = entry["title"]?.toString()?.trim().orEmpty().ifBlank { "Step ${index + 1}" },
                    instruction = instruction,
                    estimatedMinutes = ((entry["estimatedMinutes"] as? Number)?.toInt() ?: 5).coerceAtLeast(1),
                    temperatureTip = entry["temperatureTip"]?.toString()?.takeIf { it.isNotBlank() },
                    imageUrl = entry["imageUrl"]?.toString()?.takeIf { it.isNotBlank() },
                )
            }
            is String -> entry.trim().takeIf { it.isNotEmpty() }?.let {
                CookingStep(
                    stepNumber = index + 1,
                    title = "Step ${index + 1}",
                    instruction = it,
                    estimatedMinutes = 5,
                )
            }
            else -> null
        }
    }
}

private fun parseRecipeSnapshot(doc: DocumentSnapshot, fallbackStepsKey: String = "steps"): Recipe? {
    val title = doc.getString("title")?.trim().orEmpty()
    if (title.isEmpty()) return null
    val stepsRaw = doc.get(fallbackStepsKey) ?: doc.get("steps") ?: doc.get("instructions")
    return Recipe(
        id = doc.getString("recipeId") ?: doc.id,
        title = title,
        description = doc.getString("description").orEmpty(),
        category = doc.getString("category") ?: "Global Cuisine",
        cuisine = doc.getString("cuisine") ?: doc.getString("category") ?: "International",
        imageUrl = StitchImages.normalizeImageUrl(doc.getString("imageUrl").orEmpty()),
        prepTimeMinutes = (doc.getLong("prepTimeMinutes") ?: 10L).toInt(),
        cookTimeMinutes = (doc.getLong("cookTimeMinutes") ?: 20L).toInt(),
        difficulty = doc.getString("difficulty") ?: "Medium",
        servings = (doc.getLong("servings") ?: 4L).toInt(),
        ingredients = parseFirestoreIngredients(doc.get("ingredients")),
        steps = parseFirestoreSteps(stepsRaw),
    )
}

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : AuthRepository {

    override val currentUid: String?
        get() = auth.currentUser?.uid

    override fun observeAuthSession(): Flow<AuthSessionState> = callbackFlow {
        trySend(AuthSessionState.Loading)
        var profileRegistration: ListenerRegistration? = null

        val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            profileRegistration?.remove()
            profileRegistration = null

            val user = firebaseAuth.currentUser
            if (user == null) {
                trySend(AuthSessionState.Unauthenticated)
            } else {
                profileRegistration = firestore.collection("users").document(user.uid)
                    .addSnapshotListener { snap, error ->
                        if (snap != null && snap.exists()) {
                            trySend(AuthSessionState.Authenticated(mapUserProfile(user, snap)))
                        } else if (error != null || snap != null) {
                            trySend(AuthSessionState.Authenticated(fallbackProfile(user)))
                        }
                    }
            }
        }
        auth.addAuthStateListener(authListener)
        awaitClose {
            profileRegistration?.remove()
            auth.removeAuthStateListener(authListener)
        }
    }

    override fun observeAuthState(): Flow<UserProfile?> =
        observeAuthSession().map { (it as? AuthSessionState.Authenticated)?.profile }

    private fun mapUserProfile(user: FirebaseUser, snap: DocumentSnapshot): UserProfile = UserProfile(
        uid = user.uid,
        email = snap.getString("email") ?: user.email.orEmpty(),
        displayName = snap.getString("displayName") ?: user.displayName.orEmpty().ifBlank { "Chef" },
        avatarUrl = StitchImages.normalizeImageUrl(snap.getString("avatarUrl") ?: StitchImages.AVATAR_MAYA),
        onboardingCompleted = snap.getBoolean("onboardingCompleted") ?: false,
        aiGuidesCooked = (snap.getLong("aiGuidesCooked") ?: 0L).toInt(),
        memberSince = formatMemberYear(snap.getTimestamp("createdAt")),
    )

    private fun fallbackProfile(user: FirebaseUser): UserProfile = UserProfile(
        uid = user.uid,
        email = user.email.orEmpty(),
        displayName = user.displayName.orEmpty().ifBlank { "Chef" },
        avatarUrl = StitchImages.AVATAR_MAYA,
        onboardingCompleted = false,
        aiGuidesCooked = 0,
        memberSince = formatMemberYear(null),
    )

    override suspend fun login(email: String, password: String): Resource<UserProfile> = try {
        val cleanEmail = email.trim()
        val result = auth.signInWithEmailAndPassword(cleanEmail, password).await()
        val user = result.user ?: return Resource.Error("Authentication failed.")
        val snap = firestore.collection("users").document(user.uid).get().await()
        val profile = if (snap.exists()) {
            mapUserProfile(user, snap)
        } else {
            createProfileDoc(user.uid, user.email ?: cleanEmail, user.displayName.orEmpty().ifBlank { "Chef" })
        }
        Resource.Success(profile)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Sign in failed.", e)
    }

    override suspend fun register(email: String, password: String): Resource<UserProfile> = try {
        val cleanEmail = email.trim()
        val result = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
        val user = result.user ?: return Resource.Error("Account creation failed.")
        val derivedName = cleanEmail.substringBefore("@")
            .split(".", "_", "-")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
            .ifBlank { "Chef" }
            .take(80)

        user.updateProfile(
            UserProfileChangeRequest.Builder()
                .setDisplayName(derivedName)
                .build()
        ).await()

        val profile = createProfileDoc(user.uid, cleanEmail, derivedName)
        Resource.Success(profile)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Registration failed.", e)
    }

    override suspend fun signInWithGoogle(activity: Activity): Resource<UserProfile> = try {
        val authResult = try {
            val credentialManager = CredentialManager.create(activity)
            val googleOption = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val cred = result.credential
            if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                auth.signInWithCredential(GoogleAuthProvider.getCredential(googleCred.idToken, null)).await()
            } else {
                return Resource.Error("Unsupported Google credential returned.")
            }
        } catch (cancel: GetCredentialCancellationException) {
            return Resource.Error("Google sign-in cancelled.", cancel)
        } catch (_: GetCredentialException) {
            // Fallback for debug APKs without registered SHA-1 in Firebase Console
            val provider = OAuthProvider.newBuilder("google.com")
                .addCustomParameter("prompt", "select_account")
                .build()
            val pending = auth.pendingAuthResult
            if (pending != null) pending.await()
            else auth.startActivityForSignInWithProvider(activity, provider).await()
        }

        val user = authResult.user ?: return Resource.Error("Google authentication failed.")
        val snap = firestore.collection("users").document(user.uid).get().await()
        val profile = if (snap.exists()) {
            mapUserProfile(user, snap)
        } else {
            val safeName = user.displayName.orEmpty().ifBlank {
                user.email?.substringBefore("@").orEmpty().ifBlank { "Chef" }
            }
            val safeEmail = user.email.orEmpty().ifBlank { "${user.uid}@cookly.app" }
            val safeAvatar = user.photoUrl?.toString()?.takeIf { it.isNotBlank() } ?: StitchImages.AVATAR_MAYA
            createProfileDoc(user.uid, safeEmail, safeName, safeAvatar)
        }
        Resource.Success(profile)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Google sign-in failed.", e)
    }

    private suspend fun createProfileDoc(
        uid: String,
        email: String,
        name: String = "Chef",
        avatarUrl: String = StitchImages.AVATAR_MAYA,
    ): UserProfile {
        val safeName = name.trim().ifBlank { "Chef" }.take(80)
        val safeEmail = email.trim().take(254)
        val safeAvatar = StitchImages.normalizeImageUrl(avatarUrl.trim().ifBlank { StitchImages.AVATAR_MAYA }).take(1000)
        val data = hashMapOf(
            "uid" to uid,
            "email" to safeEmail,
            "displayName" to safeName,
            "avatarUrl" to safeAvatar,
            "onboardingCompleted" to false,
            "aiGuidesCooked" to 0,
            // Server timestamps are required by firestore.rules (`incoming().createdAt == request.time`)
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        firestore.collection("users").document(uid).set(data).await()
        return UserProfile(
            uid = uid,
            email = safeEmail,
            displayName = safeName,
            avatarUrl = safeAvatar,
            onboardingCompleted = false,
            aiGuidesCooked = 0,
            memberSince = formatMemberYear(null),
        )
    }

    override suspend fun sendPasswordReset(email: String): Resource<Unit> = try {
        auth.sendPasswordResetEmail(email.trim()).await()
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Could not send password reset email.", e)
    }

    override suspend fun markOnboardingCompleted(uid: String): Resource<Unit> = try {
        firestore.collection("users").document(uid).update(
            mapOf("onboardingCompleted" to true, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed to update onboarding status.", e)
    }

    override suspend fun updateProfile(uid: String, displayName: String, avatarUrl: String): Resource<Unit> = try {
        val safeName = displayName.trim().take(80)
        val safeAvatar = avatarUrl.trim().ifBlank { StitchImages.AVATAR_MAYA }.take(1000)
        auth.currentUser?.updateProfile(
            UserProfileChangeRequest.Builder().setDisplayName(safeName).build()
        )?.await()
        firestore.collection("users").document(uid).update(
            mapOf(
                "displayName" to safeName,
                "avatarUrl" to safeAvatar,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed to update profile.", e)
    }

    override suspend fun updatePassword(newPassword: String): Resource<Unit> = try {
        val user = auth.currentUser ?: return Resource.Error("Not signed in.")
        user.updatePassword(newPassword).await()
        Resource.Success(Unit)
    } catch (_: FirebaseAuthRecentLoginRequiredException) {
        Resource.Error("For security, please log out and sign back in before changing your password.")
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed to update password.", e)
    }

    override suspend fun incrementGuidesCooked(uid: String): Resource<Unit> = try {
        firestore.collection("users").document(uid).update(
            mapOf(
                "aiGuidesCooked" to FieldValue.increment(1),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed to increment count.", e)
    }

    override suspend fun logout() {
        auth.signOut()
    }
}

@Singleton
class RecipeRepositoryImpl @Inject constructor(
    private val mealDbApi: TheMealDbApi,
    private val filterRecipesUseCase: FilterRecipesUseCase,
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth,
) : RecipeRepository {

    private val recipeCache = ConcurrentHashMap<String, Recipe>().apply {
        SeedRecipes.allRecipes.forEach { put(it.id, it) }
    }

    private fun mapMealDbDto(dto: MealDbMealDto): Recipe {
        val ingredients = dto.extractIngredients()
        val steps = dto.strInstructions.orEmpty()
            .split("\n")
            .map { it.trim() }
            .filter { it.length > 10 }
            .take(12)
            .mapIndexed { idx, line -> CookingStep(idx + 1, "Step ${idx + 1}", line, 6) }
        return Recipe(
            id = "mealdb-${dto.idMeal}",
            title = dto.strMeal,
            description = "${dto.strArea ?: "Global"} ${dto.strCategory ?: "Recipe"}",
            category = dto.strCategory ?: "Global Cuisine",
            cuisine = dto.strArea ?: "International",
            imageUrl = dto.strMealThumb.orEmpty(),
            prepTimeMinutes = 15,
            cookTimeMinutes = (steps.size * 5).coerceAtLeast(15),
            difficulty = if (steps.size > 4) "Medium" else "Easy",
            servings = 4,
            ingredients = ingredients,
            steps = steps,
        )
    }

    override fun getAllRecipes(): List<Recipe> {
        val seededIds = SeedRecipes.allRecipes.map { it.id }.toSet()
        val extra = recipeCache.values.filter { !seededIds.contains(it.id) && !it.id.startsWith("mealdb-") }
        return SeedRecipes.allRecipes + extra
    }

    override suspend fun loadCatalog(): List<Recipe> {
        try {
            val snap = firestore.collection("recipes").get().await()
            snap.documents.mapNotNull { parseRecipeSnapshot(it, "steps") }.forEach { recipe ->
                recipeCache[recipe.id] = recipe
            }
        } catch (_: Exception) {
            // Keep curated local SeedRecipes fallback if /recipes is unpopulated or offline
        }
        return getAllRecipes()
    }

    override fun getRecipeById(recipeId: String): Recipe? =
        recipeCache[recipeId] ?: SeedRecipes.allRecipes.find { it.id == recipeId }

    override suspend fun fetchRecipeById(recipeId: String): Recipe? {
        val cached = getRecipeById(recipeId)
        if (cached != null && cached.steps.isNotEmpty() && cached.ingredients.isNotEmpty()) {
            return cached
        }

        if (recipeId.startsWith("mealdb-")) {
            val mealDbId = recipeId.removePrefix("mealdb-")
            try {
                val dto = mealDbApi.lookupMeal(mealDbId).meals?.firstOrNull()
                if (dto != null) {
                    val hydrated = mapMealDbDto(dto)
                    recipeCache[hydrated.id] = hydrated
                    return hydrated
                }
            } catch (_: Exception) {
                // Fall through to saved/cached fallbacks
            }
        }

        val safeId = sanitizeFirestoreId(recipeId)
        try {
            val doc = firestore.collection("recipes").document(safeId).get().await()
            if (doc.exists()) {
                parseRecipeSnapshot(doc, "steps")?.let {
                    recipeCache[it.id] = it
                    return it
                }
            }
        } catch (_: Exception) {
            // Ignore and check user saved recipes
        }

        val uid = firebaseAuth.currentUser?.uid
        if (!uid.isNullOrBlank()) {
            try {
                val savedDoc = firestore.collection("users").document(uid)
                    .collection("savedRecipes").document(safeId).get().await()
                if (savedDoc.exists()) {
                    parseRecipeSnapshot(savedDoc, "instructions")?.let {
                        recipeCache[it.id] = it
                        return it
                    }
                }
            } catch (_: Exception) {
                // Ignore
            }
        }

        return cached
    }

    override suspend fun searchRecipes(query: String, category: String?): Resource<List<Recipe>> {
        val catalog = getAllRecipes()
        val local = filterRecipesUseCase(catalog, query, category)
        val cleanQuery = query.trim()

        if (cleanQuery.length < 2) {
            val mappedCategory = mapCategoryToMealDb(category)
            if (cleanQuery.isEmpty() && mappedCategory != null) {
                try {
                    val stubs = mealDbApi.filterByCategory(mappedCategory).meals.orEmpty().take(8).map { dto ->
                        val recipe = mapMealDbDto(dto).copy(category = category ?: mappedCategory)
                        recipeCache.putIfAbsent(recipe.id, recipe)
                        recipeCache[recipe.id] ?: recipe
                    }
                    val merged = (local + stubs).distinctBy { it.title.lowercase() }
                    return Resource.Success(merged)
                } catch (_: Exception) {
                    return Resource.Success(local)
                }
            }
            return Resource.Success(local)
        }

        return try {
            val remoteAll = mealDbApi.searchMeals(cleanQuery).meals.orEmpty().take(12).map { dto ->
                val recipe = mapMealDbDto(dto)
                recipeCache[recipe.id] = recipe
                recipe
            }
            val remoteFiltered = if (!category.isNullOrBlank()) {
                filterRecipesUseCase(remoteAll, "", category)
            } else {
                remoteAll
            }
            val merged = (local + remoteFiltered).distinctBy { it.title.lowercase() }
            Resource.Success(merged)
        } catch (e: Exception) {
            if (local.isNotEmpty()) Resource.Success(local)
            else Resource.Error(e.localizedMessage ?: "Recipe search failed.", e)
        }
    }

    private fun mapCategoryToMealDb(category: String?): String? = when (category?.trim()?.lowercase()) {
        "desserts" -> "Dessert"
        "pasta & noodles" -> "Pasta"
        "breakfast" -> "Breakfast"
        "salads", "soups" -> "Side"
        "indian cuisine", "bangladeshi cuisine" -> null // Handled by curated local catalog
        else -> null
    }
}

@Singleton
class SavedRecipesRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
) : SavedRecipesRepository {

    override fun observeSavedRecipes(uid: String): Flow<List<Recipe>> = callbackFlow {
        val reg = firestore.collection("users").document(uid)
            .collection("savedRecipes")
            .orderBy("savedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val recipes = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    parseRecipeSnapshot(doc, "instructions")
                }
                trySend(recipes)
            }
        awaitClose { reg.remove() }
    }

    override suspend fun saveRecipe(uid: String, recipe: Recipe): Resource<Unit> = try {
        val safeId = sanitizeFirestoreId(recipe.id, "recipe")
        val docRef = firestore.collection("users").document(uid)
            .collection("savedRecipes").document(safeId)

        val ingredientsPayload = recipe.ingredients.take(50).map { ing ->
            mapOf(
                "name" to ing.name.take(120),
                "quantity" to ing.quantity.take(80),
                "iconKey" to ing.iconKey.take(40),
            )
        }
        val instructionsPayload = recipe.steps.take(30).map { step ->
            buildMap<String, Any> {
                put("stepNumber", step.stepNumber)
                put("title", step.title.take(140))
                put("instruction", step.instruction.take(1000))
                put("estimatedMinutes", step.estimatedMinutes.coerceIn(1, 300))
                step.temperatureTip?.takeIf { it.isNotBlank() }?.let { put("temperatureTip", it.take(120)) }
                step.imageUrl?.takeIf { it.isNotBlank() }?.let { put("imageUrl", it.take(1000)) }
            }
        }
        val safeServings = recipe.servings.coerceIn(1, 50)

        val existing = docRef.get().await()
        if (existing.exists()) {
            // Strictly adheres to firestore.rules update allowlist: ['instructions', 'ingredients', 'servings', 'savedAt']
            docRef.update(
                mapOf(
                    "instructions" to instructionsPayload,
                    "ingredients" to ingredientsPayload,
                    "servings" to safeServings,
                    "savedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } else {
            val validDifficulties = setOf("Easy", "Medium", "Chef Level")
            val safeDifficulty = if (recipe.difficulty in validDifficulties) recipe.difficulty else "Medium"
            val payload = hashMapOf(
                "recipeId" to safeId,
                "userId" to uid,
                "title" to recipe.title.ifBlank { "Recipe" }.take(160),
                "description" to recipe.description.take(1000),
                "category" to recipe.category.ifBlank { "Global" }.take(64),
                "imageUrl" to recipe.imageUrl.take(1000),
                "prepTimeMinutes" to recipe.prepTimeMinutes.coerceIn(0, 1440),
                "cookTimeMinutes" to recipe.cookTimeMinutes.coerceIn(0, 1440),
                "difficulty" to safeDifficulty,
                "servings" to safeServings,
                "ingredients" to ingredientsPayload,
                "instructions" to instructionsPayload,
                "savedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
        }
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed to save recipe.", e)
    }

    override suspend fun removeRecipe(uid: String, recipeId: String): Resource<Unit> = try {
        val safeId = sanitizeFirestoreId(recipeId, "recipe")
        firestore.collection("users").document(uid)
            .collection("savedRecipes").document(safeId)
            .delete().await()
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed to remove recipe.", e)
    }

    override suspend fun clearAll(uid: String): Resource<Unit> = try {
        val docs = firestore.collection("users").document(uid).collection("savedRecipes").get().await()
        docs.documents.chunked(450).forEach { chunk ->
            val batch = firestore.batch()
            chunk.forEach { batch.delete(it.reference) }
            batch.commit().await()
        }
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed to clear saved recipes.", e)
    }
}

@Singleton
class AiRepositoryImpl @Inject constructor(
    private val aiApi: CooklyAiBackendApi,
    private val firestore: FirebaseFirestore,
    private val json: Json,
) : AiRepository {

    private fun buildConversationId(uid: String, recipeId: String?): String {
        val safeRecipe = sanitizeFirestoreId(recipeId.orEmpty(), "general")
        return sanitizeFirestoreId("${uid}_$safeRecipe", uid)
    }

    private fun parseAiError(e: Exception, fallback: String): String {
        val raw = e.localizedMessage.orEmpty()
        if (raw.contains("has not been used in project", ignoreCase = true) ||
            raw.contains("PERMISSION_DENIED", ignoreCase = true) ||
            raw.contains("API_KEY_SERVICE_BLOCKED", ignoreCase = true) ||
            raw.contains("FirebaseAIException", ignoreCase = true) && raw.contains("403")
        ) {
            return "Enable Firebase AI Logic (free Spark plan, no billing needed) in Firebase Console → AI Logic → Get started → Gemini Developer API."
        }
        if (e is HttpException) {
            val code = e.code()
            val body = try {
                e.response()?.errorBody()?.string().orEmpty()
            } catch (_: Exception) {
                ""
            }
            val jsonError = try {
                JSONObject(body).optString("error").takeIf { it.isNotBlank() }
            } catch (_: Exception) {
                null
            }
            if (jsonError != null) return jsonError
            val isHtml = body.contains("<html", ignoreCase = true) || body.contains("<!doctype", ignoreCase = true)
            return when {
                code == 404 || isHtml ->
                    "AI backend isn't deployed at ${BuildConfig.COOKLY_BACKEND_URL.trimEnd('/')} (HTTP $code). Enable Firebase AI Logic (free Spark plan) in Firebase Console → AI Logic."
                code == 401 || code == 403 ->
                    "AI backend access denied (HTTP $code)."
                else -> "Cookly AI server error (HTTP $code)."
            }
        }
        return raw.ifBlank { fallback }
    }

    private suspend fun generateGuideViaFirebaseAi(
        recipe: Recipe,
        dietaryPreference: String?,
    ): AiCookingGuide {
        val ingredientLines = recipe.ingredients
            .take(40)
            .joinToString("\n") { "- ${it.name} (${it.quantity})" }
        val prompt = """
            Create a structured step-by-step cooking guide for "${recipe.title}" serving ${recipe.servings} people.
            ${dietaryPreference?.takeIf { it.isNotBlank() && it != "Standard" }?.let { "Dietary note: $it\n" } ?: ""}Available ingredients:
            $ingredientLines

            Return ONLY valid JSON with these exact keys:
            {
              "prepSummary": "concise prep overview",
              "prepTimeMinutes": 15,
              "cookTimeMinutes": 20,
              "steps": [
                { "stepNumber": 1, "title": "Step title", "instruction": "Clear step instruction", "estimatedMinutes": 5, "temperatureTip": "Medium heat" }
              ],
              "tips": ["Tip 1", "Tip 2"],
              "substitutions": [
                { "original": "Ingredient", "substitute": "Alternative", "note": "Ratio or tip" }
              ]
            }
        """.trimIndent()

        val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-2.5-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
            },
            systemInstruction = content {
                text("You are Cookly AI, an approachable culinary instructor. Return clean JSON matching the requested schema.")
            },
        )
        val rawText = model.generateContent(prompt).text.orEmpty()
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        if (rawText.isBlank()) error("Cookly AI returned an empty cooking guide.")
        return json.decodeFromString<AiCookingGuide>(rawText)
    }

    private suspend fun sendChatViaFirebaseAi(
        recipe: Recipe?,
        history: List<ChatMessage>,
        message: String,
        userName: String,
    ): String {
        val recipeSummary = if (recipe != null) {
            val ingList = recipe.ingredients.joinToString(", ") { "${it.name} (${it.quantity})" }
            "Active Recipe: ${recipe.title} (${recipe.category}, ${recipe.servings} servings, ${recipe.prepTimeMinutes}m prep, ${recipe.cookTimeMinutes}m cook).\nIngredients: $ingList."
        } else {
            "No specific recipe selected — answer general culinary and cooking questions."
        }

        val conversationHistory = history
            .takeLast(10)
            .joinToString("\n") { m ->
                "${if (m.role == "user") "User" else "Cookly AI"}: ${m.text.take(1000)}"
            }
        val fullPrompt = if (conversationHistory.isNotBlank()) {
            "Previous conversation:\n$conversationHistory\n\nUser question: ${message.trim()}"
        } else {
            "User question: ${message.trim()}"
        }

        val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-2.5-flash",
            systemInstruction = content {
                text(
                    "You are Cookly AI, a warm, knowledgeable personal kitchen assistant helping ${userName.ifBlank { "the cook" }}.\n" +
                        "$recipeSummary\n" +
                        "Give practical, concise, delicious culinary answers (2-4 sentences or a brief bullet list). Include exact measurements, heat levels, or swap ratios when asked."
                )
            },
        )
        val reply = model.generateContent(fullPrompt).text.orEmpty().trim()
        if (reply.isBlank()) error("Cookly AI returned an empty reply.")
        return reply
    }

    override suspend fun generateCookingGuide(
        recipe: Recipe,
        dietaryPreference: String?,
    ): Resource<AiCookingGuide> {
        val req = CookingGuideRequestDto(
            recipeName = recipe.title,
            ingredients = recipe.ingredients.map { AiIngredientRequestDto(it.name, it.quantity) },
            servings = recipe.servings,
            dietaryPreference = dietaryPreference?.takeIf { it.isNotBlank() && it != "Standard" },
        )
        return try {
            Resource.Success(aiApi.generateCookingGuide(req))
        } catch (backendErr: Exception) {
            try {
                Resource.Success(generateGuideViaFirebaseAi(recipe, dietaryPreference))
            } catch (firebaseAiErr: Exception) {
                Resource.Error(parseAiError(firebaseAiErr, parseAiError(backendErr, "AI cooking guide generation failed.")), firebaseAiErr)
            }
        }
    }

    override suspend fun loadChatHistory(uid: String, recipeId: String?): List<ChatMessage> {
        if (uid.isBlank()) return emptyList()
        return try {
            val convId = buildConversationId(uid, recipeId)
            // Explicit whereEqualTo("userId", uid) required by firestore.rules `allow list: if existing().userId == request.auth.uid`
            val snap = firestore.collection("conversations").document(convId)
                .collection("messages")
                .whereEqualTo("userId", uid)
                .get()
                .await()

            val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
            snap.documents
                .sortedBy { it.getTimestamp("createdAt")?.toDate()?.time ?: 0L }
                .mapNotNull { doc ->
                    val text = doc.getString("text")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    val role = doc.getString("role") ?: "assistant"
                    val date = doc.getTimestamp("createdAt")?.toDate() ?: Date()
                    ChatMessage(
                        id = doc.getString("messageId") ?: doc.id,
                        role = role,
                        text = text,
                        timestampLabel = timeFormat.format(date),
                    )
                }
        } catch (_: Exception) {
            emptyList()
        }
    }

    override suspend fun sendChatMessage(
        uid: String,
        recipe: Recipe?,
        history: List<ChatMessage>,
        message: String,
        userName: String,
    ): Resource<String> {
        val req = ChatRequestDto(
            message = message,
            history = history.map { ChatHistoryItemDto(it.role, it.text) },
            userName = userName,
            recipeContext = recipe?.let {
                ChatRecipeContextDto(
                    title = it.title,
                    category = it.category,
                    prepTimeMinutes = it.prepTimeMinutes,
                    cookTimeMinutes = it.cookTimeMinutes,
                    servings = it.servings,
                    ingredients = it.ingredients.map { ing -> AiIngredientRequestDto(ing.name, ing.quantity) },
                )
            },
        )
        val reply = try {
            aiApi.sendChatMessage(req).reply
        } catch (backendErr: Exception) {
            try {
                sendChatViaFirebaseAi(recipe, history, message, userName)
            } catch (firebaseAiErr: Exception) {
                return Resource.Error(
                    parseAiError(firebaseAiErr, parseAiError(backendErr, "Cookly AI could not respond.")),
                    firebaseAiErr,
                )
            }
        }

        if (uid.isNotBlank()) {
            try {
                val safeRecipeId = sanitizeFirestoreId(recipe?.id.orEmpty(), "general")
                val convId = buildConversationId(uid, recipe?.id)
                val convRef = firestore.collection("conversations").document(convId)
                val existingConv = convRef.get().await()
                if (existingConv.exists()) {
                    // firestore.rules allows updating ONLY ['updatedAt'] on existing conversations
                    convRef.update("updatedAt", FieldValue.serverTimestamp()).await()
                } else {
                    convRef.set(
                        mapOf(
                            "conversationId" to convId,
                            "userId" to uid,
                            "recipeId" to safeRecipeId,
                            "recipeTitle" to (recipe?.title ?: "Cookly AI Kitchen Chat").take(160),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }

                val userMsgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(20)}"
                val aiMsgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(20)}"
                val messagesRef = convRef.collection("messages")
                messagesRef.document(userMsgId).set(
                    mapOf(
                        "messageId" to userMsgId,
                        "conversationId" to convId,
                        "userId" to uid,
                        "role" to "user",
                        "text" to message.trim().take(4000),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                messagesRef.document(aiMsgId).set(
                    mapOf(
                        "messageId" to aiMsgId,
                        "conversationId" to convId,
                        "userId" to uid,
                        "role" to "assistant",
                        "text" to reply.trim().take(4000),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } catch (_: Exception) {
                // Do not discard a valid Gemini response if offline message archiving fails
            }
        }

        return Resource.Success(reply)
    }
}
