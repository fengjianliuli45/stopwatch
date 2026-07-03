package com.stopwatch.dev

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stopwatch.dev.ui.theme.Background
import com.stopwatch.dev.ui.theme.OnSurfaceVariant
import com.stopwatch.dev.ui.theme.PrimaryOrange
import com.stopwatch.dev.ui.theme.SecondaryRed
import com.stopwatch.dev.ui.theme.StopwatchTheme
import com.stopwatch.dev.ui.theme.SurfaceGlass
import com.stopwatch.dev.update.UpdateInfoCard
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StopwatchTheme {
                StopwatchApp()
            }
        }
    }
}

private data class Exercise(val name: String, val sets: String)

private val todayPlan = listOf(
    Exercise("卷腹", "3 × 15"),
    Exercise("俯卧撑", "3 × 12"),
    Exercise("深蹲", "3 × 20"),
    Exercise("平板支撑", "3 × 45秒"),
)

private enum class AppTab {
    Train,
    Diet,
    Profile,
}

@Composable
fun StopwatchApp() {
    var running by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    var workoutDone by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(AppTab.Train) }

    LaunchedEffect(running) {
        while (running) {
            delay(1000)
            elapsedSeconds++
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Background,
        bottomBar = {
            BottomBar(
                locked = !workoutDone,
                selectedTab = selectedTab,
                onDietClick = {
                    if (workoutDone) {
                        selectedTab = AppTab.Diet
                    }
                },
                onProfileClick = {
                    if (workoutDone) {
                        selectedTab = AppTab.Profile
                    }
                },
            )
        },
    ) { innerPadding ->
        when (selectedTab) {
            AppTab.Train -> TrainScreen(
                modifier = Modifier.padding(innerPadding),
                running = running,
                elapsedSeconds = elapsedSeconds,
                workoutDone = workoutDone,
                onToggleWorkout = {
                    if (running) {
                        running = false
                        workoutDone = true
                    } else {
                        elapsedSeconds = 0L
                        running = true
                        workoutDone = false
                    }
                },
            )

            AppTab.Diet -> DietCameraScreen(
                modifier = Modifier.padding(innerPadding),
                onBack = { selectedTab = AppTab.Train },
            )

            AppTab.Profile -> ProfileScreen(
                modifier = Modifier.padding(innerPadding),
                onBack = { selectedTab = AppTab.Train },
            )
        }
    }
}

@Composable
private fun TrainScreen(
    modifier: Modifier = Modifier,
    running: Boolean,
    elapsedSeconds: Long,
    workoutDone: Boolean,
    onToggleWorkout: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "TODAY",
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceVariant,
        )
        Text(
            text = "今日训练 · 核心",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp),
        )

        TimerRing(
            elapsedSeconds = elapsedSeconds,
            running = running,
        )

        Spacer(modifier = Modifier.height(28.dp))

        WorkoutCard(exercises = todayPlan)

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onToggleWorkout,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(100.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = ButtonDefaults.ContentPadding,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(PrimaryOrange, SecondaryRed),
                        ),
                        shape = RoundedCornerShape(100.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = when {
                        running -> "结束训练"
                        workoutDone -> "再来一组"
                        else -> "开始训练"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    ),
                )
            }
        }
    }
}

@Composable
private fun ProfileScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "返回训练",
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Column(modifier = Modifier.padding(start = 4.dp)) {
                Text(
                    text = "我的",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "账号与 App 设置",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }

        UpdateInfoCard(
            modifier = Modifier.padding(top = 24.dp),
            autoCheckOnLaunch = false,
            showCheckButton = true,
        )
    }
}

@Composable
private fun TimerRing(elapsedSeconds: Long, running: Boolean) {
    val minutes = elapsedSeconds / 60
    val seconds = elapsedSeconds % 60
    val timeText = "%02d:%02d".format(minutes, seconds)

    Box(
        modifier = Modifier
            .size(220.dp)
            .clip(CircleShape)
            .background(SurfaceGlass)
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = if (running) "训练中" else "准备就绪",
                style = MaterialTheme.typography.labelSmall,
                color = PrimaryOrange,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun WorkoutCard(exercises: List<Exercise>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceGlass)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "训练计划",
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceVariant,
        )
        exercises.forEach { exercise ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = exercise.sets,
                    style = MaterialTheme.typography.bodyLarge,
                    color = PrimaryOrange,
                )
            }
        }
    }
}

@Composable
private fun BottomBar(
    locked: Boolean,
    selectedTab: AppTab,
    onDietClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BottomIcon(
            icon = Icons.Default.CameraAlt,
            label = "饮食",
            locked = locked,
            selected = selectedTab == AppTab.Diet,
            onClick = onDietClick,
        )
        BottomIcon(
            icon = Icons.Default.Person,
            label = "我的",
            locked = locked,
            selected = selectedTab == AppTab.Profile,
            onClick = onProfileClick,
        )
    }
}

@Composable
private fun BottomIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    locked: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tint = when {
        locked -> OnSurfaceVariant.copy(alpha = 0.4f)
        selected -> PrimaryOrange
        else -> OnSurfaceVariant
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(enabled = !locked) { onClick() },
    ) {
        Icon(
            imageVector = if (locked) Icons.Default.Lock else icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = if (locked) "练完解锁" else label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}
