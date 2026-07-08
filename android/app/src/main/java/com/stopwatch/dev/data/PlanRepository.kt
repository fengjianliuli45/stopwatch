package com.stopwatch.dev.data

import com.stopwatch.dev.ai.PlanAiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PlanRepository {

    suspend fun generate(profile: UserProfile): PlanResult = withContext(Dispatchers.IO) {
        try {
            val plan = PlanAiClient.fetchPlan(profile)
            PlanResult(plan = plan, usedFallback = false, error = null)
        } catch (e: Exception) {
            PlanResult(
                plan = PlanFactory.buildPlan(profile),
                usedFallback = true,
                error = e.message,
            )
        }
    }
}

data class PlanResult(
    val plan: TrainingPlan,
    val usedFallback: Boolean,
    val error: String?,
)
