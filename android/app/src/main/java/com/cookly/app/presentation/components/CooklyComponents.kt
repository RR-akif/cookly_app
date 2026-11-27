package com.cookly.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.cookly.app.core.theme.CooklyColors
import com.cookly.app.core.theme.MonoTextStyle
import com.cookly.app.data.local.StitchImages
import com.cookly.app.domain.models.Recipe
import com.cookly.app.presentation.navigation.CooklyRoute

@Composable
fun CooklyBottomBar(
    currentRoute: String?,
    savedCount: Int,
    onNavigate: (CooklyRoute) -> Unit,
) {
    NavigationBar(
        containerColor = CooklyColors.LightSurfaceContainerLowest.copy(alpha = 0.96f),
        tonalElevation = 2.dp,
    ) {
        NavigationBarItem(
            selected = currentRoute == CooklyRoute.Home.route,
            onClick = { onNavigate(CooklyRoute.Home) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == CooklyRoute.Home.route) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = "Home",
                )
            },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = CooklyColors.LightPrimary,
                selectedTextColor = CooklyColors.LightPrimary,
                indicatorColor = CooklyColors.LightPrimaryContainer,
                unselectedIconColor = CooklyColors.LightOnSurfaceVariant,
                unselectedTextColor = CooklyColors.LightOnSurfaceVariant,
            ),
        )
        NavigationBarItem(
            selected = currentRoute == CooklyRoute.Saved.route,
            onClick = { onNavigate(CooklyRoute.Saved) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == CooklyRoute.Saved.route) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Saved",
                )
            },
            label = {
                Text(if (savedCount > 0) "Saved ($savedCount)" else "Saved")
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = CooklyColors.LightPrimary,
                selectedTextColor = CooklyColors.LightPrimary,
                indicatorColor = CooklyColors.LightPrimaryContainer,
                unselectedIconColor = CooklyColors.LightOnSurfaceVariant,
                unselectedTextColor = CooklyColors.LightOnSurfaceVariant,
            ),
        )
        NavigationBarItem(
            selected = currentRoute == CooklyRoute.Account.route,
            onClick = { onNavigate(CooklyRoute.Account) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == CooklyRoute.Account.route) Icons.Filled.Person else Icons.Outlined.Person,
                    contentDescription = "Account",
                )
            },
            label = { Text("Account") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = CooklyColors.LightPrimary,
                selectedTextColor = CooklyColors.LightPrimary,
                indicatorColor = CooklyColors.LightPrimaryContainer,
                unselectedIconColor = CooklyColors.LightOnSurfaceVariant,
                unselectedTextColor = CooklyColors.LightOnSurfaceVariant,
            ),
        )
    }
}

@Composable
fun RecipeAsyncImage(
    imageUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val resolvedUrl = StitchImages.normalizeImageUrl(imageUrl)
    SubcomposeAsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(resolvedUrl)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CooklyColors.LightSurfaceContainer),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = CooklyColors.LightPrimary,
                    strokeWidth = 2.dp,
                )
            }
        },
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                CooklyColors.LightPrimaryContainer,
                                CooklyColors.LightSurfaceContainerHigh,
                            )
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = null,
                    tint = CooklyColors.LightPrimary,
                    modifier = Modifier.size(28.dp),
                )
            }
        },
    )
}

@Composable
fun RecipeCard(
    recipe: Recipe,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = CooklyColors.LightSurfaceContainerLowest,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 144.dp else 176.dp),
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
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f))
                            )
                        ),
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = CooklyColors.LightSurfaceContainerLowest.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                ) {
                    Text(
                        text = "${recipe.prepTimeMinutes + recipe.cookTimeMinutes} min",
                        style = MonoTextStyle,
                        color = CooklyColors.LightPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(36.dp)
                        .background(
                            color = CooklyColors.LightSurfaceContainerLowest.copy(alpha = 0.92f),
                            shape = CircleShape,
                        ),
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isSaved) "Remove from saved" else "Save recipe",
                        tint = if (isSaved) CooklyColors.Accent else CooklyColors.LightOnSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = recipe.category.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = CooklyColors.Accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = recipe.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CooklyColors.LightOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = recipe.difficulty,
                        style = MaterialTheme.typography.bodySmall,
                        color = CooklyColors.LightOnSurfaceVariant,
                    )
                    Text(
                        text = "${recipe.servings} servings",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = CooklyColors.LightPrimary,
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .border(
                width = 1.dp,
                color = if (selected) CooklyColors.LightPrimary else CooklyColors.LightOutlineVariant,
                shape = RoundedCornerShape(999.dp),
            ),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) CooklyColors.LightPrimary else CooklyColors.LightSurfaceContainerLowest,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) CooklyColors.LightOnPrimary else CooklyColors.LightOnSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

@Composable
fun CooklyErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = CooklyColors.LightErrorContainer,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = CooklyColors.LightOnErrorContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}
