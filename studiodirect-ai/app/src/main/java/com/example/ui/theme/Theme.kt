package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StudioDarkColorScheme = darkColorScheme(
    primary = StudioPrimaryAmber,
    onPrimary = Color(0xFF1E1B02),
    primaryContainer = Color(0xFF452D00),
    onPrimaryContainer = StudioPrimaryAmberLight,
    
    secondary = StudioAccentCyan,
    onSecondary = Color(0xFF001F29),
    secondaryContainer = Color(0xFF083344),
    onSecondaryContainer = StudioAccentCyanGlow,
    
    tertiary = StudioAccentPurple,
    onTertiary = Color(0xFF1C063C),
    tertiaryContainer = Color(0xFF3B1F6A),
    onTertiaryContainer = StudioAccentPurpleLight,
    
    background = StudioBackground,
    onBackground = StudioTextPrimary,
    
    surface = StudioSurface,
    onSurface = StudioTextPrimary,
    surfaceVariant = StudioSurfaceVariant,
    onSurfaceVariant = StudioTextSecondary,
    
    outline = StudioBorder,
    outlineVariant = StudioBorderLight,
    
    error = StudioDangerRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to professional studio dark
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudioDarkColorScheme,
        typography = Typography,
        content = content
    )
}

