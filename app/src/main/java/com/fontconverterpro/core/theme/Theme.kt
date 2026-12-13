package com.fontconverterpro.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF7A5200),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDF9E),
    onPrimaryContainer = Color(0xFF261900),
    secondaryContainer = Color(0xFFF6E3B8),
    background = Color(0xFFFFFBF4),
    surface = Color(0xFFFFFBF4),
    surfaceContainerHighest = Color(0xFFF3EEE4),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFF4A900),
    onPrimary = Color(0xFF231700),
    primaryContainer = Color(0xFF4A3500),
    onPrimaryContainer = Color(0xFFFFDF9E),
    secondaryContainer = Color(0xFF4A3D1C),
    background = Color(0xFF0E0E10),
    surface = Color(0xFF0E0E10),
    surfaceContainerHighest = Color(0xFF1C1C20),
)

@Composable
fun FontConverterTheme(mode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val dark = mode.isDark(isSystemInDarkTheme())
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
}
