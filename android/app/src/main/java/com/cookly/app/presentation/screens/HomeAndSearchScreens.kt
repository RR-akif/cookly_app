package com.cookly.app.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cookly.app.core.theme.CooklyColors
import com.cookly.app.core.utils.Validators
import com.cookly.app.data.local.SeedRecipes
import com.cookly.app.data.local.StitchImages
import com.cookly.app.domain.models.Recipe
import com.cookly.app.domain.models.UserProfile
import com.cookly.app.presentation.components.CategoryPill
import com.cookly.app.presentation.components.CooklyErrorBanner
import com.cookly.app.presentation.components.RecipeAsyncImage
import com.cookly.app.presentation.components.RecipeCard
import com.cookly.app.presentation.viewmodels.HomeViewModel
import com.cookly.app.presentation.viewmodels.SearchUiState
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeDiscoveryScreen(
    user: UserProfile?,
    savedIds: Set<String>,
    homeViewModel: HomeViewModel,
    onOpenSearch: (String?) -> Unit,
    onSelectRecipe: (Recipe) -> Unit,
    onToggleSave: (Recipe) -> Unit,
    onOpenAccount: () -> Unit,
) {
    val greeting = remember { Validators.greetingForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }
    val firstName = user?.displayName?.split(" ")?.firstOrNull().orEmpty().ifBlank { "Maya" }
    val catalog by homeViewModel.catalog.collectAsStateWithLifecycle()
    val popularRecipes = remember(catalog) { catalog.filter { it.section == "popular" } }
    val trendingRecipes = remember(catalog) { catalog.filter { it.section == "trending" } }
    val quickRecipes = remember(catalog) { catalog.filter { it.section == "quick" } }
    val recommendedRecipes = remember(catalog) { catalog.filter { it.section == "recommended" } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CooklyColors.LightSurface),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CooklyColors.LightSurface)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "$greeting, $firstName",
                            style = MaterialTheme.typography.labelLarge,
                            color = CooklyColors.LightSecondary,
                        )
                        Text(
                            text = "What are we cooking?",
                            style = MaterialTheme.typography.headlineLarge,
                            color = CooklyColors.LightOnSurface,
                        )
                    }
                    RecipeAsyncImage(
                        imageUrl = user?.avatarUrl ?: StitchImages.AVATAR_MAYA,
                        contentDescription = "Account profile",
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(2.dp, CooklyColors.LightPrimaryContainer, CircleShape)
                            .clickable(onClick = onOpenAccount),
                    )
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onOpenSearch(null) },
                    shape = RoundedCornerShape(999.dp),
                    color = CooklyColors.LightSurfaceContainerLowest,
                    shadowElevation = 2.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CooklyColors.LightOutlineVariant, RoundedCornerShape(999.dp))
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = CooklyColors.LightPrimary)
                        Text(
                            text = "Search recipes, ingredients, cuisines...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CooklyColors.LightOnSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CooklyColors.LightSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Visual Food Categories
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Food Categories", style = MaterialTheme.typography.headlineMedium, color = CooklyColors.LightOnSurface)
                    Text(
                        "${homeViewModel.visualCategories.size + homeViewModel.remainingCategories.size} cuisines",
                        style = MaterialTheme.typography.labelMedium,
                        color = CooklyColors.LightPrimary,
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(homeViewModel.visualCategories) { cat ->
                        Column(
                            modifier = Modifier
                                .width(84.dp)
                                .clickable { onOpenSearch(cat.name) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            RecipeAsyncImage(
                                imageUrl = cat.imageUrl,
                                contentDescription = cat.name,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                            )
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = CooklyColors.LightOnSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                            )
                        }
                    }
                }

                FlowRow(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    homeViewModel.remainingCategories.forEach { category ->
                        CategoryPill(
                            label = category,
                            selected = false,
                            onClick = { onOpenSearch(category) },
                        )
                    }
                }
            }
        }

        // Popular Recipes
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Popular Recipes", style = MaterialTheme.typography.headlineMedium, color = CooklyColors.LightOnSurface)
                    TextButton(onClick = { onOpenSearch(null) }) {
                        Text("See all", color = CooklyColors.LightPrimary)
                    }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(popularRecipes, key = { it.id }) { recipe ->
                        RecipeCard(
                            recipe = recipe,
                            isSaved = savedIds.contains(recipe.id),
                            onClick = { onSelectRecipe(recipe) },
                            onToggleSave = { onToggleSave(recipe) },
                            modifier = Modifier.width(250.dp),
                        )
                    }
                }
            }
        }

        // Trending Recipes
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Trending Recipes", style = MaterialTheme.typography.headlineMedium, color = CooklyColors.LightOnSurface)
                    Surface(shape = RoundedCornerShape(999.dp), color = CooklyColors.AccentSoft) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = CooklyColors.LightSecondary, modifier = Modifier.size(14.dp))
                            Text("This week", style = MaterialTheme.typography.labelMedium, color = CooklyColors.LightSecondary)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    trendingRecipes.forEach { recipe ->
                        RecipeCard(
                            recipe = recipe,
                            isSaved = savedIds.contains(recipe.id),
                            onClick = { onSelectRecipe(recipe) },
                            onToggleSave = { onToggleSave(recipe) },
                            compact = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Quick & Easy Meals
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Quick & Easy Meals", style = MaterialTheme.typography.headlineMedium, color = CooklyColors.LightOnSurface)
                    Text("Under 20 min", style = MaterialTheme.typography.labelMedium, color = CooklyColors.LightPrimary)
                }
                quickRecipes.forEach { recipe ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectRecipe(recipe) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = CooklyColors.LightSurfaceContainerLowest),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            RecipeAsyncImage(
                                imageUrl = recipe.imageUrl,
                                contentDescription = recipe.title,
                                modifier = Modifier
                                    .size(88.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Surface(shape = RoundedCornerShape(999.dp), color = CooklyColors.LightPrimaryContainer) {
                                    Text(
                                        recipe.category,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CooklyColors.LightOnPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                                Text(recipe.title, style = MaterialTheme.typography.titleMedium, color = CooklyColors.LightOnSurface)
                                Text(
                                    "${recipe.prepTimeMinutes + recipe.cookTimeMinutes} min · ${recipe.difficulty}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CooklyColors.LightOnSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recommended for You
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Recommended for You", style = MaterialTheme.typography.headlineMedium, color = CooklyColors.LightOnSurface)
                    Text("AI Pick", style = MaterialTheme.typography.labelMedium, color = CooklyColors.LightSecondary)
                }
                recommendedRecipes.forEach { recipe ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelectRecipe(recipe) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CooklyColors.LightSurfaceContainerLowest),
                    ) {
                        Column {
                            RecipeAsyncImage(
                                imageUrl = recipe.imageUrl,
                                contentDescription = recipe.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(176.dp),
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                                    Text(recipe.title, style = MaterialTheme.typography.titleLarge, color = CooklyColors.LightOnSurface)
                                    Text(
                                        "${recipe.prepTimeMinutes + recipe.cookTimeMinutes} min · ${recipe.difficulty} · High Protein",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CooklyColors.LightOnSurfaceVariant,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(CooklyColors.LightPrimaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = CooklyColors.LightOnPrimaryContainer)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchRecipesScreen(
    uiState: SearchUiState,
    savedIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSelectTag: (String?) -> Unit,
    onSelectRecipe: (Recipe) -> Unit,
    onToggleSave: (Recipe) -> Unit,
    onBack: () -> Unit,
) {
    val allCategories = remember {
        SeedRecipes.visualCategories.map { it.name } + SeedRecipes.remainingCategories
    }
    val quickTags = remember { listOf("30-minute dinners", "High protein", "One-pot meals") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CooklyColors.LightSurface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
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

            OutlinedTextField(
                value = uiState.query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search recipes, ingredients...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CooklyColors.LightPrimary) },
                trailingIcon = {
                    if (uiState.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(999.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CooklyColors.LightSurfaceContainerLowest,
                    unfocusedContainerColor = CooklyColors.LightSurfaceContainerLowest,
                ),
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(quickTags) { tag ->
                CategoryPill(
                    label = tag,
                    selected = uiState.selectedTag == tag,
                    onClick = { onSelectTag(tag) },
                )
            }
            items(allCategories) { category ->
                CategoryPill(
                    label = category,
                    selected = uiState.selectedCategory == category,
                    onClick = { onSelectCategory(category) },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!uiState.error.isNullOrBlank()) {
            CooklyErrorBanner(uiState.error, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CooklyColors.LightPrimary)
            }
        } else if (uiState.results.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("No matching recipes", style = MaterialTheme.typography.headlineMedium, color = CooklyColors.LightOnSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Try a broader ingredient or clear your active category filter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CooklyColors.LightOnSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 168.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(uiState.results, key = { it.id }) { recipe ->
                    RecipeCard(
                        recipe = recipe,
                        isSaved = savedIds.contains(recipe.id),
                        onClick = { onSelectRecipe(recipe) },
                        onToggleSave = { onToggleSave(recipe) },
                        compact = true,
                    )
                }
            }
        }
    }
}
