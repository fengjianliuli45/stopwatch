package com.stopwatch.dev.data

import android.content.Context
import org.json.JSONObject

/** 按 Firebase uid 分桶的本地档案与训练计划；云端由 FirestoreUserRepository 同步。 */
class PlanStore(
    context: Context,
    userId: String? = null,
) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(prefsName(userId), Context.MODE_PRIVATE)

    init {
        if (!userId.isNullOrBlank()) {
            migrateLegacyIfNeeded(userId)
        }
    }

    fun hasPlan(): Boolean = prefs.contains(KEY_PLAN)

    fun lastModifiedMs(): Long = prefs.getLong(KEY_UPDATED_AT, 0L)

    fun loadBelt(): BeltRank =
        runCatching { BeltRank.valueOf(prefs.getString(KEY_BELT, BeltRank.WHITE.name)!!) }
            .getOrDefault(BeltRank.WHITE)

    fun save(profile: UserProfile, plan: TrainingPlan, belt: BeltRank = loadBelt()) {
        val now = System.currentTimeMillis()
        prefs.edit()
            .putString(KEY_PROFILE, profile.toJson().toString())
            .putString(KEY_PLAN, plan.toJson().toString())
            .putString(KEY_BELT, belt.name)
            .putLong(KEY_UPDATED_AT, now)
            .apply()
    }

    fun saveBelt(belt: BeltRank) {
        prefs.edit()
            .putString(KEY_BELT, belt.name)
            .putLong(KEY_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun loadBeltStats(): BeltStats = BeltStats(
        reassessmentCount = prefs.getInt(KEY_REASSESSMENTS, 0),
        completedWorkouts = prefs.getInt(KEY_WORKOUTS, 0),
        initialPlanGenerated = prefs.getBoolean(KEY_INITIAL_PLAN, false),
    )

    fun saveBeltStats(stats: BeltStats) {
        prefs.edit()
            .putInt(KEY_REASSESSMENTS, stats.reassessmentCount)
            .putInt(KEY_WORKOUTS, stats.completedWorkouts)
            .putBoolean(KEY_INITIAL_PLAN, stats.initialPlanGenerated)
            .putLong(KEY_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun saveAll(profile: UserProfile, plan: TrainingPlan, belt: BeltRank, stats: BeltStats) {
        val now = System.currentTimeMillis()
        prefs.edit()
            .putString(KEY_PROFILE, profile.toJson().toString())
            .putString(KEY_PLAN, plan.toJson().toString())
            .putString(KEY_BELT, belt.name)
            .putInt(KEY_REASSESSMENTS, stats.reassessmentCount)
            .putInt(KEY_WORKOUTS, stats.completedWorkouts)
            .putBoolean(KEY_INITIAL_PLAN, stats.initialPlanGenerated)
            .putLong(KEY_UPDATED_AT, now)
            .apply()
    }

    fun loadProfile(): UserProfile? =
        prefs.getString(KEY_PROFILE, null)?.let { runCatching { parseUserProfile(JSONObject(it)) }.getOrNull() }

    fun loadPlan(): TrainingPlan? =
        prefs.getString(KEY_PLAN, null)?.let { runCatching { parseTrainingPlan(JSONObject(it)) }.getOrNull() }

    fun clear() {
        prefs.edit()
            .remove(KEY_PROFILE)
            .remove(KEY_PLAN)
            .remove(KEY_BELT)
            .remove(KEY_UPDATED_AT)
            .apply()
    }

    private fun migrateLegacyIfNeeded(userId: String) {
        if (hasPlan()) return
        val legacy = appContext.getSharedPreferences(PREFS_LEGACY, Context.MODE_PRIVATE)
        val profileJson = legacy.getString(KEY_PROFILE, null) ?: return
        val planJson = legacy.getString(KEY_PLAN, null) ?: return
        prefs.edit()
            .putString(KEY_PROFILE, profileJson)
            .putString(KEY_PLAN, planJson)
            .putLong(KEY_UPDATED_AT, System.currentTimeMillis())
            .apply()
        legacy.edit().remove(KEY_PROFILE).remove(KEY_PLAN).apply()
    }

    private companion object {
        const val PREFS_LEGACY = "stopwatch_plan_store"
        const val KEY_PROFILE = "profile"
        const val KEY_PLAN = "plan"
        const val KEY_BELT = "belt"
        const val KEY_UPDATED_AT = "updated_at"
        const val KEY_REASSESSMENTS = "reassessments"
        const val KEY_WORKOUTS = "completed_workouts"
        const val KEY_INITIAL_PLAN = "initial_plan_generated"

        fun prefsName(userId: String?): String =
            if (userId.isNullOrBlank()) PREFS_LEGACY else "stopwatch_plan_$userId"
    }
}
