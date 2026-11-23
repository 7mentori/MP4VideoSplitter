package com.example.mp4videosplitter.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SplitterLightColors = lightColorScheme(
    primary = Color(0xFF315DA8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6FF),
    onPrimaryContainer = Color(0xFF102F62),
    secondary = Color(0xFF56616F),
    background = Color(0xFFF6F7FB),
    surface = Color.White,
    surfaceVariant = Color(0xFFECEFF5),
    onSurface = Color(0xFF1A1C20),
    onSurfaceVariant = Color(0xFF454A54),
    error = Color(0xFFBA1A1A)
)

@Composable
fun MP4VideoSplitterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SplitterLightColors,
        content = content
    )
}
