package com.stopwatch.dev

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.stopwatch.dev.auth.AuthException
import com.stopwatch.dev.auth.FirebaseAuthRepository
import com.stopwatch.dev.data.BeltRank
import com.stopwatch.dev.data.BeltRules
import com.stopwatch.dev.data.BeltStats
import com.stopwatch.dev.data.FirestoreUserRepository
import com.stopwatch.dev.data.PlanFactory
import com.stopwatch.dev.data.PlanRepository
import com.stopwatch.dev.data.PlanStore
import com.stopwatch.dev.data.TrainingPlan
import com.stopwatch.dev.data.UserDataSync
import com.stopwatch.dev.data.UserProfile
import com.stopwatch.dev.data.WorkoutSession
import com.stopwatch.dev.ui.screen.BeltPromotionScreen
import com.stopwatch.dev.ui.screen.DoneScreen
import com.stopwatch.dev.ui.screen.GeneratingPlanScreen
import com.stopwatch.dev.ui.screen.LoginScreen
import com.stopwatch.dev.ui.screen.MainScreen
import com.stopwatch.dev.ui.screen.OnboardingScreen
import com.stopwatch.dev.ui.screen.PlanScreen
import com.stopwatch.dev.ui.screen.RestScreen
import com.stopwatch.dev.ui.screen.TrainingScreen
import com.stopwatch.dev.ui.theme.StopwatchTheme
import kotlinx.coroutines.launch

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

private enum class Screen {
    Login, Onboard, Generating, BeltPromo, Main, Plan, Training, Rest, Done, Diet,
}

