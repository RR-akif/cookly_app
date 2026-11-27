package com.cookly.app.presentation.navigation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.cookly.app.core.theme.CooklyColors
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cookly.app.presentation.components.CooklyBottomBar
import com.cookly.app.presentation.screens.AccountProfileScreen
import com.cookly.app.presentation.screens.AuthLandingScreen
import com.cookly.app.presentation.screens.CooklyAiChatScreen
import com.cookly.app.presentation.screens.CookingInstructionsScreen
import com.cookly.app.presentation.screens.HomeDiscoveryScreen
import com.cookly.app.presentation.screens.LoginScreen
import com.cookly.app.presentation.screens.RecipeDetailsScreen
import com.cookly.app.presentation.screens.RegisterScreen
import com.cookly.app.presentation.screens.SavedRecipesScreen
import com.cookly.app.presentation.screens.SearchRecipesScreen
import com.cookly.app.presentation.screens.WelcomeScreen
import com.cookly.app.presentation.viewmodels.AiChatViewModel
import com.cookly.app.presentation.viewmodels.AuthViewModel
import com.cookly.app.presentation.viewmodels.CookingGuideViewModel
import com.cookly.app.presentation.viewmodels.HomeViewModel
import com.cookly.app.presentation.viewmodels.RecipeDetailsViewModel
import com.cookly.app.presentation.viewmodels.SearchViewModel

