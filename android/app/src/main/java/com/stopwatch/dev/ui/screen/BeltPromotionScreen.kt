package com.stopwatch.dev.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stopwatch.dev.data.BeltDanmaku
import com.stopwatch.dev.data.BeltRank
import com.stopwatch.dev.data.BeltStats
import com.stopwatch.dev.data.UserProfile
import com.stopwatch.dev.ui.components.EmbossedStartButton
import com.stopwatch.dev.ui.components.MetallicBackground
import com.stopwatch.dev.ui.theme.SurfaceGlass
import com.stopwatch.dev.ui.theme.TextPrimary
import com.stopwatch.dev.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private enum class PromoPhase {
    Danmaku1, CardCommunity, Danmaku2, CardPersonal, Collapse, Sweat, Repaint, Reveal,
}

@Composable
fun BeltPromotionScreen(
    fromBelt: BeltRank,
    toBelt: BeltRank,
    stats: BeltStats,
    profile: UserProfile?,
    onFinished: () -> Unit,
) {
    var phase by remember { mutableIntStateOf(PromoPhase.Danmaku1.ordinal) }
    val currentPhase = PromoPhase.entries[phase]
    val danmaku = remember { BeltDanmaku.messages(stats, profile) }
    val danmakuOffsets = remember(danmaku) {
        danmaku.mapIndexed { index, _ ->
            DanmakuItem(
                text = danmaku[index],
                yFraction = 0.12f + (index % 5) * 0.14f,
                speedMs = 2800 + (index % 3) * 400,
                startDelayMs = index * 180,
            )
        }
    }
    val overlayAlpha = remember { Animatable(1f) }
    val collapseScale = remember { Animatable(1f) }
    val sweatDrop = remember { Animatable(0f) }
    val repaintProgress = remember { Animatable(0f) }
    val revealAlpha = remember { Animatable(0f) }

    LaunchedEffect(currentPhase) {
        when (currentPhase) {
            PromoPhase.Danmaku1 -> delay(2000)
            PromoPhase.CardCommunity -> delay(2000)
            PromoPhase.Danmaku2 -> delay(2000)
            PromoPhase.CardPersonal -> delay(2000)
            PromoPhase.Collapse -> {
                collapseScale.animateTo(0.15f, tween(700, easing = FastOutSlowInEasing))
                overlayAlpha.animateTo(0f, tween(500))
            }
            PromoPhase.Sweat -> {
                sweatDrop.snapTo(0f)
                sweatDrop.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
            }
            PromoPhase.Repaint -> {
                repaintProgress.snapTo(0f)
                repaintProgress.animateTo(1f, tween(2000, easing = FastOutSlowInEasing))
            }
            PromoPhase.Reveal -> {
                revealAlpha.animateTo(1f, tween(900))
                delay(1200)
                onFinished()
                return@LaunchedEffect
            }
        }
        if (phase < PromoPhase.Reveal.ordinal) {
            phase++
        }
    }

    val centerColor = lerp(fromBelt.buttonCenter, toBelt.buttonCenter, repaintProgress.value)
    val edgeColor = lerp(fromBelt.buttonEdge, toBelt.buttonEdge, repaintProgress.value)
    val showOverlay = currentPhase.ordinal <= PromoPhase.Collapse.ordinal
    val showButton = currentPhase.ordinal >= PromoPhase.Sweat.ordinal
    val buttonGlow by animateFloatAsState(
        targetValue = if (currentPhase == PromoPhase.Reveal) 1f else 0.35f,
        animationSpec = tween(900),
        label = "glow",
    )

    Box(Modifier.fillMaxSize()) {
        MetallicBackground()
        if (showOverlay) {
            Box(
                Modifier
                    .fillMaxSize()
                    .scale(collapseScale.value)
                    .alpha(overlayAlpha.value),
            ) {
                DanmakuLayer(
                    items = danmakuOffsets,
                    visible = currentPhase.ordinal in listOf(
                        PromoPhase.Danmaku1.ordinal,
                        PromoPhase.Danmaku2.ordinal,
                    ),
                )
                when (currentPhase) {
                    PromoPhase.CardCommunity -> FallbackCard(
                        emoji = "👥",
                        title = "同道高赞",
                        body = "「${profile?.goal ?: "训练"}不是一日之功，今天你又赢了一次」",
                    )
                    PromoPhase.CardPersonal -> FallbackCard(
                        emoji = "⭐",
                        title = "你的高光",
                        body = "已完成 ${stats.completedWorkouts} 次训练 · 评估 ${stats.reassessmentCount} 次",
                    )
                    else -> Unit
                }
            }
        }

        if (showButton) {
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.weight(1f))
                if (currentPhase == PromoPhase.Sweat && sweatDrop.value < 1f) {
                    Text(
                        "💧",
                        fontSize = (28 + sweatDrop.value * 20).sp,
                        modifier = Modifier
                            .offset(y = (-120 + sweatDrop.value * 180).dp)
                            .alpha(1f - sweatDrop.value * 0.2f),
                    )
                }
                EmbossedStartButton(
                    belt = toBelt,
                    onClick = {},
                    centerOverride = centerColor,
                    edgeOverride = edgeColor,
                    enablePulse = currentPhase == PromoPhase.Reveal,
                    glowStrength = buttonGlow,
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    text = if (currentPhase == PromoPhase.Reveal) "晋升 ${toBelt.label}" else "升段中…",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.alpha(revealAlpha.value.coerceAtLeast(0.4f)),
                )
                Text(
                    text = "${fromBelt.label} → ${toBelt.label}",
                    fontSize = 14.sp,
                    color = TextSecondary,
                    modifier = Modifier.alpha(revealAlpha.value.coerceAtLeast(0.3f)),
                )
                Spacer(Modifier.weight(1f))
            }
        }

        TextButton(
            onClick = onFinished,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
        ) {
            Text("跳过", color = TextSecondary)
        }
    }
}

@Composable
private fun FallbackCard(emoji: String, title: String, body: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceGlass),
        ) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(emoji, fontSize = 40.sp)
                Spacer(Modifier.height(8.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                Text(body, fontSize = 15.sp, lineHeight = 22.sp, color = TextSecondary, textAlign = TextAlign.Center)
            }
        }
    }
}

private data class DanmakuItem(
    val text: String,
    val yFraction: Float,
    val speedMs: Int,
    val startDelayMs: Int,
)

@Composable
private fun DanmakuLayer(items: List<DanmakuItem>, visible: Boolean) {
    if (!visible) return
    Box(Modifier.fillMaxSize()) {
        items.forEach { item ->
            DanmakuLine(item)
        }
    }
}

@Composable
private fun DanmakuLine(item: DanmakuItem) {
    val progress = remember { Animatable(-0.2f) }
    LaunchedEffect(item.text) {
        delay(item.startDelayMs.toLong())
        while (true) {
            progress.snapTo(-0.2f)
            progress.animateTo(1.2f, tween(item.speedMs, easing = LinearEasing))
        }
    }
    Text(
        text = item.text,
        color = Color.White.copy(alpha = 0.92f),
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .offset(
                x = (progress.value * 360).dp,
                y = (item.yFraction * 420).dp,
            ),
        maxLines = 1,
    )
}
