package com.stopwatch.dev.data

/** 段位进度统计（本地 + Firestore 同步）。 */
data class BeltStats(
    val reassessmentCount: Int = 0,
    val completedWorkouts: Int = 0,
    val initialPlanGenerated: Boolean = false,
) {
    fun afterInitialPlan(): BeltStats = copy(initialPlanGenerated = true)

    fun afterReassessment(): BeltStats = copy(
        reassessmentCount = reassessmentCount + 1,
        initialPlanGenerated = true,
    )

    fun afterWorkoutComplete(): BeltStats = copy(completedWorkouts = completedWorkouts + 1)
}

object BeltRules {
    fun beltFor(stats: BeltStats): BeltRank {
        val fromReassessment = when {
            stats.reassessmentCount >= 4 -> BeltRank.RED
            stats.reassessmentCount >= 3 -> BeltRank.BLUE
            stats.reassessmentCount >= 2 -> BeltRank.GREEN
            stats.reassessmentCount >= 1 -> BeltRank.YELLOW
            else -> BeltRank.WHITE
        }
        val fromWorkouts = when {
            stats.completedWorkouts >= 5 -> BeltRank.DARK_GOLD
            stats.completedWorkouts >= 1 -> BeltRank.GOLD
            else -> BeltRank.WHITE
        }
        return maxOf(fromReassessment, fromWorkouts)
    }

    fun promotion(from: BeltRank, stats: BeltStats): BeltRank? {
        val target = beltFor(stats)
        return if (target.ordinal > from.ordinal) target else null
    }
}

object BeltDanmaku {
    private val presets = listOf(
        "今天又是战胜沙发的一天 💪",
        "组间休息不是偷懒，是为下一组蓄力",
        "健身最大的对手是明天的自己",
        "你流的不是汗，是脂肪在哭泣",
        "撸铁不喊痛，喊痛不撸铁",
        "深蹲一时爽，一直深蹲一直爽",
        "坚持很难，但放弃更贵",
        "同道都在看着你，别停！",
    )

    fun messages(stats: BeltStats, profile: UserProfile?): List<String> {
        val goal = profile?.goal ?: "训练"
        val personalized = buildList {
            if (stats.completedWorkouts > 0) {
                add("已完成 ${stats.completedWorkouts} 次${goal}，太强了！")
            }
            if (stats.reassessmentCount > 0) {
                add("第 ${stats.reassessmentCount} 次重新评估，身体在进步")
            }
            add("从${BeltRules.beltFor(stats).label}出发，下一站更亮")
        }
        return (personalized + presets.shuffled().take(6)).distinct().take(8)
    }
}
