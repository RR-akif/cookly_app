package com.cookly.app.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.cookly.app.core.theme.CooklyColors
import com.cookly.app.core.theme.MonoTextStyle
import com.cookly.app.domain.models.Recipe
import com.cookly.app.presentation.components.CategoryPill
import com.cookly.app.presentation.components.CooklyErrorBanner
import com.cookly.app.presentation.components.RecipeAsyncImage
import com.cookly.app.presentation.viewmodels.CookingGuideUiState
import com.cookly.app.presentation.viewmodels.RecipeDetailsUiState

@Composable
fun RecipeDetailsScreen(
    uiState: RecipeDetailsUiState,
    isSaved: Boolean,
    onToggleIngredient: (Int) -> Unit,
    onToggleSave: () -> Unit,
    onBack: () -> Unit,
    onGenerateFood: (Recipe) -> Unit,
    onOpenChat: (Recipe) -> Unit,
) {
    val recipe = uiState.recipe
    if (recipe == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CooklyColors.LightSurface)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(color = CooklyColors.LightPrimary)
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Recipe not found", style = MaterialTheme.typography.headlineMedium, color = CooklyColors.LightOnSurface)
                    OutlinedButton(onClick = onBack, shape = RoundedCornerShape(999.dp)) {
                        Text("Go Back")
                    }
                }
            }
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CooklyColors.LightSurface),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                ) {
                    RecipeAsyncImage(
                        imageUrl = recipe.imageUrl,
                        contentDescription = recipe.title,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.65f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(42.dp)
                                .background(CooklyColors.LightSurfaceContainerLowest.copy(alpha = 0.92f), CircleShape),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        IconButton(
                            onClick = onToggleSave,
                            modifier = Modifier
                                .size(42.dp)
                                .background(CooklyColors.LightSurfaceContainerLowest.copy(alpha = 0.92f), CircleShape),
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (isSaved) "Remove saved" else "Save recipe",
                                tint = if (isSaved) CooklyColors.Accent else CooklyColors.LightOnSurface,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(shape = RoundedCornerShape(999.dp), color = CooklyColors.Accent) {
                            Text(
                                text = recipe.category,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                        }
                        Text(
                            text = recipe.title,
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White,
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DetailMetricChip("Prep", "${recipe.prepTimeMinutes} min", Modifier.weight(1f))
                    DetailMetricChip("Cook", "${recipe.cookTimeMinutes} min", Modifier.weight(1f))
                    DetailMetricChip("Level", recipe.difficulty, Modifier.weight(1f))
                    DetailMetricChip("Serves", "${recipe.servings}", Modifier.weight(1f))
                }
            }

            item {
                Text(
                    text = recipe.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = CooklyColors.LightOnSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Ingredients", style = MaterialTheme.typography.headlineMedium, color = CooklyColors.LightOnSurface)
                        Text(
                            "${uiState.checkedIngredients.size}/${recipe.ingredients.size} prepped",
                            style = MonoTextStyle,
                            color = CooklyColors.LightPrimary,
                        )
                    }

                    recipe.ingredients.forEachIndexed { idx, ingredient ->
                        val checked = uiState.checkedIngredients.contains(idx)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onToggleIngredient(idx) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (checked) CooklyColors.LightPrimaryContainer.copy(alpha = 0.45f)
                            else CooklyColors.LightSurfaceContainerLowest,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(
                                            color = if (checked) CooklyColors.LightPrimary else Color.Transparent,
                                            shape = CircleShape,
                                        )
                                        .border(
                                            1.5.dp,
                                            if (checked) CooklyColors.LightPrimary else CooklyColors.LightOutline,
                                            CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (checked) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                    }
                                }
                                Text(
                                    text = ingredient.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    color = CooklyColors.LightOnSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = ingredient.quantity,
                                    style = MonoTextStyle,
                                    color = CooklyColors.LightSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = CooklyColors.LightSurfaceContainerLowest,
            shadowElevation = 10.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = { onOpenChat(recipe) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chat with AI")
                }
                Button(
                    onClick = { onGenerateFood(recipe) },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(52.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CooklyColors.LightPrimary),
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Generate Food")
                }
            }
        }
    }
}

@Composable
private fun DetailMetricChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CooklyColors.LightSurfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = CooklyColors.LightOnSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MonoTextStyle, color = CooklyColors.LightOnSurface)
        }
    }
}

