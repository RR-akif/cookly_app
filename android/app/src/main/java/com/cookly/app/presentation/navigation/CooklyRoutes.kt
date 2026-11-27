package com.cookly.app.presentation.navigation

import android.net.Uri

sealed class CooklyRoute(val route: String) {
    data object AuthLanding : CooklyRoute("auth_landing")
    data object Login : CooklyRoute("login")
    data object Register : CooklyRoute("register")
    data object Welcome : CooklyRoute("welcome")
    data object Home : CooklyRoute("home")
    data object Search : CooklyRoute("search?category={category}&query={query}") {
        fun create(category: String? = null, query: String? = null): String {
            val cat = Uri.encode(category.orEmpty())
            val q = Uri.encode(query.orEmpty())
            return "search?category=$cat&query=$q"
        }
    }
    data object RecipeDetails : CooklyRoute("recipe/{recipeId}") {
        fun create(recipeId: String): String = "recipe/${Uri.encode(recipeId)}"
    }
    data object CookingInstructions : CooklyRoute("cooking/{recipeId}") {
        fun create(recipeId: String): String = "cooking/${Uri.encode(recipeId)}"
    }
    data object AiChat : CooklyRoute("chat?recipeId={recipeId}") {
        fun create(recipeId: String? = null): String =
            "chat?recipeId=${Uri.encode(recipeId.orEmpty())}"
    }
    data object Saved : CooklyRoute("saved")
    data object Account : CooklyRoute("account")
}
