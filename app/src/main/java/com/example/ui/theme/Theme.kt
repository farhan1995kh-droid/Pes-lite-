package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val EPitchDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = NavyDeepest,
    primaryContainer = NavyCardElevated,
    onPrimaryContainer = ElectricCyan,
    secondary = VibrantYellow,
    onSecondary = NavyDeepest,
    secondaryContainer = ColorTokens.YellowContainer,
    onSecondaryContainer = VibrantYellow,
    tertiary = EpicGold,
    onTertiary = NavyDeepest,
    background = NavyPrimary,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavyCard,
    onSurfaceVariant = TextSecondary,
    outline = NavyBorder,
    error = DangerRed,
    onError = TextPrimary
)

private object ColorTokens {
    val YellowContainer = androidx.compose.ui.graphics.Color(0xFF3A3500)
}

@Composable
fun EPitchTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EPitchDarkColorScheme,
        typography = AppTypography,
        content = content
    )
}
