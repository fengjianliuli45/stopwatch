package com.stopwatch.dev.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stopwatch.dev.ui.components.MetallicBackground
import com.stopwatch.dev.ui.theme.AccentBlack
import com.stopwatch.dev.ui.theme.SurfaceGlass
import com.stopwatch.dev.ui.theme.TextPrimary
import com.stopwatch.dev.ui.theme.TextSecondary

@Composable
fun LoginScreen(
    isLoading: Boolean,
    errorMessage: String?,
    infoMessage: String?,
    onSubmit: (email: String, password: String, isLogin: Boolean) -> Unit,
    onForgotPassword: (email: String) -> Unit,
) {
    var isLogin by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    Box(Modifier.fillMaxSize()) {
        MetallicBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(0.15f))
            Text("⏱", fontSize = 44.sp)
            Spacer(Modifier.height(8.dp))
            Text("Stopwatch", fontSize = 32.sp, fontWeight = FontWeight.Black, color = TextPrimary)
            Text("打开即练 · AI 健身教练", fontSize = 14.sp, color = TextSecondary)
            Spacer(Modifier.height(36.dp))

            Card(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceGlass),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            ) {
                Column(Modifier.padding(24.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        AuthTab("登录", isLogin) {
                            isLogin = true
                            localError = null
                        }
                        AuthTab("注册", !isLogin) {
                            isLogin = false
                            localError = null
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    AuthField(email, { email = it }, "邮箱", KeyboardType.Email)
                    Spacer(Modifier.height(14.dp))
                    AuthField(password, { password = it }, "密码", KeyboardType.Password, secret = true)
                    if (!isLogin) {
                        Spacer(Modifier.height(14.dp))
                        AuthField(confirm, { confirm = it }, "确认密码", KeyboardType.Password, secret = true)
                    }
                    val displayError = localError ?: errorMessage
                    if (!displayError.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            displayError,
                            color = Color(0xFFB42318),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (!infoMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            infoMessage,
                            color = Color(0xFF027A48),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = {
                            localError = validate(email, password, confirm, isLogin)
                            if (localError == null) {
                                onSubmit(email.trim(), password, isLogin)
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlack),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.height(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                if (isLogin) "登录" else "注册",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    if (isLogin) {
                        TextButton(
                            onClick = {
                                localError = validateEmail(email)
                                if (localError == null) onForgotPassword(email.trim())
                            },
                            enabled = !isLoading,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        ) {
                            Text("忘记密码？", fontSize = 13.sp, color = TextSecondary)
                        }
                    }
                }
            }
            Spacer(Modifier.weight(1f))
        }
    }
}

private fun validate(email: String, password: String, confirm: String, isLogin: Boolean): String? {
    validateEmail(email)?.let { return it }
    if (password.length < 6) return "密码至少 6 位"
    if (!isLogin && password != confirm) return "两次密码不一致"
    return null
}

private fun validateEmail(email: String): String? {
    val trimmed = email.trim()
    if (trimmed.isBlank()) return "请输入邮箱"
    if (!trimmed.contains('@')) return "邮箱格式不正确"
    return null
}

@Composable
private fun RowScope.AuthTab(text: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) Color.White.copy(alpha = 0.55f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) TextPrimary else TextSecondary,
        )
    }
}

@Composable
private fun AuthField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    keyboard: KeyboardType,
    secret: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AccentBlack,
            unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f),
        ),
    )
}