@Composable
fun CookingInstructionsScreen(
    uiState: CookingGuideUiState,
    onBack: () -> Unit,
    onSelectDietary: (String) -> Unit,
    onGenerateAiGuide: () -> Unit,
    onSelectStep: (Int) -> Unit,
    onPreviousStep: () -> Unit,
    onNextStep: () -> Unit,
    onOpenChat: (Recipe) -> Unit,
) {
    val recipe = uiState.recipe
    if (recipe == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CooklyColors.LightSurface)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (uiState.isLoadingRecipe) {
                CircularProgressIndicator(color = CooklyColors.LightPrimary)
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Cooking guide unavailable", style = MaterialTheme.typography.headlineMedium, color = CooklyColors.LightOnSurface)
                    OutlinedButton(onClick = onBack, shape = RoundedCornerShape(999.dp)) {
                        Text("Go Back")
                    }
                }
            }
        }
        return
    }
    val guide = uiState.guide
    val steps = guide?.steps ?: recipe.steps
    val currentStep = steps.getOrNull(uiState.activeStepIndex)
    val dietaryOptions = listOf("Standard", "Gluten-Free", "High Protein", "Dairy-Free", "Low Spice")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CooklyColors.LightSurface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(42.dp)
                    .background(CooklyColors.LightSurfaceContainerLowest, CircleShape)
                    .border(1.dp, CooklyColors.LightOutlineVariant, CircleShape),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text("AI Cooking Guide", style = MaterialTheme.typography.labelMedium, color = CooklyColors.LightSecondary)
                Text(recipe.title, style = MaterialTheme.typography.titleMedium, color = CooklyColors.LightOnSurface)
            }
            IconButton(onClick = { onOpenChat(recipe) }) {
                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Ask Cookly AI", tint = CooklyColors.LightPrimary)
            }
        }

        if (steps.isNotEmpty()) {
            LinearProgressIndicator(
                progress = { (uiState.activeStepIndex + 1).toFloat() / steps.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = CooklyColors.LightPrimary,
                trackColor = CooklyColors.LightSurfaceContainerHigh,
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Tailor with Gemini AI", style = MaterialTheme.typography.titleMedium, color = CooklyColors.LightOnSurface)
                        Button(
                            onClick = onGenerateAiGuide,
                            enabled = !uiState.isLoading,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CooklyColors.LightPrimary),
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Generate Guide")
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(dietaryOptions) { _, pref ->
                            CategoryPill(
                                label = pref,
                                selected = uiState.dietaryPreference == pref,
                                onClick = { onSelectDietary(pref) },
                            )
                        }
                    }
                }
            }

            if (!uiState.error.isNullOrBlank()) {
                item { CooklyErrorBanner(uiState.error) }
            }

            if (uiState.completed) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CooklyColors.SuccessSoft,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CooklyColors.Success)
                            Text(
                                "Dish complete! Your Cookly progress has been logged.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CooklyColors.LightOnPrimaryContainer,
                            )
                        }
                    }
                }
            }

            if (currentStep != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = CooklyColors.LightSurfaceContainerLowest),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    ) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(shape = RoundedCornerShape(999.dp), color = CooklyColors.LightPrimaryContainer) {
                                    Text(
                                        "Step ${currentStep.stepNumber} of ${steps.size}",
                                        style = MonoTextStyle,
                                        color = CooklyColors.LightOnPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = CooklyColors.Accent, modifier = Modifier.size(16.dp))
                                    Text("${currentStep.estimatedMinutes} min", style = MonoTextStyle, color = CooklyColors.Accent)
                                }
                            }

                            Text(currentStep.title, style = MaterialTheme.typography.headlineMedium, color = CooklyColors.LightOnSurface)

                            if (!currentStep.imageUrl.isNullOrBlank()) {
                                RecipeAsyncImage(
                                    imageUrl = currentStep.imageUrl,
                                    contentDescription = currentStep.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(16.dp)),
                                )
                            }

                            Text(currentStep.instruction, style = MaterialTheme.typography.bodyLarge, color = CooklyColors.LightOnSurfaceVariant)

                            if (!currentStep.temperatureTip.isNullOrBlank()) {
                                Surface(shape = RoundedCornerShape(12.dp), color = CooklyColors.WarningSoft) {
                                    Text(
                                        "Heat Tip: ${currentStep.temperatureTip}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CooklyColors.Warning,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!guide?.tips.isNullOrEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = CooklyColors.LightSurfaceContainerLow) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Chef's Tips", style = MaterialTheme.typography.titleMedium, color = CooklyColors.LightPrimary)
                            guide?.tips.orEmpty().forEach { tip ->
                                Text("• $tip", style = MaterialTheme.typography.bodyMedium, color = CooklyColors.LightOnSurfaceVariant)
                            }
                        }
                    }
                }
            }

            itemsIndexed(steps) { idx, step ->
                val active = idx == uiState.activeStepIndex
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectStep(idx) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) CooklyColors.LightPrimaryContainer.copy(alpha = 0.5f)
                    else CooklyColors.LightSurfaceContainerLowest,
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(if (active) CooklyColors.LightPrimary else CooklyColors.LightSurfaceContainerHigh, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "${step.stepNumber}",
                                style = MonoTextStyle,
                                color = if (active) Color.White else CooklyColors.LightOnSurface,
                            )
                        }
                        Text(step.title, style = MaterialTheme.typography.titleMedium, color = CooklyColors.LightOnSurface, modifier = Modifier.weight(1f))
                        Text("${step.estimatedMinutes}m", style = MonoTextStyle, color = CooklyColors.LightOnSurfaceVariant)
                    }
                }
            }
        }

        Surface(color = CooklyColors.LightSurfaceContainerLowest, shadowElevation = 8.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onPreviousStep,
                    enabled = uiState.activeStepIndex > 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text("Previous")
                }
                Button(
                    onClick = onNextStep,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CooklyColors.LightPrimary),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (uiState.activeStepIndex >= steps.lastIndex) "Finish Dish" else "Next Step")
                }
            }
        }
    }
}
