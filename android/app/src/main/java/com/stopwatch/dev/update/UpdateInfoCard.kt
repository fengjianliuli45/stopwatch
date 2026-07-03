package com.stopwatch.dev.update

import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.stopwatch.dev.ui.theme.OnSurfaceVariant
import com.stopwatch.dev.ui.theme.PrimaryOrange
import com.stopwatch.dev.ui.theme.SurfaceGlass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface UpdateUiState {
    data class Idle(
        val localVersionName: String,
        val localVersionCode: Int,
    ) : UpdateUiState

    data object Loading : UpdateUiState

    data class Ready(
        val localVersionName: String,
        val localVersionCode: Int,
        val latest: ApkLatestInfo,
        val hasUpdate: Boolean,
    ) : UpdateUiState

    data class Error(val message: String) : UpdateUiState
}

private data class LocalVersion(
    val name: String,
    val code: Int,
)

private fun readLocalVersion(context: android.content.Context): LocalVersion {
    val pkg = context.packageManager.getPackageInfo(
        context.packageName,
        PackageManager.GET_META_DATA,
    )
    return LocalVersion(
        name = pkg.versionName ?: "?",
        code = pkg.longVersionCode.toInt(),
    )
}

@Composable
fun UpdateInfoCard(
    modifier: Modifier = Modifier,
    autoCheckOnLaunch: Boolean = false,
    showCheckButton: Boolean = true,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val localVersion = remember { readLocalVersion(context) }
    var checkRequest by remember { mutableIntStateOf(if (autoCheckOnLaunch) 1 else 0) }
    var uiState by remember {
        mutableStateOf<UpdateUiState>(
            UpdateUiState.Idle(localVersion.name, localVersion.code),
        )
    }
    var downloading by remember { mutableStateOf(false) }
    var downloadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(checkRequest) {
        if (checkRequest == 0) return@LaunchedEffect
        uiState = UpdateUiState.Loading
        downloadError = null
        uiState = runCatching {
            withContext(Dispatchers.IO) { GenHubClient.fetchLatest() }
        }.fold(
            onSuccess = { latest ->
                val local = readLocalVersion(context)
                UpdateUiState.Ready(
                    localVersionName = local.name,
                    localVersionCode = local.code,
                    latest = latest,
                    hasUpdate = latest.versionCode > local.code,
                )
            },
            onFailure = { UpdateUiState.Error(it.message ?: "检查更新失败") },
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceGlass)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Text(
            text = "版本信息",
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceVariant,
        )

        when (val state = uiState) {
            is UpdateUiState.Idle -> {
                Text(
                    text = "当前 v${state.localVersionName} (${state.localVersionCode})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    text = "点击下方按钮检查云端新版本",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            UpdateUiState.Loading -> {
                Text(
                    text = "当前 v${localVersion.name} (${localVersion.code})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    text = "正在检查更新…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            is UpdateUiState.Error -> {
                Text(
                    text = "当前 v${localVersion.name} (${localVersion.code})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            is UpdateUiState.Ready -> {
                Text(
                    text = "当前 v${state.localVersionName} (${state.localVersionCode})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    text = "云端 v${state.latest.versionName} (${state.latest.versionCode})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrimaryOrange,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Text(
                    text = if (state.hasUpdate) "发现新版本" else "已是最新版本",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (state.hasUpdate) PrimaryOrange else OnSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
                state.latest.changelog?.let { changelog ->
                    Text(
                        text = changelog,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                if (state.hasUpdate) {
                    Button(
                        onClick = {
                            downloadError = null
                            downloading = true
                            scope.launch {
                                runCatching {
                                    withContext(Dispatchers.IO) {
                                        ApkInstaller.downloadAndInstall(
                                            context,
                                            state.latest.downloadUrl,
                                            state.latest.versionName,
                                        )
                                    }
                                }.onFailure {
                                    downloadError = it.message ?: "下载失败"
                                }
                                downloading = false
                            }
                        },
                        enabled = !downloading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    ) {
                        Text(if (downloading) "下载中…" else "下载更新")
                    }
                }
                downloadError?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }

        if (showCheckButton) {
            val checking = uiState is UpdateUiState.Loading
            OutlinedButton(
                onClick = { checkRequest++ },
                enabled = !checking && !downloading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryOrange),
            ) {
                Text(if (checking) "检查中…" else "检查更新")
            }
        }
    }
}
