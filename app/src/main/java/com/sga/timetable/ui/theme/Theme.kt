package com.sga.timetable.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GreenPrimary = Color(0xFF1B5E20)
private val GreenDark = Color(0xFF003300)
private val GoldAccent = Color(0xFFFFC107)
private val CreamBackground = Color(0xFFF5F5F0)

private val LightColors = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = GreenDark,
    secondary = GoldAccent,
    onSecondary = GreenDark,
    background = CreamBackground,
    surface = Color.White,
    error = Color(0xFFB00020)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = GreenDark,
    primaryContainer = GreenPrimary,
    secondary = GoldAccent,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E)
)

@Composable
fun SGATimetableTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
