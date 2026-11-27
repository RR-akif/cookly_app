package com.cookly.app.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class Ingredient(
    val name: String,
    val quantity: String,
    val iconKey: String = "restaurant",
)

@Serializable
data class CookingStep(
    val stepNumber: Int,
    val title: String,
    val instruction: String,
    val estimatedMinutes: Int,
    val temperatureTip: String? = null,
    val imageUrl: String? = null,
)

@Serializable
data class Recipe(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val cuisine: String,
    val imageUrl: String,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val difficulty: String,
    val servings: Int,
    val tags: List<String> = emptyList(),
    val section: String? = null,
    val ingredients: List<Ingredient> = emptyList(),
    val steps: List<CookingStep> = emptyList(),
)

@Serializable
data class IngredientSubstitution(
    val original: String,
    val substitute: String,
    val note: String? = null,
)

@Serializable
data class AiCookingGuide(
    val prepSummary: String,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val steps: List<CookingStep>,
    val tips: List<String> = emptyList(),
    val substitutions: List<IngredientSubstitution> = emptyList(),
)

data class ChatMessage(
    val id: String,
    val role: String,
    val text: String,
    val timestampLabel: String,
)

data class UserProfile(
    val uid: String,
    val email: String,
    val displayName: String,
    val avatarUrl: String,
    val onboardingCompleted: Boolean,
    val aiGuidesCooked: Int,
    val memberSince: String,
)

data class VisualCategory(
    val name: String,
    val imageUrl: String,
)
