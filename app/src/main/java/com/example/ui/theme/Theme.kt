package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val HighDensityColorScheme = lightColorScheme(
    primary = HighDensityPrimary,
    onPrimary = Color.White,
    primaryContainer = HighDensityPrimaryContainer,
    onPrimaryContainer = HighDensityPrimary,
    secondary = VwapCyan,
    onSecondary = Color.White,
    secondaryContainer = HighDensitySurfaceVariant,
    onSecondaryContainer = HighDensityTextPrimary,
    tertiary = High15mGold,
    error = BearishRed,
    errorContainer = BearishRedContainer,
    onError = Color.White,
    onErrorContainer = BearishRed,
    background = HighDensityBg,
    onBackground = HighDensityTextPrimary,
    surface = HighDensitySurface,
    onSurface = HighDensityTextPrimary,
    surfaceVariant = HighDensitySurfaceVariant,
    onSurfaceVariant = HighDensityTextSecondary,
    outline = HighDensityOutline,
    outlineVariant = HighDensityOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = HighDensityPrimaryContainer,
    onPrimary = HighDensityDark,
    primaryContainer = HighDensityPrimary,
    onPrimaryContainer = Color.White,
    secondary = HighDensitySurfaceVariant,
    onSecondary = HighDensityTextPrimary,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = TextBright,
    tertiary = High15mGold,
    error = BearishRed,
    errorContainer = BearishRedDim,
    onError = Color.White,
    onErrorContainer = BearishRed,
    background = DarkBackground,
    onBackground = TextBright,
    surface = DarkSurface,
    onSurface = TextBright,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextMuted,
    outline = DarkCardBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Default to High Density light canvas as specified in design
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else HighDensityColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
