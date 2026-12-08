package com.quietframe.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CameraColors = darkColorScheme(
    primary = Color(0xFFE7E9ED),
    onPrimary = Color(0xFF17191D),
    secondary = Color(0xFFB7C7DA),
    background = Color(0xFF101114),
    surface = Color(0xFF191B20),
    surfaceVariant = Color(0xFF292C32),
    onSurface = Color(0xFFF2F2F4),
    onSurfaceVariant = Color(0xFFC3C5CB),
)

@Composable
fun QuietFrameTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CameraColors, content = content)
}
