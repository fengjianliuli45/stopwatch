package com.stopwatch.dev.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import org.json.JSONObject

data class UserSnapshot(
    val profile: UserProfile?,
    val plan: TrainingPlan?,
    val belt: BeltRank,
    val stats: BeltStats = BeltStats(),
    val updatedAtMs: Long,
)

class FirestoreUserRepository(
    private val uid: String,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    private val doc = db.collection(COLLECTION).document(uid)

    suspend fun fetch(): UserSnapshot? = runCatching {
        val snap = doc.get().await()
        if (!snap.exists()) return null
        val updatedAtMs = snap.getTimestamp(FIELD_UPDATED_AT)?.toDate()?.time ?: 0L
        val beltName = snap.getString(FIELD_BELT) ?: BeltRank.WHITE.name
        val belt = runCatching { BeltRank.valueOf(beltName) }.getOrDefault(BeltRank.WHITE)
        val profile = snap.getString(FIELD_PROFILE)?.let {
            runCatching { parseUserProfile(JSONObject(it)) }.getOrNull()
        }
        val plan = snap.getString(FIELD_PLAN)?.let {
            runCatching { parseTrainingPlan(JSONObject(it)) }.getOrNull()
        }
        val stats = BeltStats(
            reassessmentCount = snap.getLong(FIELD_REASSESSMENTS)?.toInt() ?: 0,
            completedWorkouts = snap.getLong(FIELD_WORKOUTS)?.toInt() ?: 0,
            initialPlanGenerated = snap.getBoolean(FIELD_INITIAL_PLAN) ?: false,
        )
        UserSnapshot(profile, plan, belt, stats, updatedAtMs)
    }.getOrNull()

    suspend fun save(snapshot: UserSnapshot): Result<Unit> = runCatching {
        val payload = buildMap {
            put(FIELD_BELT, snapshot.belt.name)
            put(FIELD_REASSESSMENTS, snapshot.stats.reassessmentCount)
            put(FIELD_WORKOUTS, snapshot.stats.completedWorkouts)
            put(FIELD_INITIAL_PLAN, snapshot.stats.initialPlanGenerated)
            put(FIELD_UPDATED_AT, com.google.firebase.firestore.FieldValue.serverTimestamp())
            snapshot.profile?.let { put(FIELD_PROFILE, it.toJson().toString()) }
            snapshot.plan?.let { put(FIELD_PLAN, it.toJson().toString()) }
        }
        doc.set(payload, SetOptions.merge()).await()
    }

    private companion object {
        const val COLLECTION = "stopwatch_users"
        const val FIELD_PROFILE = "profileJson"
        const val FIELD_PLAN = "planJson"
        const val FIELD_BELT = "belt"
        const val FIELD_REASSESSMENTS = "reassessmentCount"
        const val FIELD_WORKOUTS = "completedWorkouts"
        const val FIELD_INITIAL_PLAN = "initialPlanGenerated"
        const val FIELD_UPDATED_AT = "updatedAt"
    }
}

class UserDataSync(
    private val planStore: PlanStore,
    private val cloud: FirestoreUserRepository,
) {
    suspend fun loadBestAvailable(): UserSnapshot {
        val local = localSnapshot()
        val remote = cloud.fetch() ?: return local

        val winner = when {
            local.profile == null || local.plan == null -> remote
            remote.profile == null || remote.plan == null -> local
            remote.updatedAtMs > local.updatedAtMs -> remote
            local.updatedAtMs > remote.updatedAtMs -> local
            else -> local
        }

        if (winner.profile != null && winner.plan != null) {
            planStore.saveAll(winner.profile, winner.plan, winner.belt, winner.stats)
        }

        if (winner.updatedAtMs > remote.updatedAtMs && local.profile != null && local.plan != null) {
            cloud.save(local)
        }

        return winner
    }

    suspend fun push(profile: UserProfile, plan: TrainingPlan, belt: BeltRank, stats: BeltStats) {
        planStore.saveAll(profile, plan, belt, stats)
        cloud.save(localSnapshot())
    }

    suspend fun pushBelt(belt: BeltRank, stats: BeltStats = planStore.loadBeltStats()) {
        planStore.saveBelt(belt)
        planStore.saveBeltStats(stats)
        val profile = planStore.loadProfile()
        val plan = planStore.loadPlan()
        if (profile != null && plan != null) {
            cloud.save(localSnapshot())
        }
    }

    private fun localSnapshot(): UserSnapshot = UserSnapshot(
        profile = planStore.loadProfile(),
        plan = planStore.loadPlan(),
        belt = planStore.loadBelt(),
        stats = planStore.loadBeltStats(),
        updatedAtMs = planStore.lastModifiedMs(),
    )
}
