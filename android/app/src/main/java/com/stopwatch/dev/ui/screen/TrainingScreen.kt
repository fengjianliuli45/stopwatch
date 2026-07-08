package com.stopwatch.dev.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stopwatch.dev.data.WorkoutSession
import com.stopwatch.dev.ui.components.MetallicBackground
import com.stopwatch.dev.ui.components.PillButton
import com.stopwatch.dev.ui.theme.AccentRed
import com.stopwatch.dev.ui.theme.SurfaceGlass
import com.stopwatch.dev.ui.theme.TextPrimary
import com.stopwatch.dev.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun TrainingScreen(
    session: WorkoutSession,
    onTick: (Int) -> Unit,
    onCompleteSet: () -> Unit,
) {
    val exercise = session.currentExercise
    var seconds by remember { mutableIntStateOf(session.elapsedSeconds) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            seconds++
            onTick(seconds)
        }
    }

    val mins = seconds / 60
    val secs = seconds % 60
    val timeLabel = "%02d:%02d".format(mins, secs)

    Box(Modifier.fillMaxSize()) {
        MetallicBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceGlass),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🏋", fontSize = 48.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(exercise.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(exercise.subtitle, fontSize = 13.sp, color = TextSecondary)
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                "第 ${session.setIndex + 1} / ${exercise.sets} 组 · ${exercise.repsLabel}",
                fontSize = 13.sp,
                color = TextSecondary,
            )

            Spacer(Modifier.weight(1f))
            Text(
                timeLabel,
                fontSize = 72.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary,
                letterSpacing = (-2).sp,
            )
            Text("训练中", fontSize = 13.sp, color = AccentRed, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))

            PillButton("完成本组", onCompleteSet)
            Spacer(Modifier.height(16.dp))
        }
    }
}
