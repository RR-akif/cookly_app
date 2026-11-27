package com.cookly.app.data.models

import com.cookly.app.domain.models.Ingredient
import kotlinx.serialization.Serializable

@Serializable
data class MealDbSearchResponse(
    val meals: List<MealDbMealDto>? = null,
)

@Serializable
data class MealDbMealDto(
    val idMeal: String,
    val strMeal: String,
    val strCategory: String? = null,
    val strArea: String? = null,
    val strInstructions: String? = null,
    val strMealThumb: String? = null,
    val strIngredient1: String? = null,
    val strIngredient2: String? = null,
    val strIngredient3: String? = null,
    val strIngredient4: String? = null,
    val strIngredient5: String? = null,
    val strIngredient6: String? = null,
    val strIngredient7: String? = null,
    val strIngredient8: String? = null,
    val strIngredient9: String? = null,
    val strIngredient10: String? = null,
    val strIngredient11: String? = null,
    val strIngredient12: String? = null,
    val strIngredient13: String? = null,
    val strIngredient14: String? = null,
    val strIngredient15: String? = null,
    val strIngredient16: String? = null,
    val strIngredient17: String? = null,
    val strIngredient18: String? = null,
    val strIngredient19: String? = null,
    val strIngredient20: String? = null,
    val strMeasure1: String? = null,
    val strMeasure2: String? = null,
    val strMeasure3: String? = null,
    val strMeasure4: String? = null,
    val strMeasure5: String? = null,
    val strMeasure6: String? = null,
    val strMeasure7: String? = null,
    val strMeasure8: String? = null,
    val strMeasure9: String? = null,
    val strMeasure10: String? = null,
    val strMeasure11: String? = null,
    val strMeasure12: String? = null,
    val strMeasure13: String? = null,
    val strMeasure14: String? = null,
    val strMeasure15: String? = null,
    val strMeasure16: String? = null,
    val strMeasure17: String? = null,
    val strMeasure18: String? = null,
    val strMeasure19: String? = null,
    val strMeasure20: String? = null,
) {
    fun extractIngredients(): List<Ingredient> {
        val pairs = listOf(
            strIngredient1 to strMeasure1,
            strIngredient2 to strMeasure2,
            strIngredient3 to strMeasure3,
            strIngredient4 to strMeasure4,
            strIngredient5 to strMeasure5,
            strIngredient6 to strMeasure6,
            strIngredient7 to strMeasure7,
            strIngredient8 to strMeasure8,
            strIngredient9 to strMeasure9,
            strIngredient10 to strMeasure10,
            strIngredient11 to strMeasure11,
            strIngredient12 to strMeasure12,
            strIngredient13 to strMeasure13,
            strIngredient14 to strMeasure14,
            strIngredient15 to strMeasure15,
            strIngredient16 to strMeasure16,
            strIngredient17 to strMeasure17,
            strIngredient18 to strMeasure18,
            strIngredient19 to strMeasure19,
            strIngredient20 to strMeasure20,
        )
        return pairs.mapNotNull { (rawName, rawMeasure) ->
            val name = rawName?.trim().orEmpty()
            if (name.isEmpty()) null
            else Ingredient(
                name = name,
                quantity = rawMeasure?.trim().orEmpty().ifBlank { "to taste" },
            )
        }
    }
}

@Serializable
data class AiIngredientRequestDto(
    val name: String,
    val quantity: String,
)

@Serializable
data class CookingGuideRequestDto(
    val recipeName: String,
    val ingredients: List<AiIngredientRequestDto>,
    val servings: Int,
    val dietaryPreference: String? = null,
)

@Serializable
data class ChatHistoryItemDto(
    val role: String,
    val text: String,
)

@Serializable
data class ChatRecipeContextDto(
    val title: String,
    val category: String,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val ingredients: List<AiIngredientRequestDto>,
)

@Serializable
data class ChatRequestDto(
    val message: String,
    val history: List<ChatHistoryItemDto>,
    val recipeContext: ChatRecipeContextDto? = null,
    val userName: String? = null,
)

@Serializable
data class ChatResponseDto(
    val reply: String,
)
