package com.stopwatch.dev.data

import androidx.compose.ui.graphics.Color

enum class BeltRank(val label: String, val buttonCenter: Color, val buttonEdge: Color) {
    WHITE("白带", Color(0xFFF5F5F5), Color(0xFFE4E7EB)),
    YELLOW("黄带", Color(0xFFFFF3D6), Color(0xFFE8C547)),
    GREEN("绿带", Color(0xFFE8F5E9), Color(0xFF66BB6A)),
    BLUE("蓝带", Color(0xFFE3F2FD), Color(0xFF42A5F5)),
    RED("红带", Color(0xFFFFEBEE), Color(0xFFE53935)),
    GOLD("金带", Color(0xFFFFF8E1), Color(0xFFFFB300)),
    DARK_GOLD("暗金", Color(0xFF3D3428), Color(0xFFB8860B)),
}

enum class MuscleGroup(val label: String) {
    CHEST("胸部"),
    SHOULDER("肩部"),
    CORE("核心"),
    LEGS("腿部"),
    BACK("背部"),
    ARMS("手臂"),
}

data class UserProfile(
    val gender: String,
    val age: Int,
    val heightCm: Int,
    val weightKg: Int,
    val bodyFatPercent: Int?,
    val goal: String,
    val scene: String,
)

data class Exercise(
    val id: String,
    val name: String,
    val subtitle: String,
    val muscleGroups: Set<MuscleGroup>,
    val sets: Int,
    val repsLabel: String,
)

data class TrainingPlan(
    val title: String,
    val subtitle: String,
    val estimatedMinutes: Int,
    val estimatedKcal: Int,
    val exercises: List<Exercise>,
    val source: String = "local",
) {
    val totalSets: Int get() = exercises.sumOf { it.sets }
    val muscleGroups: Set<MuscleGroup> get() = exercises.flatMap { it.muscleGroups }.toSet()

    fun recalculateEstimates(): TrainingPlan {
        if (exercises.isEmpty()) return this
        val minutes = (exercises.sumOf { it.sets } * 2 + exercises.size).coerceIn(15, 60)
        return copy(
            estimatedMinutes = minutes,
            estimatedKcal = (minutes * 7.5).toInt(),
        )
    }
}

data class WorkoutSession(
    val plan: TrainingPlan,
    var exerciseIndex: Int = 0,
    var setIndex: Int = 0,
    var elapsedSeconds: Int = 0,
    var completedSets: Int = 0,
) {
    val currentExercise: Exercise get() = plan.exercises[exerciseIndex]

    fun completeCurrentSet(): Pair<WorkoutSession, Boolean> {
        val nextCompleted = completedSets + 1
        if (nextCompleted >= plan.totalSets) {
            return copy(completedSets = nextCompleted) to true
        }
        val advanced = if (setIndex < currentExercise.sets - 1) {
            copy(completedSets = nextCompleted, setIndex = setIndex + 1)
        } else {
            copy(completedSets = nextCompleted, exerciseIndex = exerciseIndex + 1, setIndex = 0)
        }
        return advanced to false
    }

    fun peekNextLabel(): String {
        if (setIndex < currentExercise.sets - 1) {
            return "${currentExercise.name} · 第 ${setIndex + 2} 组"
        }
        if (exerciseIndex < plan.exercises.size - 1) {
            return plan.exercises[exerciseIndex + 1].name
        }
        return "最后一组"
    }
}

data class Encouragement(
    val author: String,
    val message: String,
)
