package com.example.travelapp.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF265D48),
    primaryContainer = Color(0xFFC1EBD6),
    onPrimaryContainer = Color(0xFF0A3526),
    background = Color(0xFFF6F9F7),
    surface = Color(0xFFF6F9F7),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA3D2BA),
    onPrimary = Color(0xFF0A3728),
    primaryContainer = Color(0xFF214F3D),
    onPrimaryContainer = Color(0xFFC1EBD6),
    background = Color(0xFF111613),
    surface = Color(0xFF111613),
)

@Composable
fun TravelTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
