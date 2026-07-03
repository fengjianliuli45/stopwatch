package com.stopwatch.dev.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StopwatchColorScheme = darkColorScheme(
    primary = PrimaryOrange,
    secondary = SecondaryRed,
    background = Background,
    surface = Color(0xFF1E2020),
    onPrimary = Color(0xFF4D2600),
    onBackground = OnSurface,
    onSurface = OnSurface,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Outline,
)

@Composable
fun StopwatchTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StopwatchColorScheme,
        typography = Typography,
        content = content,
    )
}
