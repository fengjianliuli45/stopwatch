package com.stopwatch.dev.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stopwatch.dev.data.WorkoutSession
import com.stopwatch.dev.ui.components.MetallicBackground
import com.stopwatch.dev.ui.components.PillButton
import com.stopwatch.dev.ui.theme.AccentGreen
import com.stopwatch.dev.ui.theme.SurfaceGlass
import com.stopwatch.dev.ui.theme.TextPrimary
import com.stopwatch.dev.ui.theme.TextSecondary

@Composable
fun DoneScreen(
    session: WorkoutSession,
    aiComment: String,
    onUnlockDiet: () -> Unit,
    onHome: () -> Unit,
) {
    val mins = session.elapsedSeconds / 60
    val secs = session.elapsedSeconds % 60

    Box(Modifier.fillMaxSize()) {
        MetallicBackground()
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(48.dp))
            Text("🎉", fontSize = 64.sp)
            Text("训练完成！", fontSize = 28.sp, fontWeight = FontWeight.Black, color = TextPrimary)
            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceGlass),
            ) {
                Column(Modifier.padding(20.dp)) {
                    StatLine("总用时", "%d 分 %02d 秒".format(mins, secs))
                    StatLine("完成组数", "${session.completedSets} 组")
                    StatLine("消耗估算", "${session.plan.estimatedKcal} 千卡")
                }
            }

            Spacer(Modifier.height(20.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AccentGreen.copy(alpha = 0.08f)),
            ) {
                Text(
                    aiComment,
                    modifier = Modifier.padding(16.dp),
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Start,
                )
            }

            Spacer(Modifier.weight(1f))
            PillButton("🥗 解锁饮食", onUnlockDiet, green = true)
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) {
                Text("返回主屏")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    androidx.compose.foundation.layout.Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
    ) {
        Text(label, color = TextSecondary, fontSize = 14.sp)
        Text(value, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
    }
}
