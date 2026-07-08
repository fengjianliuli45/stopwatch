package com.stopwatch.dev.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stopwatch.dev.data.UserProfile
import com.stopwatch.dev.ui.components.MetallicBackground
import com.stopwatch.dev.ui.theme.AccentBlack
import com.stopwatch.dev.ui.theme.AccentGreen
import com.stopwatch.dev.ui.theme.SurfaceGlass
import com.stopwatch.dev.ui.theme.TextPrimary
import com.stopwatch.dev.ui.theme.TextSecondary

private data class OnboardStep(
    val question: String,
    val options: List<String>? = null,
    val numeric: Boolean = false,
    val suffix: String = "",
)

@Composable
fun OnboardingScreen(onDone: (UserProfile) -> Unit) {
    val steps = remember {
        listOf(
            OnboardStep("你的性别？", listOf("男", "女")),
            OnboardStep("你的年龄？", numeric = true, suffix = "岁"),
            OnboardStep("你的身高？", numeric = true, suffix = "cm"),
            OnboardStep("你的体重？", numeric = true, suffix = "kg"),
            OnboardStep("体脂率（可选，不知道可填 0）", numeric = true, suffix = "%"),
            OnboardStep("你的训练目标？", listOf("减脂", "增肌", "塑形", "保持健康")),
            OnboardStep("你通常在哪儿训练？", listOf("居家", "健身房", "户外/街头")),
        )
    }
    val answers = remember { mutableStateOf(List(steps.size) { "" }) }
    var idx by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf("") }
    var numValue by remember { mutableStateOf("") }
    val step = steps[idx]

    Box(Modifier.fillMaxSize()) {
        MetallicBackground()
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            LinearProgressIndicator(
                progress = { (idx + 1f) / steps.size },
                modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                color = AccentGreen,
                trackColor = androidx.compose.ui.graphics.Color(0x14000000),
            )
            Spacer(Modifier.height(28.dp))
            Text("第 ${idx + 1} 步 · 共 ${steps.size} 步", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(step.question, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextPrimary, lineHeight = 34.sp)

            Spacer(Modifier.height(24.dp))
            if (step.options != null) {
                Column(Modifier.weight(1f)) {
                    step.options.forEach { opt ->
                        val picked = selected == opt
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clickable { selected = opt },
                            shape = RoundedCornerShape(16.dp),
                            border = if (picked) androidx.compose.foundation.BorderStroke(2.dp, AccentGreen) else null,
                            colors = CardDefaults.cardColors(
                                containerColor = if (picked) AccentGreen.copy(alpha = 0.08f) else SurfaceGlass,
                            ),
                        ) {
                            Text(
                                opt,
                                Modifier.padding(18.dp).fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp,
                                fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                color = if (picked) AccentGreen else TextPrimary,
                            )
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = numValue,
                    onValueChange = { numValue = it.filter { c -> c.isDigit() || c == '.' } },
                    modifier = Modifier.fillMaxWidth(),
                    suffix = { Text(step.suffix) },
                    textStyle = LocalTextStyle.current.copy(
                        textAlign = TextAlign.Center,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentBlack),
                )
            }

            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth()) {
                if (idx > 0) {
                    Button(
                        onClick = {
                            idx--
                            selected = answers.value[idx]
                            numValue = answers.value[idx]
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                    ) { Text("← 上一步") }
                    Spacer(Modifier.padding(6.dp))
                }
                Button(
                    onClick = {
                        val value = if (step.options != null) selected else numValue
                        if (value.isBlank()) return@Button
                        answers.value = answers.value.toMutableList().also { it[idx] = value }
                        if (idx < steps.size - 1) {
                            idx++
                            selected = answers.value[idx]
                            numValue = answers.value[idx]
                        } else {
                            val a = answers.value
                            onDone(
                                UserProfile(
                                    gender = a[0],
                                    age = a[1].toIntOrNull() ?: 25,
                                    heightCm = a[2].toIntOrNull() ?: 170,
                                    weightKg = a[3].toIntOrNull() ?: 65,
                                    bodyFatPercent = a[4].toIntOrNull()?.takeIf { it > 0 },
                                    goal = a[5],
                                    scene = a[6],
                                ),
                            )
                        }
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    enabled = selected.isNotEmpty() || numValue.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlack),
                ) { Text("下一步 →") }
            }
        }
    }
}
