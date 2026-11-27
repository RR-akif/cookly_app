package com.cookly.app.presentation.viewmodels

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cookly.app.core.utils.Resource
import com.cookly.app.core.utils.Validators
import com.cookly.app.data.local.SeedRecipes
import com.cookly.app.domain.models.AiCookingGuide
import com.cookly.app.domain.models.ChatMessage
import com.cookly.app.domain.models.Recipe
import com.cookly.app.domain.models.UserProfile
import com.cookly.app.domain.repositories.AiRepository
import com.cookly.app.domain.repositories.AuthRepository
import com.cookly.app.domain.repositories.AuthSessionState
import com.cookly.app.domain.repositories.RecipeRepository
import com.cookly.app.domain.repositories.SavedRecipesRepository
import com.cookly.app.domain.usecases.FilterRecipesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

data class AuthUiState(
    val isAuthInitialized: Boolean = false,
    val user: UserProfile? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val infoMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val savedRecipesRepository: SavedRecipesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        authRepository.observeAuthSession()
            .onEach { session ->
                when (session) {
                    AuthSessionState.Loading -> _uiState.update { it.copy(isAuthInitialized = false) }
                    is AuthSessionState.Authenticated -> _uiState.update {
                        it.copy(isAuthInitialized = true, user = session.profile)
                    }
                    AuthSessionState.Unauthenticated -> _uiState.update {
                        it.copy(isAuthInitialized = true, user = null)
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    val savedRecipes: StateFlow<List<Recipe>> = authRepository.observeAuthSession()
        .map { (it as? AuthSessionState.Authenticated)?.profile?.uid }
        .distinctUntilChanged()
        .flatMapLatest { uid ->
            if (uid != null) savedRecipesRepository.observeSavedRecipes(uid) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun clearFeedback() {
        _uiState.update { it.copy(error = null, infoMessage = null) }
    }

    fun login(email: String, password: String, onSuccess: (UserProfile) -> Unit) {
        val emailErr = Validators.validateEmail(email)
        if (emailErr != null) {
            _uiState.update { it.copy(error = emailErr) }
            return
        }
        if (password.isBlank()) {
            _uiState.update { it.copy(error = "Please enter your password.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, infoMessage = null) }
            when (val res = authRepository.login(email, password)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, isAuthInitialized = true, user = res.data) }
                    onSuccess(res.data)
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, error = res.message) }
                else -> _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun register(email: String, password: String, confirmPassword: String, onSuccess: (UserProfile) -> Unit) {
        val emailErr = Validators.validateEmail(email)
        val passErr = Validators.validatePassword(password)
        val confirmErr = Validators.validateConfirmPassword(password, confirmPassword)
        val firstErr = emailErr ?: passErr ?: confirmErr
        if (firstErr != null) {
            _uiState.update { it.copy(error = firstErr) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, infoMessage = null) }
            when (val res = authRepository.register(email, password)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, isAuthInitialized = true, user = res.data) }
                    onSuccess(res.data)
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, error = res.message) }
                else -> _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun loginWithGoogle(activity: Activity, onSuccess: (UserProfile) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, infoMessage = null) }
            when (val res = authRepository.signInWithGoogle(activity)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, isAuthInitialized = true, user = res.data) }
                    onSuccess(res.data)
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, error = res.message) }
                else -> _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        val emailErr = Validators.validateEmail(email)
        if (emailErr != null) {
            _uiState.update { it.copy(error = "Enter a valid email to receive a password reset link.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, infoMessage = null) }
            when (val res = authRepository.sendPasswordReset(email)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, infoMessage = "Password reset link sent to ${email.trim()}.")
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, error = res.message) }
                else -> _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun completeOnboarding(onDone: () -> Unit) {
        val uid = _uiState.value.user?.uid ?: authRepository.currentUid
        viewModelScope.launch {
            if (uid != null) {
                when (val res = authRepository.markOnboardingCompleted(uid)) {
                    is Resource.Success -> _uiState.update { state ->
                        state.copy(user = state.user?.copy(onboardingCompleted = true))
                    }
                    is Resource.Error -> _uiState.update { it.copy(error = res.message) }
                    else -> Unit
                }
            }
            onDone()
        }
    }

    fun toggleSaveRecipe(recipe: Recipe) {
        val uid = _uiState.value.user?.uid ?: authRepository.currentUid ?: return
        val currentlySaved = savedRecipes.value.any { it.id == recipe.id }
        viewModelScope.launch {
            val res = if (currentlySaved) {
                savedRecipesRepository.removeRecipe(uid, recipe.id)
            } else {
                savedRecipesRepository.saveRecipe(uid, recipe)
            }
            if (res is Resource.Error) {
                _uiState.update { it.copy(error = res.message) }
            }
        }
    }

    fun clearAllSaved() {
        val uid = _uiState.value.user?.uid ?: authRepository.currentUid ?: return
        viewModelScope.launch {
            val res = savedRecipesRepository.clearAll(uid)
            if (res is Resource.Error) {
                _uiState.update { it.copy(error = res.message) }
            }
        }
    }

    fun updateProfile(displayName: String, avatarUrl: String, onDone: () -> Unit) {
        val uid = _uiState.value.user?.uid ?: authRepository.currentUid ?: return
        if (displayName.trim().isBlank()) {
            _uiState.update { it.copy(error = "Display name cannot be empty.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, infoMessage = null) }
            when (val res = authRepository.updateProfile(uid, displayName, avatarUrl)) {
                is Resource.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            user = state.user?.copy(
                                displayName = displayName.trim(),
                                avatarUrl = avatarUrl.trim().ifBlank { state.user.avatarUrl },
                            ),
                            infoMessage = "Profile updated.",
                        )
                    }
                    onDone()
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, error = res.message) }
                else -> _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun updatePassword(newPassword: String, confirmPassword: String, onDone: () -> Unit) {
        val passErr = Validators.validatePassword(newPassword)
        val confirmErr = Validators.validateConfirmPassword(newPassword, confirmPassword)
        val err = passErr ?: confirmErr
        if (err != null) {
            _uiState.update { it.copy(error = err) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, infoMessage = null) }
            when (val res = authRepository.updatePassword(newPassword)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, infoMessage = "Password updated.") }
                    onDone()
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, error = res.message) }
                else -> _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { AuthUiState(isAuthInitialized = true, user = null) }
            onLoggedOut()
        }
    }
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository,
) : ViewModel() {
    private val _catalog = MutableStateFlow(recipeRepository.getAllRecipes())
    val catalog: StateFlow<List<Recipe>> = _catalog.asStateFlow()

    val visualCategories = SeedRecipes.visualCategories
    val remainingCategories = SeedRecipes.remainingCategories

    init {
        viewModelScope.launch {
            val loaded = recipeRepository.loadCatalog()
            if (loaded.isNotEmpty()) {
                _catalog.value = loaded
            }
        }
    }
}

