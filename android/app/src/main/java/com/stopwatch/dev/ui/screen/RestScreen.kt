package com.stopwatch.dev.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stopwatch.dev.data.Encouragement
import com.stopwatch.dev.ui.components.MetallicBackground
import com.stopwatch.dev.ui.theme.AccentBlack
import com.stopwatch.dev.ui.theme.EncourageOrange
import com.stopwatch.dev.ui.theme.ErrorRed
import com.stopwatch.dev.ui.theme.SurfaceGlass
import com.stopwatch.dev.ui.theme.TextPrimary
import com.stopwatch.dev.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private enum class RestPhase { Encourage, Countdown }

@Composable
fun RestScreen(
    encouragement: Encouragement,
    nextLabel: String,
    onFinished: () -> Unit,
    onSkip: () -> Unit,
) {
    var phase by remember { mutableStateOf(RestPhase.Encourage) }
    var countdown by remember { mutableIntStateOf(45) }

    LaunchedEffect(phase) {
        if (phase == RestPhase.Countdown) {
            while (countdown > 0) {
                delay(1000)
                countdown--
            }
            onFinished()
        }
    }

    Box(Modifier.fillMaxSize()) {
        MetallicBackground()
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f)),
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        ) {
            if (phase == RestPhase.Encourage) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceGlass),
                    elevation = CardDefaults.cardElevation(12.dp),
                ) {
                    Column(
                        Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .background(EncourageOrange.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("💪", fontSize = 40.sp)
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            encouragement.message,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            color = TextPrimary,
                            lineHeight = 30.sp,
                        )
                        Text("— ${encouragement.author}", fontSize = 14.sp, color = TextSecondary, modifier = Modifier.padding(top = 8.dp))

                        Spacer(Modifier.height(24.dp))
                        Row(Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { phase = RestPhase.Countdown },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed.copy(alpha = 0.12f), contentColor = ErrorRed),
                            ) {
                                Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(" 点赞", fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.padding(6.dp))
                            Button(
                                onClick = { phase = RestPhase.Countdown },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceGlass, contentColor = TextPrimary),
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(" 关注")
                            }
                        }

                        Spacer(Modifier.height(20.dp))
                        Text("也拍一张鼓励下一个人？", fontSize = 13.sp, color = TextSecondary)
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(AccentBlack),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = "自拍", tint = Color.White)
                        }
                    }
                }
                TextButton(onClick = { phase = RestPhase.Countdown }, modifier = Modifier.padding(top = 16.dp)) {
                    Text("跳过", color = Color.White.copy(alpha = 0.85f))
                }
            } else {
                Text("组间休息", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
                Spacer(Modifier.height(16.dp))
                Text(
                    "%02d".format(countdown),
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                )
                Spacer(Modifier.height(12.dp))
                Text("下一组：$nextLabel", fontSize = 16.sp, color = Color.White.copy(alpha = 0.9f))
                TextButton(onClick = onSkip, modifier = Modifier.padding(top = 24.dp)) {
                    Text("跳过休息", color = Color.White)
                }
            }
        }
    }
}