@Composable
private fun StopwatchApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authRepo = remember { FirebaseAuthRepository() }

    var authUser by remember { mutableStateOf<FirebaseUser?>(authRepo.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { authUser = it.currentUser }
        FirebaseAuth.getInstance().addAuthStateListener(listener)
        onDispose { FirebaseAuth.getInstance().removeAuthStateListener(listener) }
    }

    val uid = authUser?.uid
    val planStore = remember(uid) { PlanStore(context.applicationContext, uid) }
    val userSync = remember(uid) {
        uid?.let { UserDataSync(planStore, FirestoreUserRepository(it)) }
    }

    var screen by rememberSaveable { mutableStateOf(Screen.Login.name) }
    var belt by rememberSaveable { mutableStateOf(BeltRank.WHITE.name) }
    var beltStats by remember { mutableStateOf(BeltStats()) }
    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var plan by remember { mutableStateOf<TrainingPlan?>(null) }
    var session by remember { mutableStateOf<WorkoutSession?>(null) }
    var generatingKey by remember { mutableStateOf(0) }
    var isReassessment by remember { mutableStateOf(false) }
    var promoFrom by remember { mutableStateOf<BeltRank?>(null) }
    var promoTo by remember { mutableStateOf<BeltRank?>(null) }
    var authLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var authInfo by remember { mutableStateOf<String?>(null) }

    val currentScreen = Screen.valueOf(screen)
    val currentBelt = BeltRank.valueOf(belt)

    fun go(to: Screen) { screen = to.name }

    fun applySnapshot(p: UserProfile?, t: TrainingPlan?, b: BeltRank, stats: BeltStats) {
        profile = p
        plan = t
        belt = b.name
        beltStats = stats
    }

    suspend fun persistAll(p: UserProfile, t: TrainingPlan, b: BeltRank, stats: BeltStats) {
        beltStats = stats
        belt = b.name
        userSync?.push(p, t, b, stats) ?: planStore.saveAll(p, t, b, stats)
    }

    fun persistPlan(updated: TrainingPlan) {
        plan = updated
        val p = profile ?: return
        planStore.saveAll(p, updated, currentBelt, beltStats)
        scope.launch { userSync?.push(p, updated, currentBelt, beltStats) }
    }

    fun navigateAfterProgress(fromBelt: BeltRank, stats: BeltStats, nextBelt: BeltRank) {
        beltStats = stats
        val promotion = BeltRules.promotion(fromBelt, stats)
        if (promotion != null) {
            promoFrom = fromBelt
            promoTo = promotion
            belt = promotion.name
            scope.launch {
                val p = profile
                val t = plan
                if (p != null && t != null) {
                    persistAll(p, t, promotion, stats)
                } else {
                    planStore.saveBelt(promotion)
                    planStore.saveBeltStats(stats)
                    userSync?.pushBelt(promotion, stats)
                }
            }
            go(Screen.BeltPromo)
        } else {
            belt = nextBelt.name
            go(Screen.Main)
        }
    }

    suspend fun routeAfterAuth() {
        authError = null
        authInfo = null
        val snapshot = if (userSync != null) {
            authLoading = true
            try {
                userSync.loadBestAvailable()
            } finally {
                authLoading = false
            }
        } else {
            com.stopwatch.dev.data.UserSnapshot(
                profile = planStore.loadProfile(),
                plan = planStore.loadPlan(),
                belt = planStore.loadBelt(),
                stats = planStore.loadBeltStats(),
                updatedAtMs = planStore.lastModifiedMs(),
            )
        }
        beltStats = snapshot.stats
        belt = snapshot.belt.name
        if (snapshot.profile != null && snapshot.plan != null) {
            applySnapshot(snapshot.profile, snapshot.plan, snapshot.belt, snapshot.stats)
            go(Screen.Main)
        } else {
            applySnapshot(null, null, snapshot.belt, snapshot.stats)
            go(Screen.Onboard)
        }
    }

    fun signOut() {
        authRepo.signOut()
        profile = null
        plan = null
        session = null
        beltStats = BeltStats()
        promoFrom = null
        promoTo = null
        authError = null
        authInfo = null
        go(Screen.Login)
    }

    LaunchedEffect(uid) {
        if (uid == null) {
            profile = null
            plan = null
            session = null
            if (currentScreen != Screen.Login) {
                go(Screen.Login)
            }
        } else if (currentScreen == Screen.Login && authUser != null) {
            routeAfterAuth()
        }
    }

    when (currentScreen) {
        Screen.Login -> LoginScreen(
            isLoading = authLoading,
            errorMessage = authError,
            infoMessage = authInfo,
            onSubmit = { email, password, isLogin ->
                authError = null
                authInfo = null
                authLoading = true
                scope.launch {
                    val result = if (isLogin) {
                        authRepo.signIn(email, password)
                    } else {
                        authRepo.signUp(email, password)
                    }
                    result.onSuccess { routeAfterAuth() }
                        .onFailure {
                            authLoading = false
                            authError = (it as? AuthException)?.message ?: it.message
                        }
                }
            },
            onForgotPassword = { email ->
                authError = null
                authInfo = null
                authLoading = true
                scope.launch {
                    authRepo.sendPasswordReset(email)
                        .onSuccess { authInfo = "重置邮件已发送，请查收邮箱" }
                        .onFailure { authError = (it as? AuthException)?.message ?: it.message }
                    authLoading = false
                }
            },
        )

        Screen.Onboard -> {
            if (uid == null) {
                go(Screen.Login)
                return
            }
            OnboardingScreen { p ->
                profile = p
                generatingKey++
                go(Screen.Generating)
            }
        }

        Screen.Generating -> {
            val p = profile
            if (p == null) {
                go(Screen.Onboard)
                return
            }
            LaunchedEffect(p, generatingKey, isReassessment) {
                val fromBelt = currentBelt
                val result = PlanRepository.generate(p)
                val finalPlan = result.plan.recalculateEstimates()
                plan = finalPlan
                val updatedStats = if (isReassessment) {
                    beltStats.afterReassessment()
                } else {
                    beltStats.afterInitialPlan()
                }
                isReassessment = false
                val targetBelt = BeltRules.beltFor(updatedStats)
                persistAll(p, finalPlan, targetBelt, updatedStats)
                navigateAfterProgress(fromBelt, updatedStats, targetBelt)
            }
            GeneratingPlanScreen()
        }

        Screen.BeltPromo -> {
            val from = promoFrom ?: currentBelt
            val to = promoTo ?: currentBelt
            BeltPromotionScreen(
                fromBelt = from,
                toBelt = to,
                stats = beltStats,
                profile = profile,
                onFinished = { go(Screen.Main) },
            )
        }

        Screen.Main -> {
            if (uid == null) {
                go(Screen.Login)
                return
            }
            MainScreen(
                belt = currentBelt,
                planTitle = plan?.title,
                planSubtitle = plan?.let {
                    "${it.totalSets} 组 · 约 ${it.estimatedMinutes} 分钟"
                },
                onStart = { go(Screen.Plan) },
                onRegeneratePlan = {
                    isReassessment = true
                    if (profile != null) {
                        generatingKey++
                        go(Screen.Onboard)
                    } else {
                        go(Screen.Onboard)
                    }
                },
                onSignOut = { signOut() },
            )
        }

        Screen.Plan -> {
            val p = plan ?: return
            PlanScreen(
                plan = p,
                onBack = { go(Screen.Main) },
                onStart = {
                    session = WorkoutSession(plan = p)
                    go(Screen.Training)
                },
                onPlanChange = { persistPlan(it) },
            )
        }

        Screen.Training -> {
            val s = session ?: return
            TrainingScreen(
                session = s,
                onTick = { elapsed -> session = s.copy(elapsedSeconds = elapsed) },
                onCompleteSet = {
                    val (next, finished) = s.completeCurrentSet()
                    session = next
                    if (finished) go(Screen.Done) else go(Screen.Rest)
                },
            )
        }

        Screen.Rest -> {
            val s = session ?: return
            val msg = PlanFactory.encouragements[s.completedSets % PlanFactory.encouragements.size]
            RestScreen(
                encouragement = msg,
                nextLabel = s.peekNextLabel(),
                onFinished = { go(Screen.Training) },
                onSkip = { go(Screen.Training) },
            )
        }

        Screen.Done -> {
            val s = session ?: return
            DoneScreen(
                session = s,
                aiComment = buildAiComment(profile, s),
                onUnlockDiet = { go(Screen.Diet) },
                onHome = {
                    val fromBelt = currentBelt
                    val updatedStats = beltStats.afterWorkoutComplete()
                    val targetBelt = BeltRules.beltFor(updatedStats)
                    session = null
                    scope.launch {
                        val p = profile
                        val t = plan
                        if (p != null && t != null) {
                            persistAll(p, t, targetBelt, updatedStats)
                        } else {
                            beltStats = updatedStats
                            planStore.saveBeltStats(updatedStats)
                            planStore.saveBelt(targetBelt)
                        }
                        navigateAfterProgress(fromBelt, updatedStats, targetBelt)
                    }
                },
            )
        }

        Screen.Diet -> DietCameraScreen(onBack = { go(Screen.Main) })
    }
}

private fun buildAiComment(profile: UserProfile?, session: WorkoutSession): String {
    val goal = profile?.goal ?: "训练"
    return "今天完成了 ${session.completedSets} 组${goal}训练，节奏稳定。下次可以尝试把组间休息缩短 10 秒，逐步提升强度。"
}