data class SearchUiState(
    val query: String = "",
    val selectedCategory: String? = null,
    val selectedTag: String? = null,
    val results: List<Recipe> = SeedRecipes.allRecipes,
    val isLoading: Boolean = false,
    val error: String? = null,
)

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository,
    private val filterRecipesUseCase: FilterRecipesUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val userQueryEvents = MutableSharedFlow<String>(extraBufferCapacity = 1)

    init {
        userQueryEvents
            .debounce(300)
            .distinctUntilChanged()
            .onEach { query -> runSearch(query) }
            .launchIn(viewModelScope)
    }

    fun initialize(category: String?, query: String?) {
        val cleanCat = category?.takeIf { it.isNotBlank() }
        val cleanQuery = query.orEmpty()
        _uiState.update { it.copy(selectedCategory = cleanCat, query = cleanQuery, selectedTag = null) }
        viewModelScope.launch { runSearch(cleanQuery) }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        userQueryEvents.tryEmit(newQuery)
    }

    fun onSelectCategory(category: String?) {
        val next = if (_uiState.value.selectedCategory == category) null else category
        _uiState.update { it.copy(selectedCategory = next) }
        viewModelScope.launch { runSearch(_uiState.value.query) }
    }

    fun onSelectTag(tag: String?) {
        val next = if (_uiState.value.selectedTag == tag) null else tag
        _uiState.update { it.copy(selectedTag = next) }
        viewModelScope.launch { runSearch(_uiState.value.query) }
    }

    private suspend fun runSearch(query: String) {
        val state = _uiState.value
        _uiState.update { it.copy(isLoading = true, error = null) }
        when (val res = recipeRepository.searchRecipes(query, state.selectedCategory)) {
            is Resource.Success -> {
                val filtered = if (!state.selectedTag.isNullOrBlank()) {
                    filterRecipesUseCase(res.data, "", null, state.selectedTag)
                } else {
                    res.data
                }
                _uiState.update { it.copy(results = filtered, isLoading = false, error = null) }
            }
            is Resource.Error -> {
                _uiState.update { it.copy(isLoading = false, error = res.message) }
            }
            else -> _uiState.update { it.copy(isLoading = false) }
        }
    }
}

