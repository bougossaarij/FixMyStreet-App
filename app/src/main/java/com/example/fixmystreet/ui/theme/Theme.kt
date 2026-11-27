package com.example.fixmystreet.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = VioletPrimary,
    onPrimary = Color.White,
    primaryContainer = LavenderPale,
    onPrimaryContainer = VioletDark,
    secondary = BlueAccent,
    onSecondary = Color.White,
    secondaryContainer = Lavender,
    onSecondaryContainer = VioletDark,
    tertiary = StatusInProgress,
    onTertiary = Color.White,
    background = BackgroundOffWhite,
    onBackground = VioletDark,
    surface = BackgroundOffWhite,
    onSurface = VioletDark,
    surfaceVariant = LavenderPale,
    onSurfaceVariant = VioletDark.copy(alpha = 0.7f),
    surfaceContainerHighest = LavenderPale,
    outline = Lavender,
    outlineVariant = LavenderPale,
    error = StatusReported,
    onError = Color.White
)

@Composable
fun FixMyStreetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}