package com.stopwatch.dev.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) {
    val currentUser: FirebaseUser? get() = auth.currentUser

    suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
    }.map { }.mapAuthError()

    suspend fun signUp(email: String, password: String): Result<Unit> = runCatching {
        auth.createUserWithEmailAndPassword(email.trim(), password).await()
    }.map { }.mapAuthError()

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email.trim()).await()
    }.map { }.mapAuthError()

    fun signOut() {
        auth.signOut()
    }
}

private fun Result<Unit>.mapAuthError(): Result<Unit> = fold(
    onSuccess = { Result.success(Unit) },
    onFailure = { Result.failure(AuthException(it.toAuthMessage())) },
)

class AuthException(message: String) : Exception(message)

private fun Throwable.toAuthMessage(): String {
    val code = (this as? FirebaseAuthException)?.errorCode
    return when (code) {
        "ERROR_INVALID_EMAIL" -> "邮箱格式不正确"
        "ERROR_USER_NOT_FOUND" -> "该邮箱尚未注册"
        "ERROR_WRONG_PASSWORD" -> "密码错误"
        "ERROR_EMAIL_ALREADY_IN_USE" -> "该邮箱已被注册"
        "ERROR_WEAK_PASSWORD" -> "密码至少 6 位"
        "ERROR_INVALID_CREDENTIAL" -> "邮箱或密码错误"
        "ERROR_TOO_MANY_REQUESTS" -> "尝试次数过多，请稍后再试"
        "ERROR_NETWORK_REQUEST_FAILED" -> "网络异常，请检查连接"
        else -> localizedMessage?.takeIf { it.isNotBlank() } ?: "登录失败，请重试"
    }
}