data class RecipeDetailsUiState(
    val recipe: Recipe? = null,
    val isLoading: Boolean = false,
    val notFound: Boolean = false,
    val checkedIngredients: Set<Int> = emptySet(),
)

@HiltViewModel
class RecipeDetailsViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(RecipeDetailsUiState())
    val uiState: StateFlow<RecipeDetailsUiState> = _uiState.asStateFlow()

    fun loadRecipe(recipeId: String) {
        val cached = recipeRepository.getRecipeById(recipeId)
        _uiState.update {
            RecipeDetailsUiState(
                recipe = cached,
                isLoading = cached == null || cached.ingredients.isEmpty(),
            )
        }
        viewModelScope.launch {
            val resolved = recipeRepository.fetchRecipeById(recipeId) ?: cached
            _uiState.update { state ->
                state.copy(
                    recipe = resolved,
                    isLoading = false,
                    notFound = resolved == null,
                )
            }
        }
    }

    fun toggleIngredient(index: Int) {
        _uiState.update { state ->
            val next = state.checkedIngredients.toMutableSet()
            if (next.contains(index)) next.remove(index) else next.add(index)
            state.copy(checkedIngredients = next)
        }
    }
}

data class CookingGuideUiState(
    val recipe: Recipe? = null,
    val guide: AiCookingGuide? = null,
    val activeStepIndex: Int = 0,
    val dietaryPreference: String = "",
    val isLoadingRecipe: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val completed: Boolean = false,
)

@HiltViewModel
class CookingGuideViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository,
    private val aiRepository: AiRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CookingGuideUiState())
    val uiState: StateFlow<CookingGuideUiState> = _uiState.asStateFlow()

    private fun initialGuideFromRecipe(recipe: Recipe?): AiCookingGuide? = recipe?.let {
        AiCookingGuide(
            prepSummary = it.description,
            prepTimeMinutes = it.prepTimeMinutes,
            cookTimeMinutes = it.cookTimeMinutes,
            steps = it.steps,
            tips = listOf("Mise en place all spices and aromatics before heating the pan."),
        )
    }

    fun loadRecipe(recipeId: String) {
        val cached = recipeRepository.getRecipeById(recipeId)
        _uiState.update {
            CookingGuideUiState(
                recipe = cached,
                guide = initialGuideFromRecipe(cached),
                isLoadingRecipe = cached == null || cached.steps.isEmpty(),
            )
        }
        viewModelScope.launch {
            val resolved = recipeRepository.fetchRecipeById(recipeId) ?: cached
            _uiState.update { current ->
                if (current.recipe != null && current.recipe.steps.isNotEmpty() && resolved == current.recipe) {
                    current.copy(isLoadingRecipe = false)
                } else {
                    current.copy(
                        recipe = resolved,
                        guide = initialGuideFromRecipe(resolved),
                        isLoadingRecipe = false,
                    )
                }
            }
        }
    }

    fun setDietaryPreference(pref: String) {
        _uiState.update { state ->
            val next = if (state.dietaryPreference == pref) "" else pref
            state.copy(dietaryPreference = next)
        }
    }

    fun generateAiGuide() {
        val recipe = _uiState.value.recipe ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val res = aiRepository.generateCookingGuide(recipe, _uiState.value.dietaryPreference)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            guide = res.data,
                            activeStepIndex = 0,
                            isLoading = false,
                            error = null,
                            completed = false,
                        )
                    }
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, error = res.message) }
                else -> _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun selectStep(index: Int) {
        val total = _uiState.value.guide?.steps?.size ?: 0
        if (index in 0 until total) {
            _uiState.update { it.copy(activeStepIndex = index) }
        }
    }

    fun nextStep() {
        val total = _uiState.value.guide?.steps?.size ?: return
        val current = _uiState.value.activeStepIndex
        if (current < total - 1) {
            _uiState.update { it.copy(activeStepIndex = current + 1) }
        } else {
            val alreadyCompleted = _uiState.value.completed
            _uiState.update { it.copy(completed = true) }
            if (!alreadyCompleted) {
                authRepository.currentUid?.let { uid ->
                    viewModelScope.launch { authRepository.incrementGuidesCooked(uid) }
                }
            }
        }
    }

    fun previousStep() {
        val current = _uiState.value.activeStepIndex
        if (current > 0) {
            _uiState.update { it.copy(activeStepIndex = current - 1) }
        }
    }
}

