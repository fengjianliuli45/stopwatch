package com.stopwatch.dev.data

object PlanFactory {

    val encouragements = listOf(
        Encouragement("同道 · 小明", "加油！每一滴汗都算数 💪"),
        Encouragement("同道 · 阿杰", "第三组了，你比昨天更强"),
        Encouragement("同道 · 琳达", "休息也是训练的一部分，别急"),
        Encouragement("同道 · 大刘", "坚持 21 天，习惯就会找你"),
    )

    fun buildPlan(profile: UserProfile): TrainingPlan {
        val title = when (profile.goal) {
            "减脂" -> "全身燃脂训练"
            "增肌" -> "力量增肌训练"
            "塑形" -> "全身强化训练"
            else -> "保持健康训练"
        }
        val subtitle = when (profile.goal) {
            "减脂" -> "中等强度 · 有氧耐力"
            "增肌" -> "中高强度 · 力量突破"
            else -> "中等强度 · 力量耐力"
        }
        val exercises = when (profile.scene) {
            "户外/街头" -> streetExercises(profile.goal)
            "健身房" -> gymExercises(profile.goal)
            else -> homeExercises(profile.goal)
        }
        val minutes = exercises.sumOf { it.sets } * 2 + exercises.size
        return TrainingPlan(
            title = title,
            subtitle = subtitle,
            estimatedMinutes = minutes.coerceIn(20, 45),
            estimatedKcal = (minutes * 7.5).toInt(),
            exercises = exercises,
        )
    }

    private fun homeExercises(goal: String): List<Exercise> = listOf(
        Exercise("sq", "深蹲", "下肢力量", setOf(MuscleGroup.LEGS, MuscleGroup.CORE), 3, "×20"),
        Exercise("pu", "俯卧撑", "胸肌 & 核心", setOf(MuscleGroup.CHEST, MuscleGroup.CORE), 3, "×15"),
        Exercise("pl", "平板支撑", "核心稳定性", setOf(MuscleGroup.CORE), 3, "30s"),
        Exercise("lu", "弓步蹲", "下肢力量", setOf(MuscleGroup.LEGS), 3, "×12 每侧"),
        Exercise("jk", "高抬腿", "全身燃脂", setOf(MuscleGroup.LEGS, MuscleGroup.CORE), 3, "×15"),
        Exercise("cr", "卷腹", "腹肌群", setOf(MuscleGroup.CORE), 3, "×20"),
    )

    private fun gymExercises(goal: String): List<Exercise> = listOf(
        Exercise("bp", "杠铃卧推", "胸部主导", setOf(MuscleGroup.CHEST, MuscleGroup.SHOULDER), 4, "×10"),
        Exercise("row", "坐姿划船", "背部厚度", setOf(MuscleGroup.BACK, MuscleGroup.ARMS), 3, "×12"),
        Exercise("ohp", "肩推", "肩部力量", setOf(MuscleGroup.SHOULDER), 3, "×12"),
        Exercise("dl", "罗马尼亚硬拉", "后链", setOf(MuscleGroup.LEGS, MuscleGroup.BACK), 3, "×10"),
        Exercise("cr2", "悬垂举腿", "核心", setOf(MuscleGroup.CORE), 3, "×12"),
    )

    private fun streetExercises(goal: String): List<Exercise> = listOf(
        Exercise("pull", "引体向上", "背部 & 手臂", setOf(MuscleGroup.BACK, MuscleGroup.ARMS), 3, "×8"),
        Exercise("dip", "双杠臂屈伸", "胸肩三头", setOf(MuscleGroup.CHEST, MuscleGroup.SHOULDER), 3, "×10"),
        Exercise("mus", "单杠举腿", "核心", setOf(MuscleGroup.CORE), 3, "×12"),
        Exercise("run", "间歇冲刺", "心肺", setOf(MuscleGroup.LEGS), 4, "30s"),
    )
}
