package com.stopwatch.dev.data

import org.json.JSONArray
import org.json.JSONObject

internal fun UserProfile.toJson(): JSONObject = JSONObject().apply {
    put("gender", gender)
    put("age", age)
    put("heightCm", heightCm)
    put("weightKg", weightKg)
    if (bodyFatPercent != null) put("bodyFatPercent", bodyFatPercent)
    put("goal", goal)
    put("scene", scene)
}

internal fun parseUserProfile(o: JSONObject): UserProfile = UserProfile(
    gender = o.getString("gender"),
    age = o.getInt("age"),
    heightCm = o.getInt("heightCm"),
    weightKg = o.getInt("weightKg"),
    bodyFatPercent = if (o.has("bodyFatPercent") && !o.isNull("bodyFatPercent")) o.getInt("bodyFatPercent") else null,
    goal = o.getString("goal"),
    scene = o.getString("scene"),
)

internal fun TrainingPlan.toJson(): JSONObject = JSONObject().apply {
    put("title", title)
    put("subtitle", subtitle)
    put("estimatedMinutes", estimatedMinutes)
    put("estimatedKcal", estimatedKcal)
    put("source", source)
    put("exercises", JSONArray().apply { exercises.forEach { put(it.toJson()) } })
}

internal fun parseTrainingPlan(o: JSONObject): TrainingPlan {
    val arr = o.getJSONArray("exercises")
    val list = buildList {
        for (i in 0 until arr.length()) {
            add(parseExercise(arr.getJSONObject(i)))
        }
    }
    return TrainingPlan(
        title = o.getString("title"),
        subtitle = o.getString("subtitle"),
        estimatedMinutes = o.getInt("estimatedMinutes"),
        estimatedKcal = o.getInt("estimatedKcal"),
        exercises = list,
        source = o.optString("source", "local"),
    )
}

private fun Exercise.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("name", name)
    put("subtitle", subtitle)
    put("sets", sets)
    put("repsLabel", repsLabel)
    put("muscleGroups", JSONArray().apply { muscleGroups.forEach { put(it.name) } })
}

private fun parseExercise(o: JSONObject): Exercise {
    val groups = buildSet<MuscleGroup> {
        val arr = o.getJSONArray("muscleGroups")
        for (i in 0 until arr.length()) {
            add(MuscleGroup.valueOf(arr.getString(i)))
        }
    }
    return Exercise(
        id = o.getString("id"),
        name = o.getString("name"),
        subtitle = o.getString("subtitle"),
        muscleGroups = groups,
        sets = o.getInt("sets"),
        repsLabel = o.getString("repsLabel"),
    )
}
