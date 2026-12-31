package com.example.mp4videosplitter.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SplitterLightColors = lightColorScheme(
    primary = Color(0xFF4248C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5E7FF),
    onPrimaryContainer = Color(0xFF272D85),
    secondary = Color(0xFF00796F),
    background = Color(0xFFF5F6FC),
    onBackground = Color(0xFF171B37),
    surface = Color.White,
    surfaceVariant = Color(0xFFEEF0FA),
    onSurface = Color(0xFF171B37),
    onSurfaceVariant = Color(0xFF535B76),
    error = Color(0xFFBA1A1A)
)

private val SplitterDarkColors = darkColorScheme(
    primary = Color(0xFFBFC3FF),
    onPrimary = Color(0xFF171A67),
    primaryContainer = Color(0xFF30366D),
    onPrimaryContainer = Color(0xFFE4E6FF),
    secondary = Color(0xFF65DFCD),
    background = Color(0xFF101221),
    onBackground = Color(0xFFF1F2FF),
    surface = Color(0xFF1B1F33),
    surfaceVariant = Color(0xFF282D46),
    onSurface = Color(0xFFF1F2FF),
    onSurfaceVariant = Color(0xFFBCC2DB)
)

@Composable
fun MP4VideoSplitterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) SplitterDarkColors else SplitterLightColors,
        content = content
    )
}
