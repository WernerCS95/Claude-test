package com.tasktimer.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Aqua = primary (bars, progress, ticks). Amber = action (add, timers, warnings). Red = late.
private val LightColors = lightColorScheme(
    primary = Color(0xFF00838F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2EBF2),
    onPrimaryContainer = Color(0xFF002022),
    secondary = Color(0xFFFFB300),
    onSecondary = Color(0xFF2A1C00),
    secondaryContainer = Color(0xFFFFE8A3),
    onSecondaryContainer = Color(0xFF2A1C00),
    tertiary = Color(0xFFFF8F00),
    background = Color(0xFFF4FBFC),
    onBackground = Color(0xFF111D1F),
    surface = Color(0xFFF4FBFC),
    onSurface = Color(0xFF111D1F),
    surfaceVariant = Color(0xFFDCEFF1),
    onSurfaceVariant = Color(0xFF3F5457),
    surfaceContainerHigh = Color(0xFFE3F3F5),
    error = Color(0xFFD32F2F),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF4DD0E1),
    onPrimary = Color(0xFF00363A),
    primaryContainer = Color(0xFF004F54),
    onPrimaryContainer = Color(0xFFB2EBF2),
    secondary = Color(0xFFFFB300),
    onSecondary = Color(0xFF2A1C00),
    secondaryContainer = Color(0xFF5C4300),
    onSecondaryContainer = Color(0xFFFFE08A),
    tertiary = Color(0xFFFFCA28),
    background = Color(0xFF0B1416),
    onBackground = Color(0xFFE1F2F4),
    surface = Color(0xFF0B1416),
    onSurface = Color(0xFFE1F2F4),
    surfaceVariant = Color(0xFF1C2E31),
    onSurfaceVariant = Color(0xFFA9C4C7),
    surfaceContainerHigh = Color(0xFF16272A),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF410002),
    errorContainer = Color(0xFF4A1414),
    onErrorContainer = Color(0xFFFFDAD6),
)

@Composable
fun TaskTimerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