@Composable
fun CooklyNavGraph(
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val savedRecipes by authViewModel.savedRecipes.collectAsStateWithLifecycle()
    val savedIds = savedRecipes.map { it.id }.toSet()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = authState.isAuthInitialized && (
        currentRoute == CooklyRoute.Home.route ||
            currentRoute == CooklyRoute.Saved.route ||
            currentRoute == CooklyRoute.Account.route
        )

    if (!authState.isAuthInitialized) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CooklyColors.LightSurface),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = CooklyColors.LightPrimary)
        }
        return
    }

    val startDestination = remember(authState.isAuthInitialized) {
        when {
            authState.user == null -> CooklyRoute.AuthLanding.route
            authState.user?.onboardingCompleted == true -> CooklyRoute.Home.route
            else -> CooklyRoute.Welcome.route
        }
    }

    val authRoutes = setOf(
        CooklyRoute.AuthLanding.route,
        CooklyRoute.Login.route,
        CooklyRoute.Register.route,
    )
    LaunchedEffect(authState.user?.uid, currentRoute) {
        if (authState.user == null && currentRoute != null && currentRoute !in authRoutes) {
            navController.navigate(CooklyRoute.AuthLanding.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val context = LocalContext.current
    val launchGoogleSignIn: () -> Unit = {
        val activity = context.findActivity()
        if (activity != null) {
            authViewModel.loginWithGoogle(activity) { profile ->
                val next = if (profile.onboardingCompleted) CooklyRoute.Home.route else CooklyRoute.Welcome.route
                navController.navigate(next) {
                    popUpTo(CooklyRoute.AuthLanding.route) { inclusive = true }
                }
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                CooklyBottomBar(
                    currentRoute = currentRoute,
                    savedCount = savedRecipes.size,
                    onNavigate = { target ->
                        navController.navigate(target.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(CooklyRoute.AuthLanding.route) {
                AuthLandingScreen(
                    uiState = authState,
                    onGoLogin = {
                        authViewModel.clearFeedback()
                        navController.navigate(CooklyRoute.Login.route)
                    },
                    onGoRegister = {
                        authViewModel.clearFeedback()
                        navController.navigate(CooklyRoute.Register.route)
                    },
                    onGoogleSignIn = launchGoogleSignIn,
                )
            }

            composable(CooklyRoute.Login.route) {
                LoginScreen(
                    uiState = authState,
                    onBack = { navController.popBackStack() },
                    onGoRegister = {
                        authViewModel.clearFeedback()
                        navController.navigate(CooklyRoute.Register.route)
                    },
                    onLogin = { email, password ->
                        authViewModel.login(email, password) { profile ->
                            val next = if (profile.onboardingCompleted) CooklyRoute.Home.route else CooklyRoute.Welcome.route
                            navController.navigate(next) {
                                popUpTo(CooklyRoute.AuthLanding.route) { inclusive = true }
                            }
                        }
                    },
                    onResetPassword = { email -> authViewModel.sendPasswordReset(email) },
                    onGoogleSignIn = launchGoogleSignIn,
                )
            }

            composable(CooklyRoute.Register.route) {
                RegisterScreen(
                    uiState = authState,
                    onBack = { navController.popBackStack() },
                    onGoLogin = {
                        authViewModel.clearFeedback()
                        navController.navigate(CooklyRoute.Login.route)
                    },
                    onRegister = { email, password, confirm ->
                        authViewModel.register(email, password, confirm) {
                            navController.navigate(CooklyRoute.Welcome.route) {
                                popUpTo(CooklyRoute.AuthLanding.route) { inclusive = true }
                            }
                        }
                    },
                    onGoogleSignIn = launchGoogleSignIn,
                )
            }

            composable(CooklyRoute.Welcome.route) {
                WelcomeScreen(
                    userName = authState.user?.displayName ?: "Chef",
                    onEnter = {
                        authViewModel.completeOnboarding {
                            navController.navigate(CooklyRoute.Home.route) {
                                popUpTo(CooklyRoute.Welcome.route) { inclusive = true }
                            }
                        }
                    },
                )
            }

            composable(CooklyRoute.Home.route) {
                val homeViewModel: HomeViewModel = hiltViewModel()
                HomeDiscoveryScreen(
                    user = authState.user,
                    savedIds = savedIds,
                    homeViewModel = homeViewModel,
                    onOpenSearch = { cat -> navController.navigate(CooklyRoute.Search.create(category = cat)) },
                    onSelectRecipe = { recipe -> navController.navigate(CooklyRoute.RecipeDetails.create(recipe.id)) },
                    onToggleSave = { recipe -> authViewModel.toggleSaveRecipe(recipe) },
                    onOpenAccount = { navController.navigate(CooklyRoute.Account.route) },
                )
            }

            composable(
                route = CooklyRoute.Search.route,
                arguments = listOf(
                    navArgument("category") { type = NavType.StringType; defaultValue = "" },
                    navArgument("query") { type = NavType.StringType; defaultValue = "" },
                ),
            ) { entry ->
                val searchViewModel: SearchViewModel = hiltViewModel()
                val category = entry.arguments?.getString("category").orEmpty()
                val query = entry.arguments?.getString("query").orEmpty()
                LaunchedEffect(category, query) {
                    searchViewModel.initialize(category, query)
                }
                val uiState by searchViewModel.uiState.collectAsStateWithLifecycle()
                SearchRecipesScreen(
                    uiState = uiState,
                    savedIds = savedIds,
                    onQueryChange = searchViewModel::onQueryChange,
                    onSelectCategory = searchViewModel::onSelectCategory,
                    onSelectTag = searchViewModel::onSelectTag,
                    onSelectRecipe = { recipe -> navController.navigate(CooklyRoute.RecipeDetails.create(recipe.id)) },
                    onToggleSave = { recipe -> authViewModel.toggleSaveRecipe(recipe) },
                    onBack = { navController.popBackStack() },
                )
            }

            composable(
                route = CooklyRoute.RecipeDetails.route,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType }),
            ) { entry ->
                val detailsViewModel: RecipeDetailsViewModel = hiltViewModel()
                val recipeId = entry.arguments?.getString("recipeId").orEmpty()
                LaunchedEffect(recipeId) {
                    detailsViewModel.loadRecipe(recipeId)
                }
                val uiState by detailsViewModel.uiState.collectAsStateWithLifecycle()
                RecipeDetailsScreen(
                    uiState = uiState,
                    isSaved = uiState.recipe?.let { savedIds.contains(it.id) } ?: false,
                    onToggleIngredient = detailsViewModel::toggleIngredient,
                    onToggleSave = { uiState.recipe?.let(authViewModel::toggleSaveRecipe) },
                    onBack = { navController.popBackStack() },
                    onGenerateFood = { recipe -> navController.navigate(CooklyRoute.CookingInstructions.create(recipe.id)) },
                    onOpenChat = { recipe -> navController.navigate(CooklyRoute.AiChat.create(recipe.id)) },
                )
            }

            composable(
                route = CooklyRoute.CookingInstructions.route,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType }),
            ) { entry ->
                val cookingViewModel: CookingGuideViewModel = hiltViewModel()
                val recipeId = entry.arguments?.getString("recipeId").orEmpty()
                LaunchedEffect(recipeId) {
                    cookingViewModel.loadRecipe(recipeId)
                }
                val uiState by cookingViewModel.uiState.collectAsStateWithLifecycle()
                CookingInstructionsScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onSelectDietary = cookingViewModel::setDietaryPreference,
                    onGenerateAiGuide = cookingViewModel::generateAiGuide,
                    onSelectStep = cookingViewModel::selectStep,
                    onPreviousStep = cookingViewModel::previousStep,
                    onNextStep = cookingViewModel::nextStep,
                    onOpenChat = { recipe -> navController.navigate(CooklyRoute.AiChat.create(recipe.id)) },
                )
            }

            composable(
                route = CooklyRoute.AiChat.route,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType; defaultValue = "" }),
            ) { entry ->
                val chatViewModel: AiChatViewModel = hiltViewModel()
                val recipeId = entry.arguments?.getString("recipeId").orEmpty()
                LaunchedEffect(recipeId) {
                    chatViewModel.initialize(recipeId)
                }
                val uiState by chatViewModel.uiState.collectAsStateWithLifecycle()
                CooklyAiChatScreen(
                    uiState = uiState,
                    userName = authState.user?.displayName ?: "Chef",
                    onInputChange = chatViewModel::onInputChange,
                    onSend = { override -> chatViewModel.sendMessage(authState.user?.displayName ?: "Chef", override) },
                    onBack = { navController.popBackStack() },
                )
            }

            composable(CooklyRoute.Saved.route) {
                SavedRecipesScreen(
                    savedRecipes = savedRecipes,
                    onSelectRecipe = { recipe -> navController.navigate(CooklyRoute.RecipeDetails.create(recipe.id)) },
                    onCookNow = { recipe -> navController.navigate(CooklyRoute.CookingInstructions.create(recipe.id)) },
                    onRemoveRecipe = { recipe -> authViewModel.toggleSaveRecipe(recipe) },
                    onClearAll = authViewModel::clearAllSaved,
                    onExploreRecipes = {
                        navController.navigate(CooklyRoute.Home.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }

            composable(CooklyRoute.Account.route) {
                AccountProfileScreen(
                    authState = authState,
                    user = authState.user,
                    savedCount = savedRecipes.size,
                    onOpenSaved = { navController.navigate(CooklyRoute.Saved.route) },
                    onUpdateProfile = authViewModel::updateProfile,
                    onChangePassword = authViewModel::updatePassword,
                    onLogout = {
                        authViewModel.logout {
                            navController.navigate(CooklyRoute.AuthLanding.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
