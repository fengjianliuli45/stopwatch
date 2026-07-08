package com.stopwatch.dev.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stopwatch.dev.data.BeltRank
import com.stopwatch.dev.ui.theme.TextPrimary

@Composable
fun EmbossedStartButton(
    belt: BeltRank,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    centerOverride: Color? = null,
    edgeOverride: Color? = null,
    enablePulse: Boolean = true,
    glowStrength: Float = 0f,
) {
    val center = centerOverride ?: belt.buttonCenter
    val edge = edgeOverride ?: belt.buttonEdge
    val displayBelt = if (centerOverride != null || edgeOverride != null) belt else belt
    val pulseTransition = rememberInfiniteTransition(label = "pulse")
    val animatedPulse by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse),
        label = "pulseScale",
    )
    val pulse = if (enablePulse) animatedPulse else 1f
    val textColor = when {
        displayBelt == BeltRank.DARK_GOLD -> Color.White
        centerOverride != null && toBeltUsesLightText(displayBelt) -> Color.White
        else -> TextPrimary
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (glowStrength > 0f) {
            Box(
                modifier = Modifier
                    .size((320 * pulse).dp)
                    .alpha(glowStrength.coerceIn(0f, 1f))
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(edge.copy(alpha = 0.55f), Color.Transparent),
                        ),
                    ),
            )
        }
        Box(
            modifier = Modifier
                .size((300 * pulse).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
        )

        Box(
            modifier = Modifier
                .size(260.dp)
                .shadow(
                    elevation = 24.dp,
                    shape = CircleShape,
                    ambientColor = Color(0x33000000),
                    spotColor = Color(0x66FFFFFF),
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(center, edge, edge.copy(alpha = 0.85f)),
                    ),
                )
                .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
                            radius = 180f,
                        ),
                    ),
            )
            Text(
                text = "开始",
                fontSize = 48.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                letterSpacing = (-1).sp,
            )
        }
    }
}

private fun toBeltUsesLightText(belt: BeltRank): Boolean = belt == BeltRank.DARK_GOLD
