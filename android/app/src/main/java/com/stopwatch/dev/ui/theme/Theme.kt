package com.stopwatch.dev.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StopwatchLightScheme = lightColorScheme(
    primary = AccentBlack,
    onPrimary = Color.White,
    secondary = AccentGreen,
    onSecondary = Color.White,
    background = MetallicLight,
    surface = SurfaceWhite,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = Color(0x1A000000),
    error = ErrorRed,
)

@Composable
fun StopwatchTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StopwatchLightScheme,
        typography = Typography,
        content = content,
    )
}
