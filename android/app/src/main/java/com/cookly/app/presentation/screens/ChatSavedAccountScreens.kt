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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cookly.app.core.theme.CooklyColors
import com.cookly.app.core.theme.MonoTextStyle
import com.cookly.app.data.local.StitchImages
import com.cookly.app.domain.models.Recipe
import com.cookly.app.domain.models.UserProfile
import com.cookly.app.presentation.components.CategoryPill
import com.cookly.app.presentation.components.CooklyErrorBanner
import com.cookly.app.presentation.components.RecipeAsyncImage
import com.cookly.app.presentation.viewmodels.AiChatUiState
import com.cookly.app.presentation.viewmodels.AuthUiState

@Composable
fun CooklyAiChatScreen(
    uiState: AiChatUiState,
    userName: String,
    onInputChange: (String) -> Unit,
    onSend: (String?) -> Unit,
    onBack: () -> Unit,
) {
    val quickPrompts = listOf(
        "What can I swap for heavy cream?",
        "How do I make this spicier?",
        "Best side dish pairing?",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CooklyColors.LightSurface),
    ) {
        Surface(color = CooklyColors.LightSurfaceContainerLowest, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .background(CooklyColors.LightSurfaceContainerLow, CircleShape),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(CooklyColors.LightPrimary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Cookly AI Chef", style = MaterialTheme.typography.titleMedium, color = CooklyColors.LightOnSurface)
                    Text(
                        uiState.recipe?.title ?: "Live culinary assistant",
                        style = MaterialTheme.typography.bodySmall,
                        color = CooklyColors.LightSecondary,
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(uiState.messages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isUser) 18.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 18.dp,
                        ),
                        color = if (isUser) CooklyColors.LightPrimary else CooklyColors.LightSurfaceContainerLowest,
                        shadowElevation = if (isUser) 0.dp else 1.dp,
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isUser) Color.White else CooklyColors.LightOnSurface,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.timestampLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isUser) Color.White.copy(alpha = 0.7f) else CooklyColors.LightOnSurfaceVariant,
                            )
                        }
                    }
                }
            }
            if (uiState.isSending) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = CooklyColors.LightPrimary)
                        Text("Cookly AI is thinking...", style = MaterialTheme.typography.bodySmall, color = CooklyColors.LightOnSurfaceVariant)
                    }
                }
            }
        }

        if (!uiState.error.isNullOrBlank()) {
            CooklyErrorBanner(uiState.error, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(quickPrompts) { prompt ->
                CategoryPill(
                    label = prompt,
                    selected = false,
                    onClick = { onSend(prompt) },
                )
            }
        }

        Surface(color = CooklyColors.LightSurfaceContainerLowest, shadowElevation = 8.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = uiState.input,
                    onValueChange = onInputChange,
                    placeholder = { Text("Ask Cookly AI about cooking, swaps...") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(999.dp),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CooklyColors.LightSurface,
                        unfocusedContainerColor = CooklyColors.LightSurface,
                    ),
                )
                IconButton(
                    onClick = { onSend(null) },
                    enabled = uiState.input.isNotBlank() && !uiState.isSending,
                    modifier = Modifier
                        .size(48.dp)
                        .background(CooklyColors.LightPrimary, CircleShape),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun SavedRecipesScreen(
    savedRecipes: List<Recipe>,
    onSelectRecipe: (Recipe) -> Unit,
    onCookNow: (Recipe) -> Unit,
    onRemoveRecipe: (Recipe) -> Unit,
    onClearAll: () -> Unit,
    onExploreRecipes: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CooklyColors.LightSurface)
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Saved Cookbook", style = MaterialTheme.typography.labelMedium, color = CooklyColors.LightSecondary)
                Text("Your Saved Recipes", style = MaterialTheme.typography.headlineLarge, color = CooklyColors.LightOnSurface)
            }
            if (savedRecipes.isNotEmpty()) {
                TextButton(onClick = onClearAll) {
                    Text("Clear All", color = CooklyColors.LightError)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (savedRecipes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = CooklyColors.LightPrimary, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("No saved recipes yet", style = MaterialTheme.typography.headlineMedium, color = CooklyColors.LightOnSurface)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Tap the heart icon on any recipe to keep it handy for weeknight cooking.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CooklyColors.LightOnSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onExploreRecipes,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CooklyColors.LightPrimary),
                ) {
                    Text("Explore Recipes")
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items(savedRecipes, key = { it.id }) { recipe ->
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
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RecipeAsyncImage(
                                imageUrl = recipe.imageUrl,
                                contentDescription = recipe.title,
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(recipe.category, style = MaterialTheme.typography.labelMedium, color = CooklyColors.Accent)
                                Text(recipe.title, style = MaterialTheme.typography.titleMedium, color = CooklyColors.LightOnSurface)
                                Text(
                                    "${recipe.prepTimeMinutes + recipe.cookTimeMinutes} min · ${recipe.difficulty}",
                                    style = MonoTextStyle,
                                    color = CooklyColors.LightOnSurfaceVariant,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { onCookNow(recipe) }, contentPadding = PaddingValues(0.dp)) {
                                        Text("Cook Now", color = CooklyColors.LightPrimary)
                                    }
                                    TextButton(onClick = { onRemoveRecipe(recipe) }, contentPadding = PaddingValues(0.dp)) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = CooklyColors.LightError, modifier = Modifier.size(18.dp))
                                    }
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
fun AccountProfileScreen(
    authState: AuthUiState,
    user: UserProfile?,
    savedCount: Int,
    onOpenSaved: () -> Unit,
    onUpdateProfile: (String, String, () -> Unit) -> Unit,
    onChangePassword: (String, String, () -> Unit) -> Unit,
    onLogout: () -> Unit,
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CooklyColors.LightSurface)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text("Account & Kitchen", style = MaterialTheme.typography.headlineLarge, color = CooklyColors.LightOnSurface)

        if (!authState.error.isNullOrBlank()) {
            CooklyErrorBanner(authState.error)
        }

        if (!authState.infoMessage.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CooklyColors.SuccessSoft,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CooklyColors.Success)
                    Text(authState.infoMessage, style = MaterialTheme.typography.bodyMedium, color = CooklyColors.LightOnPrimaryContainer)
                }
            }
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CooklyColors.LightSurfaceContainerLowest),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                RecipeAsyncImage(
                    imageUrl = user?.avatarUrl ?: StitchImages.AVATAR_MAYA,
                    contentDescription = "Profile photo",
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .border(2.dp, CooklyColors.LightPrimaryContainer, CircleShape),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(user?.displayName ?: "Maya Lin", style = MaterialTheme.typography.headlineSmall, color = CooklyColors.LightOnSurface)
                    Text(user?.email ?: "", style = MaterialTheme.typography.bodyMedium, color = CooklyColors.LightOnSurfaceVariant)
                    Text("Member since ${user?.memberSince ?: "2025"}", style = MaterialTheme.typography.labelMedium, color = CooklyColors.LightPrimary)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenSaved),
                shape = RoundedCornerShape(18.dp),
                color = CooklyColors.LightPrimaryContainer.copy(alpha = 0.55f),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("$savedCount", style = MaterialTheme.typography.displayLarge, color = CooklyColors.LightPrimary)
                    Text("Saved Recipes", style = MaterialTheme.typography.labelLarge, color = CooklyColors.LightOnPrimaryContainer)
                }
            }
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                color = CooklyColors.AccentSoft,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${user?.aiGuidesCooked ?: 0}", style = MaterialTheme.typography.displayLarge, color = CooklyColors.LightSecondary)
                    Text("AI Guides Cooked", style = MaterialTheme.typography.labelLarge, color = CooklyColors.LightOnSecondaryContainer)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { showEditDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Edit Profile")
            }

            OutlinedButton(
                onClick = { showPasswordDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Change Password")
            }

            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CooklyColors.LightError),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out")
            }
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(user?.displayName.orEmpty()) }
        var avatar by remember { mutableStateOf(user?.avatarUrl ?: StitchImages.AVATAR_MAYA) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = avatar,
                        onValueChange = { avatar = it },
                        label = { Text("Avatar URL") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { onUpdateProfile(name, avatar) { showEditDialog = false } }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showPasswordDialog) {
        var newPass by remember { mutableStateOf("") }
        var confirmPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = { Text("Change Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("New Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = confirmPass,
                        onValueChange = { confirmPass = it },
                        label = { Text("Confirm Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { onChangePassword(newPass, confirmPass) { showPasswordDialog = false } }) {
                    Text("Update")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) { Text("Cancel") }
            },
        )
    }
}
