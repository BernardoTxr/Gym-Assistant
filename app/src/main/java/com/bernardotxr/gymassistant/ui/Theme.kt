package com.bernardotxr.gymassistant.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Background = Color(0xFF121212)
val SurfaceColor = Color(0xFF202020)
val SurfaceRaised = Color(0xFF2A2A2A)
val Border = Color(0xFF3A3A3A)
val PrimaryText = Color(0xFFF5F5F5)
val SecondaryText = Color(0xFFBDBDBD)
val MutedText = Color(0xFF8F8F8F)

@Composable
fun GymTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(primary = PrimaryText, onPrimary = Background, secondary = SecondaryText,
            onSecondary = Background, background = Background, onBackground = PrimaryText,
            surface = SurfaceColor, onSurface = PrimaryText, surfaceVariant = SurfaceRaised, onSurfaceVariant = SecondaryText,
            outline = Border, error = Color(0xFFE0E0E0), onError = Background),
        content = content
    )
}
