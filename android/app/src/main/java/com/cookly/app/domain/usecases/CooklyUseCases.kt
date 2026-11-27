package com.cookly.app.domain.usecases

import com.cookly.app.domain.models.Recipe
import javax.inject.Inject

class FilterRecipesUseCase @Inject constructor() {
    operator fun invoke(
        recipes: List<Recipe>,
        query: String,
        category: String? = null,
        tag: String? = null,
    ): List<Recipe> {
        val q = query.trim().lowercase()
        val cat = category?.trim()?.lowercase().orEmpty()
        val tg = tag?.trim()?.lowercase().orEmpty()

        return recipes.filter { recipe ->
            if (cat.isNotEmpty()) {
                val catMatch = recipe.category.lowercase() == cat ||
                    recipe.cuisine.lowercase() == cat ||
                    recipe.tags.any { it.lowercase() == cat }
                if (!catMatch) return@filter false
            }

            if (tg.isNotEmpty()) {
                val tagMatch = recipe.tags.any { it.lowercase() == tg } ||
                    (tg == "30-minute dinners" && (recipe.prepTimeMinutes + recipe.cookTimeMinutes) <= 30)
                if (!tagMatch) return@filter false
            }

            if (q.isEmpty()) return@filter true

            recipe.title.lowercase().contains(q) ||
                recipe.category.lowercase().contains(q) ||
                recipe.cuisine.lowercase().contains(q) ||
                recipe.description.lowercase().contains(q) ||
                recipe.ingredients.any { it.name.lowercase().contains(q) } ||
                recipe.tags.any { it.lowercase().contains(q) }
        }
    }
}
