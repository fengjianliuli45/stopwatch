package com.stopwatch.dev.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stopwatch.dev.data.BeltRank
import com.stopwatch.dev.ui.components.EmbossedStartButton
import com.stopwatch.dev.ui.components.MetallicBackground
import com.stopwatch.dev.ui.theme.TextPrimary
import com.stopwatch.dev.ui.theme.TextSecondary
import com.stopwatch.dev.update.UpdateInfoCard

@Composable
fun MainScreen(
    belt: BeltRank,
    planTitle: String?,
    planSubtitle: String?,
    onStart: () -> Unit,
    onRegeneratePlan: () -> Unit,
    onSignOut: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        MetallicBackground()
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            UpdateInfoCard(autoCheckOnLaunch = true, showCheckButton = true)
            Spacer(Modifier.weight(1f))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmbossedStartButton(belt = belt, onClick = onStart)
            }
            if (!planTitle.isNullOrBlank()) {
                Spacer(Modifier.height(20.dp))
                Text(
                    planTitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                if (!planSubtitle.isNullOrBlank()) {
                    Text(
                        planSubtitle,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = onRegeneratePlan,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text("重新生成 AI 计划", fontSize = 13.sp, color = TextSecondary)
            }
            TextButton(
                onClick = onSignOut,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text("退出登录", fontSize = 13.sp, color = TextSecondary)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