data class AiChatUiState(
    val recipe: Recipe? = null,
    val messages: List<ChatMessage> = emptyList(),
    val input: String = "",
    val isLoadingHistory: Boolean = false,
    val isSending: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository,
    private val aiRepository: AiRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiChatUiState())
    val uiState: StateFlow<AiChatUiState> = _uiState.asStateFlow()

    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

    private fun buildWelcomeMessage(recipe: Recipe?): ChatMessage {
        val welcomeText = if (recipe != null) {
            "Hi! I'm Cookly AI, your kitchen sous-chef for ${recipe.title}. Ask me about substitutions, spice levels, or cooking times."
        } else {
            "Hi! I'm Cookly AI. Ask me what to cook with ingredients in your fridge, flavour pairings, or technique tips."
        }
        return ChatMessage(
            id = "welcome",
            role = "assistant",
            text = welcomeText,
            timestampLabel = timeFormat.format(Date()),
        )
    }

    fun initialize(recipeId: String?) {
        val cleanId = recipeId?.takeIf { it.isNotBlank() }
        val cachedRecipe = cleanId?.let { recipeRepository.getRecipeById(it) }
        _uiState.update {
            AiChatUiState(
                recipe = cachedRecipe,
                messages = listOf(buildWelcomeMessage(cachedRecipe)),
                isLoadingHistory = true,
            )
        }
        viewModelScope.launch {
            val resolvedRecipe = cleanId?.let { recipeRepository.fetchRecipeById(it) ?: cachedRecipe }
            val uid = authRepository.currentUid.orEmpty()
            val persisted = if (uid.isNotBlank()) {
                aiRepository.loadChatHistory(uid, resolvedRecipe?.id ?: cleanId)
            } else {
                emptyList()
            }
            _uiState.update { current ->
                // Preserve any message the user already typed/sent while history was loading
                val liveUserMsgs = current.messages.filter { it.id != "welcome" }
                val merged = (listOf(buildWelcomeMessage(resolvedRecipe)) + persisted + liveUserMsgs)
                    .distinctBy { it.id }
                current.copy(
                    recipe = resolvedRecipe,
                    messages = merged,
                    isLoadingHistory = false,
                )
            }
        }
    }

    fun onInputChange(text: String) {
        _uiState.update { it.copy(input = text) }
    }

    fun sendMessage(userName: String, overrideText: String? = null) {
        val text = (overrideText ?: _uiState.value.input).trim()
        if (text.isEmpty() || _uiState.value.isSending) return

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = "user",
            text = text,
            timestampLabel = timeFormat.format(Date()),
        )
        val historyBefore = _uiState.value.messages
        _uiState.update {
            it.copy(
                messages = it.messages + userMsg,
                input = if (overrideText == null) "" else it.input,
                isSending = true,
                error = null,
            )
        }

        viewModelScope.launch {
            val uid = authRepository.currentUid.orEmpty()
            when (val res = aiRepository.sendChatMessage(uid, _uiState.value.recipe, historyBefore, text, userName)) {
                is Resource.Success -> {
                    val aiMsg = ChatMessage(
                        id = UUID.randomUUID().toString(),
                        role = "assistant",
                        text = res.data,
                        timestampLabel = timeFormat.format(Date()),
                    )
                    _uiState.update { it.copy(messages = it.messages + aiMsg, isSending = false) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSending = false, error = res.message) }
                }
                else -> _uiState.update { it.copy(isSending = false) }
            }
        }
    }
}
