package com.cookly.app.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cookly.app.core.theme.CooklyColors
import com.cookly.app.core.utils.Validators
import com.cookly.app.data.local.StitchImages
import com.cookly.app.presentation.components.CooklyErrorBanner
import com.cookly.app.presentation.components.RecipeAsyncImage
import com.cookly.app.presentation.viewmodels.AuthUiState
import java.util.Calendar

@Composable
fun AuthLandingScreen(
    uiState: AuthUiState,
    onGoLogin: () -> Unit,
    onGoRegister: () -> Unit,
    onGoogleSignIn: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CooklyColors.LightSurface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(CooklyColors.LightPrimary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.RestaurantMenu,
                        contentDescription = null,
                        tint = CooklyColors.LightOnPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column {
                    Text(
                        text = "Cookly",
                        style = MaterialTheme.typography.headlineSmall,
                        color = CooklyColors.LightOnSurface,
                    )
                    Text(
                        text = "Discover · Cook · Enjoy",
                        style = MaterialTheme.typography.labelMedium,
                        color = CooklyColors.LightSecondary,
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = CooklyColors.AccentSoft,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = CooklyColors.LightSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Gemini AI",
                        style = MaterialTheme.typography.labelMedium,
                        color = CooklyColors.LightSecondary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        RecipeAsyncImage(
            imageUrl = StitchImages.HERO_AUTH_TABLE,
            contentDescription = "Cookly curated dishes",
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp)
                .clip(RoundedCornerShape(24.dp)),
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Your next favourite meal starts here.",
                style = MaterialTheme.typography.displayLarge,
                color = CooklyColors.LightOnSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Explore curated global recipes, step-by-step AI cooking guidance, and instant ingredient swaps tailored to your kitchen.",
                style = MaterialTheme.typography.bodyMedium,
                color = CooklyColors.LightOnSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        if (!uiState.error.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            CooklyErrorBanner(uiState.error)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onGoLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CooklyColors.LightPrimary),
            ) {
                Text("Log In", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = onGoRegister,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CooklyColors.LightSurfaceContainerLowest,
                    contentColor = CooklyColors.LightPrimary,
                ),
            ) {
                Text("Create Account", style = MaterialTheme.typography.labelLarge)
            }
            GoogleSignInButton(
                enabled = !uiState.isLoading,
                onClick = onGoogleSignIn,
            )
        }
    }
}

@Composable
private fun GoogleSignInButton(
    enabled: Boolean,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = CooklyColors.LightSurfaceContainerLowest,
            contentColor = CooklyColors.LightOnSurface,
        ),
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(CooklyColors.LightSurfaceContainerHigh, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "G",
                style = MaterialTheme.typography.labelLarge,
                color = CooklyColors.LightPrimary,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text("Continue with Google", style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun LoginScreen(
    uiState: AuthUiState,
    onBack: () -> Unit,
    onGoRegister: () -> Unit,
    onLogin: (String, String) -> Unit,
    onResetPassword: (String) -> Unit,
    onGoogleSignIn: () -> Unit = {},
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CooklyColors.LightSurface)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .background(CooklyColors.LightSurfaceContainerLowest, CircleShape)
                        .border(1.dp, CooklyColors.LightOutlineVariant, CircleShape),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Cookly", style = MaterialTheme.typography.headlineSmall, color = CooklyColors.LightPrimary)
                Spacer(modifier = Modifier.width(44.dp))
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Welcome back", style = MaterialTheme.typography.headlineLarge, color = CooklyColors.LightOnSurface)
                Text(
                    "Sign in to access your saved recipes and Cookly AI kitchen assistant.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CooklyColors.LightOnSurfaceVariant,
                )
            }

            if (!uiState.error.isNullOrBlank()) {
                CooklyErrorBanner(uiState.error)
            }

            if (!uiState.infoMessage.isNullOrBlank()) {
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
                        Text(uiState.infoMessage, style = MaterialTheme.typography.bodyMedium, color = CooklyColors.LightOnPrimaryContainer)
                    }
                }
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email address") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CooklyColors.LightSurfaceContainerLowest,
                    unfocusedContainerColor = CooklyColors.LightSurfaceContainerLowest,
                ),
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle password",
                        )
                    }
                },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CooklyColors.LightSurfaceContainerLowest,
                    unfocusedContainerColor = CooklyColors.LightSurfaceContainerLowest,
                ),
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { onResetPassword(email) }) {
                    Text("Forgot password?", color = CooklyColors.LightSecondary)
                }
            }

            Button(
                onClick = { onLogin(email, password) },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CooklyColors.LightPrimary),
            ) {
                Text(if (uiState.isLoading) "Signing in..." else "Log In", style = MaterialTheme.typography.labelLarge)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = CooklyColors.LightOutlineVariant)
                Text("or", style = MaterialTheme.typography.labelMedium, color = CooklyColors.LightOnSurfaceVariant)
                HorizontalDivider(modifier = Modifier.weight(1f), color = CooklyColors.LightOutlineVariant)
            }

            GoogleSignInButton(
                enabled = !uiState.isLoading,
                onClick = onGoogleSignIn,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("New to Cookly?", style = MaterialTheme.typography.bodyMedium, color = CooklyColors.LightOnSurfaceVariant)
            TextButton(onClick = onGoRegister) {
                Text("Create Account", color = CooklyColors.LightPrimary)
            }
        }
    }
}

