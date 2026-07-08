package com.stopwatch.dev.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import com.stopwatch.dev.ui.theme.MetallicDark
import com.stopwatch.dev.ui.theme.MetallicLight
import com.stopwatch.dev.ui.theme.MetallicMid

@Composable
fun MetallicBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(MetallicLight, MetallicMid, MetallicDark, MetallicLight),
                ),
            ),
    )
}

val MetallicBrush = Brush.linearGradient(
    colors = listOf(MetallicLight, MetallicMid, MetallicDark),
)
