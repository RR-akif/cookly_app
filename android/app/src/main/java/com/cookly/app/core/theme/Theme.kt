package com.cookly.app.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CooklyLightColorScheme = lightColorScheme(
    primary = CooklyColors.LightPrimary,
    onPrimary = CooklyColors.LightOnPrimary,
    primaryContainer = CooklyColors.LightPrimaryContainer,
    onPrimaryContainer = CooklyColors.LightOnPrimaryContainer,
    secondary = CooklyColors.LightSecondary,
    onSecondary = CooklyColors.LightOnSecondary,
    secondaryContainer = CooklyColors.LightSecondaryContainer,
    onSecondaryContainer = CooklyColors.LightOnSecondaryContainer,
    error = CooklyColors.LightError,
    onError = CooklyColors.LightOnError,
    errorContainer = CooklyColors.LightErrorContainer,
    onErrorContainer = CooklyColors.LightOnErrorContainer,
    background = CooklyColors.LightBackground,
    onBackground = CooklyColors.LightOnBackground,
    surface = CooklyColors.LightSurface,
    onSurface = CooklyColors.LightOnSurface,
    surfaceVariant = CooklyColors.LightSurfaceVariant,
    onSurfaceVariant = CooklyColors.LightOnSurfaceVariant,
    outline = CooklyColors.LightOutline,
    outlineVariant = CooklyColors.LightOutlineVariant,
    surfaceContainerLowest = CooklyColors.LightSurfaceContainerLowest,
    surfaceContainerLow = CooklyColors.LightSurfaceContainerLow,
    surfaceContainer = CooklyColors.LightSurfaceContainer,
    surfaceContainerHigh = CooklyColors.LightSurfaceContainerHigh,
)

@Composable
fun CooklyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CooklyLightColorScheme,
        typography = CooklyTypography,
        content = content,
    )
}
