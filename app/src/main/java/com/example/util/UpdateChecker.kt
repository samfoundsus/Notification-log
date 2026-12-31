package com.example.util

import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

sealed class UpdateCheckResult {
    data object UpToDate : UpdateCheckResult()
    data class UpdateAvailable(
        val latestVersion: String,
        val downloadUrl: String
    ) : UpdateCheckResult()
    data object Failed : UpdateCheckResult()
}

object UpdateChecker {
    private const val TIMEOUT_MS = 10_000
    const val AUTO_CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L

    suspend fun checkForUpdate(
        githubRepo: String,
        currentVersion: String
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val repo = githubRepo.trim()
        if (repo.isEmpty() || !repo.contains("/")) {
            return@withContext UpdateCheckResult.Failed
        }

        var connection: HttpURLConnection? = null
        try {
            val url = URL("https://api.github.com/repos/$repo/releases/latest")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "NotificationLog-Android")
            }

            if (connection.responseCode !in 200..299) {
                return@withContext UpdateCheckResult.Failed
            }

            val body = BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use {
                it.readText()
            }
            parseReleaseJson(body, currentVersion)
        } catch (_: Exception) {
            UpdateCheckResult.Failed
        } finally {
            connection?.disconnect()
        }
    }

    internal fun parseReleaseJson(
        jsonBody: String,
        currentVersion: String
    ): UpdateCheckResult {
        return try {
            val root = JSONObject(jsonBody)
            val rawTag = root.optString("tag_name", "").trim()
            val latestVersion = rawTag.removePrefix("v").removePrefix("V").trim()
            if (parseSemVer(latestVersion) == null) {
                return UpdateCheckResult.Failed
            }

            if (!isNewerVersion(latestVersion = latestVersion, currentVersion = currentVersion)) {
                return UpdateCheckResult.UpToDate
            }

            val assets = root.optJSONArray("assets")
            var apkUrl: String? = null
            if (assets != null) {
                for (index in 0 until assets.length()) {
                    val asset = assets.optJSONObject(index) ?: continue
                    val name = asset.optString("name", "")
                    val downloadUrl = asset.optString("browser_download_url", "").trim()
                    if (name.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotEmpty()) {
                        apkUrl = downloadUrl
                        break
                    }
                }
            }

            if (apkUrl.isNullOrEmpty()) {
                UpdateCheckResult.Failed
            } else {
                UpdateCheckResult.UpdateAvailable(
                    latestVersion = latestVersion,
                    downloadUrl = apkUrl
                )
            }
        } catch (_: Exception) {
            UpdateCheckResult.Failed
        }
    }

    internal fun isNewerVersion(
        latestVersion: String,
        currentVersion: String
    ): Boolean {
        val latest = parseSemVer(latestVersion) ?: return false
        val current = parseSemVer(currentVersion) ?: return true
        for (i in 0..2) {
            if (latest[i] != current[i]) {
                return latest[i] > current[i]
            }
        }
        return false
    }

    internal fun parseSemVer(raw: String): IntArray? {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        val core = cleaned.substringBefore('-').substringBefore('+')
        val parts = core.split(".")
        if (parts.size != 3) return null
        val major = parts[0].toIntOrNull() ?: return null
        val minor = parts[1].toIntOrNull() ?: return null
        val patch = parts[2].toIntOrNull() ?: return null
        if (major < 0 || minor < 0 || patch < 0) return null
        return intArrayOf(major, minor, patch)
    }
}
