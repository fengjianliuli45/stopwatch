package com.stopwatch.dev.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stopwatch.dev.ui.theme.RingInner
import com.stopwatch.dev.ui.theme.RingMid
import com.stopwatch.dev.ui.theme.RingOuter
import com.stopwatch.dev.ui.theme.TextPrimary
import com.stopwatch.dev.ui.theme.TextSecondary

@Composable
fun RingOverview(
    minutes: Int,
    totalSets: Int,
    kcal: Int,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.size(200.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = 10.dp.toPx()
            val inset = stroke / 2
            drawArc(
                color = RingOuter,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = RingMid,
                startAngle = -90f,
                sweepAngle = 280f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(inset + 14.dp.toPx(), inset + 14.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(size.width - stroke - 28.dp.toPx(), size.height - stroke - 28.dp.toPx()),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = RingInner,
                startAngle = -90f,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(inset + 28.dp.toPx(), inset + 28.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(size.width - stroke - 56.dp.toPx(), size.height - stroke - 56.dp.toPx()),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$minutes",
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary,
            )
            Text("MIN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, letterSpacing = 2.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "$totalSets 组数 · $kcal 千卡",
                fontSize = 11.sp,
                color = TextSecondary,
            )
        }
    }
}