@Composable
fun RegisterScreen(
    uiState: AuthUiState,
    onBack: () -> Unit,
    onGoLogin: () -> Unit,
    onRegister: (String, String, String) -> Unit,
    onGoogleSignIn: () -> Unit = {},
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CooklyColors.LightSurface)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .background(CooklyColors.LightSurfaceContainerLowest, CircleShape)
                        .border(1.dp, CooklyColors.LightOutlineVariant, CircleShape),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Cookly", style = MaterialTheme.typography.headlineSmall, color = CooklyColors.LightPrimary)
                Spacer(modifier = Modifier.width(44.dp))
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Start your kitchen", style = MaterialTheme.typography.headlineLarge, color = CooklyColors.LightOnSurface)
                Text(
                    "Create your Cookly account to save recipes and cook with Gemini AI.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CooklyColors.LightOnSurfaceVariant,
                )
            }

            if (!uiState.error.isNullOrBlank()) {
                CooklyErrorBanner(uiState.error)
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email address") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CooklyColors.LightSurfaceContainerLowest,
                    unfocusedContainerColor = CooklyColors.LightSurfaceContainerLowest,
                ),
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password (min 8 chars + number)") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle password",
                        )
                    }
                },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CooklyColors.LightSurfaceContainerLowest,
                    unfocusedContainerColor = CooklyColors.LightSurfaceContainerLowest,
                ),
            )

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirm password") },
                leadingIcon = { Icon(Icons.Default.VerifiedUser, contentDescription = null) },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CooklyColors.LightSurfaceContainerLowest,
                    unfocusedContainerColor = CooklyColors.LightSurfaceContainerLowest,
                ),
            )

            Button(
                onClick = { onRegister(email, password, confirmPassword) },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CooklyColors.LightPrimary),
            ) {
                Text(if (uiState.isLoading) "Creating Account..." else "Create Account", style = MaterialTheme.typography.labelLarge)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = CooklyColors.LightOutlineVariant)
                Text("or", style = MaterialTheme.typography.labelMedium, color = CooklyColors.LightOnSurfaceVariant)
                HorizontalDivider(modifier = Modifier.weight(1f), color = CooklyColors.LightOutlineVariant)
            }

            GoogleSignInButton(
                enabled = !uiState.isLoading,
                onClick = onGoogleSignIn,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Already have an account?", style = MaterialTheme.typography.bodyMedium, color = CooklyColors.LightOnSurfaceVariant)
            TextButton(onClick = onGoLogin) {
                Text("Log In", color = CooklyColors.LightPrimary)
            }
        }
    }
}

@Composable
fun WelcomeScreen(
    userName: String,
    onEnter: () -> Unit,
) {
    val greeting = remember { Validators.greetingForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }
    val firstName = userName.split(" ").firstOrNull().orEmpty().ifBlank { "Chef" }

    Box(modifier = Modifier.fillMaxSize()) {
        RecipeAsyncImage(
            imageUrl = StitchImages.WELCOME_BG_KITCHEN,
            contentDescription = "Cookly kitchen",
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.45f),
                            Color.Black.copy(alpha = 0.35f),
                            Color.Black.copy(alpha = 0.85f),
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = CooklyColors.LightSurfaceContainerLowest.copy(alpha = 0.92f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Default.RestaurantMenu, contentDescription = null, tint = CooklyColors.LightPrimary, modifier = Modifier.size(18.dp))
                        Text("Cookly", style = MaterialTheme.typography.labelLarge, color = CooklyColors.LightPrimary)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = CooklyColors.LightPrimary,
                ) {
                    Text(
                        "Ready to cook",
                        style = MaterialTheme.typography.labelMedium,
                        color = CooklyColors.LightOnPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "$greeting, $firstName",
                    style = MaterialTheme.typography.titleMedium,
                    color = CooklyColors.LightPrimaryContainer,
                )
                Text(
                    text = "Your personal kitchen, reimagined.",
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White,
                )
                Text(
                    text = "Discover handpicked recipes from around the world, generate clear step-by-step cooking guides, and ask Cookly AI anything while you cook.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.9f),
                )
                Button(
                    onClick = onEnter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CooklyColors.LightPrimary),
                ) {
                    Text("Enter", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}
