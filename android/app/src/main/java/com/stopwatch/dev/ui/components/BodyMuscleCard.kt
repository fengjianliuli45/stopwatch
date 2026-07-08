package com.stopwatch.dev.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stopwatch.dev.R
import com.stopwatch.dev.data.MuscleGroup
import com.stopwatch.dev.ui.theme.AccentRed
import com.stopwatch.dev.ui.theme.SurfaceGlass
import com.stopwatch.dev.ui.theme.TextPrimary
import com.stopwatch.dev.ui.theme.TextSecondary
import androidx.compose.foundation.Image

@Composable
fun BodyMuscleCard(
    activeGroups: Set<MuscleGroup>,
    selected: MuscleGroup?,
    onSelect: (MuscleGroup) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceGlass)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.body_model),
                contentDescription = "肌肉图",
                modifier = Modifier.height(190.dp),
                contentScale = ContentScale.Fit,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            activeGroups.forEach { group ->
                val isSelected = selected == group
                Text(
                    text = group.label,
                    modifier = Modifier
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) AccentRed.copy(alpha = 0.12f) else SurfaceGlass)
                        .clickable { onSelect(group) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) AccentRed else TextSecondary,
                )
            }
        }
        if (selected != null) {
            Text(
                text = "已选：${selected.label}",
                fontSize = 11.sp,
                color = TextPrimary,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}
