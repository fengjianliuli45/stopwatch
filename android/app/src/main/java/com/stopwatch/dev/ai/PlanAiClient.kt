package com.stopwatch.dev.ai

import com.stopwatch.dev.BuildConfig
import com.stopwatch.dev.data.Exercise
import com.stopwatch.dev.data.MuscleGroup
import com.stopwatch.dev.data.TrainingPlan
import com.stopwatch.dev.data.UserProfile
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object PlanAiClient {

    fun fetchPlan(profile: UserProfile): TrainingPlan {
        val url = URL("${BuildConfig.GEN_HUB_BASE_URL}/api/v1/stopwatch/plan")
        val body = JSONObject().apply {
            put("gender", profile.gender)
            put("age", profile.age)
            put("height_cm", profile.heightCm)
            put("weight_kg", profile.weightKg)
            if (profile.bodyFatPercent != null) put("body_fat_percent", profile.bodyFatPercent)
            put("goal", profile.goal)
            put("scene", profile.scene)
        }
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 90_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }
        try {
            conn.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(body.toString()) }
            val code = conn.responseCode
            val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
                .bufferedReader()
                .use { it.readText() }
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code: $text")
            }
            return parsePlan(JSONObject(text))
        } finally {
            conn.disconnect()
        }
    }

    private fun parsePlan(json: JSONObject): TrainingPlan {
        val exercisesJson = json.getJSONArray("exercises")
        val exercises = (0 until exercisesJson.length()).map { i ->
            parseExercise(exercisesJson.getJSONObject(i))
        }
        if (exercises.isEmpty()) throw IllegalStateException("empty exercises")
        return TrainingPlan(
            title = json.getString("title"),
            subtitle = json.getString("subtitle"),
            estimatedMinutes = json.getInt("estimated_minutes"),
            estimatedKcal = json.getInt("estimated_kcal"),
            exercises = exercises,
            source = json.optString("source", "deepseek"),
        )
    }

    private fun parseExercise(obj: JSONObject): Exercise {
        val groups = obj.getJSONArray("muscle_groups")
        val muscles = (0 until groups.length()).mapNotNull { i ->
            parseMuscleGroup(groups.getString(i))
        }.toSet().ifEmpty { setOf(MuscleGroup.CORE) }
        return Exercise(
            id = obj.getString("id"),
            name = obj.getString("name"),
            subtitle = obj.optString("subtitle", ""),
            muscleGroups = muscles,
            sets = obj.getInt("sets").coerceIn(1, 10),
            repsLabel = obj.getString("reps_label"),
        )
    }

    private fun parseMuscleGroup(raw: String): MuscleGroup? = when (raw.uppercase()) {
        "CHEST", "胸部" -> MuscleGroup.CHEST
        "SHOULDER", "肩部" -> MuscleGroup.SHOULDER
        "CORE", "核心" -> MuscleGroup.CORE
        "LEGS", "腿部" -> MuscleGroup.LEGS
        "BACK", "背部" -> MuscleGroup.BACK
        "ARMS", "手臂" -> MuscleGroup.ARMS
        else -> null
    }
}
