package com.stopwatch.dev.update

data class ApkLatestInfo(
    val channel: String,
    val versionName: String,
    val versionCode: Int,
    val changelog: String?,
    val downloadUrl: String,
    val expiresInSec: Int,
)
