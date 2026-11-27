package com.cookly.app

import com.cookly.app.core.utils.Validators
import com.cookly.app.data.local.SeedRecipes
import com.cookly.app.data.models.MealDbMealDto
import com.cookly.app.domain.usecases.FilterRecipesUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CooklyUnitTests {
    private val filterRecipesUseCase = FilterRecipesUseCase()

    @Test
    fun `validateEmail accepts valid email and rejects malformed`() {
        assertNull(Validators.validateEmail("maya.lin@cookly.app"))
        assertNotNull(Validators.validateEmail("invalid-email"))
        assertNotNull(Validators.validateEmail(""))
    }

    @Test
    fun `validatePassword enforces length and digit`() {
        assertNull(Validators.validatePassword("Cookly2025"))
        assertNotNull(Validators.validatePassword("short1"))
        assertNotNull(Validators.validatePassword("NoNumbersHere"))
    }

    @Test
    fun `validateConfirmPassword matches strictly`() {
        assertNull(Validators.validateConfirmPassword("Cookly2025", "Cookly2025"))
        assertNotNull(Validators.validateConfirmPassword("Cookly2025", "Different1"))
    }

    @Test
    fun `filterRecipes matches category, quick tag, and ingredient search`() {
        val indian = filterRecipesUseCase(SeedRecipes.allRecipes, query = "", category = "Indian Cuisine")
        assertTrue(indian.any { it.id == "velvety-butter-chicken" })

        val salmonByIngredient = filterRecipesUseCase(SeedRecipes.allRecipes, query = "salmon")
        assertEquals(1, salmonByIngredient.size)
        assertEquals("herb-crusted-pan-salmon", salmonByIngredient.first().id)

        val quick = filterRecipesUseCase(SeedRecipes.allRecipes, query = "", tag = "30-minute dinners")
        assertTrue(quick.isNotEmpty())
        assertTrue(quick.all { it.prepTimeMinutes + it.cookTimeMinutes <= 30 || it.tags.any { t -> t.equals("30-minute dinners", ignoreCase = true) } })
    }

    @Test
    fun `mealDbDto extractIngredients reads beyond first 5 slots up to 20`() {
        val dto = MealDbMealDto(
            idMeal = "52772",
            strMeal = "Teriyaki Chicken",
            strIngredient1 = "Soy Sauce",
            strMeasure1 = "3/4 cup",
            strIngredient10 = "Ginger",
            strMeasure10 = "1 tsp",
            strIngredient20 = "Sesame Seeds",
            strMeasure20 = "1 tbsp",
        )
        val extracted = dto.extractIngredients()
        assertEquals(3, extracted.size)
        assertEquals("Soy Sauce", extracted[0].name)
        assertEquals("Ginger", extracted[1].name)
        assertEquals("Sesame Seeds", extracted[2].name)
    }
}
