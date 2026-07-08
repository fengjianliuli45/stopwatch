package com.stopwatch.dev.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stopwatch.dev.ui.components.MetallicBackground
import com.stopwatch.dev.ui.theme.AccentBlack
import com.stopwatch.dev.ui.theme.TextPrimary
import com.stopwatch.dev.ui.theme.TextSecondary

@Composable
fun GeneratingPlanScreen(
    message: String = "AI 正在制定训练计划…",
    hint: String = "根据你的身体数据和目标生成专属动作",
) {
    Box(Modifier.fillMaxSize()) {
        MetallicBackground()
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = AccentBlack,
                strokeWidth = 3.dp,
            )
            Spacer(Modifier.height(28.dp))
            Text(
                message,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                hint,
                fontSize = 14.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
            )
        }
    }
}
