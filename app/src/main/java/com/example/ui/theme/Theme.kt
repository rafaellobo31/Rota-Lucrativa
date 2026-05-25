package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Carbon High-Contrast night palette
private val CarbonDark = Color(0xFF121319)
private val CardBackground = Color(0xFF1B1D26)
private val AccentTeal = Color(0xFF00E5FF)
private val HighContrastGreen = Color(0xFF00E676)
private val HighContrastRed = Color(0xFFFF3D00)

private val DarkColorScheme = darkColorScheme(
    primary = AccentTeal,
    secondary = HighContrastGreen,
    tertiary = HighContrastRed,
    background = CarbonDark,
    surface = CardBackground,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1A73E8), // Professional Blue
    secondary = Color(0xFF188038), // Professional Success Green
    tertiary = Color(0xFFD93025), // Professional Critical Red
    background = Color(0xFFF7F9FC), // Light greyish blue bg
    surface = Color.White, // Clean white cards
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1A1C1E), // Deep charcoal primary text
    onSurface = Color(0xFF1A1C1E), // Deep charcoal inside cards
    onSurfaceVariant = Color(0xFF44474E), // Medium grey for labels and captions
    outline = Color(0xFFE1E2E9) // Crisp borders
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Default to light mode for the 'Professional Polish' aesthetic
    dynamicColor: Boolean = false, // Force consistent professional branding
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
