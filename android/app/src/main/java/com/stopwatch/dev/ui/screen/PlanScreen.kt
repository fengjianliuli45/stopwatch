package com.stopwatch.dev.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stopwatch.dev.data.MuscleGroup
import com.stopwatch.dev.data.TrainingPlan
import com.stopwatch.dev.ui.components.BodyMuscleCard
import com.stopwatch.dev.ui.components.MetallicBackground
import com.stopwatch.dev.ui.components.PillButton
import com.stopwatch.dev.ui.components.RingOverview
import com.stopwatch.dev.ui.theme.AccentBlack
import com.stopwatch.dev.ui.theme.AccentRed
import com.stopwatch.dev.ui.theme.SurfaceGlass
import com.stopwatch.dev.ui.theme.TextPrimary
import com.stopwatch.dev.ui.theme.TextSecondary

@Composable
fun PlanScreen(
    plan: TrainingPlan,
    onBack: () -> Unit,
    onStart: () -> Unit,
    onPlanChange: (TrainingPlan) -> Unit = {},
) {
    var selectedMuscle by remember { mutableStateOf<MuscleGroup?>(null) }
    var editMode by remember { mutableStateOf(false) }

    fun applyPlan(updated: TrainingPlan) {
        onPlanChange(updated.recalculateEstimates())
    }

    Box(Modifier.fillMaxSize()) {
        MetallicBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.Close, contentDescription = "返回", tint = TextPrimary)
                }
                OutlinedButton(onClick = { editMode = !editMode }) {
                    Text(if (editMode) "完成调整" else "调整计划", fontSize = 12.sp)
                }
            }

            RingOverview(
                minutes = plan.estimatedMinutes,
                totalSets = plan.totalSets,
                kcal = plan.estimatedKcal,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )

            Spacer(Modifier.height(16.dp))
            Text(plan.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.align(Alignment.CenterHorizontally))
            Text(
                if (plan.source == "deepseek") "${plan.subtitle} · AI 定制"
                else "${plan.subtitle} · 本地模板",
                fontSize = 13.sp,
                color = TextSecondary,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            if (editMode) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "点击 ± 调整组数，× 可移除动作",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }

            Spacer(Modifier.height(20.dp))
            BodyMuscleCard(
                activeGroups = plan.muscleGroups,
                selected = selectedMuscle,
                onSelect = { selectedMuscle = if (selectedMuscle == it) null else it },
            )

            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("训练内容", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                Text("${plan.estimatedMinutes} 分钟 · ${plan.totalSets} 组", fontSize = 12.sp, color = TextSecondary)
            }
            Spacer(Modifier.height(12.dp))

            plan.exercises.forEachIndexed { index, exercise ->
                val filtered = selectedMuscle == null || exercise.muscleGroups.contains(selectedMuscle)
                if (!filtered) return@forEachIndexed
                ExerciseRow(
                    index = index + 1,
                    name = exercise.name,
                    subtitle = exercise.subtitle,
                    reps = exercise.repsLabel,
                    sets = exercise.sets,
                    active = index == 0,
                    editMode = editMode,
                    canRemove = plan.exercises.size > 1,
                    onAdjustSets = { delta ->
                        val next = exercise.sets + delta
                        if (next in 1..6) {
                            val list = plan.exercises.toMutableList()
                            list[index] = exercise.copy(sets = next)
                            applyPlan(plan.copy(exercises = list))
                        }
                    },
                    onRemove = {
                        if (plan.exercises.size > 1) {
                            applyPlan(plan.copy(exercises = plan.exercises.filterIndexed { i, _ -> i != index }))
                        }
                    },
                )
                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(24.dp))
            PillButton("确认开始 ▶", onStart, green = !editMode)
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun ExerciseRow(
    index: Int,
    name: String,
    subtitle: String,
    reps: String,
    sets: Int,
    active: Boolean,
    editMode: Boolean,
    canRemove: Boolean,
    onAdjustSets: (Int) -> Unit,
    onRemove: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceGlass),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (active) AccentBlack else SurfaceGlass),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "$index",
                    color = if (active) androidx.compose.ui.graphics.Color.White else TextSecondary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(Modifier.padding(start = 14.dp).weight(1f)) {
                Text(name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = TextPrimary)
                Text(subtitle, fontSize = 12.sp, color = TextSecondary)
                if (editMode) {
                    Text("$sets 组", fontSize = 12.sp, color = AccentBlack, fontWeight = FontWeight.Medium)
                }
            }
            if (editMode) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onAdjustSets(-1) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Remove, contentDescription = "减组", tint = TextPrimary)
                    }
                    IconButton(onClick = { onAdjustSets(1) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Add, contentDescription = "加组", tint = TextPrimary)
                    }
                    if (canRemove) {
                        IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "移除", tint = AccentRed)
                        }
                    }
                }
            } else {
                Text(reps, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
        }
    }
}
