package com.stopwatch.dev.update

import com.stopwatch.dev.BuildConfig
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GenHubClient {
    private const val CHANNEL = "release"

    fun fetchLatest(): ApkLatestInfo {
        val url = URL("${BuildConfig.GEN_HUB_BASE_URL}/api/v1/apk/latest?channel=$CHANNEL")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 15_000
        }
        try {
            val code = conn.responseCode
            val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                .bufferedReader()
                .use { it.readText() }
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code: $body")
            }
            val json = JSONObject(body)
            return ApkLatestInfo(
                channel = json.getString("channel"),
                versionName = json.getString("version_name"),
                versionCode = json.getInt("version_code"),
                changelog = json.optString("changelog").takeIf { it.isNotBlank() },
                downloadUrl = json.getString("download_url"),
                expiresInSec = json.getInt("expires_in_sec"),
            )
        } finally {
            conn.disconnect()
        }
    }
}
