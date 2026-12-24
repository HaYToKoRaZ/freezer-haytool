package com.haytool.freezer.updater

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class UpdateCheckResult(
    val success: Boolean,
    val hasUpdate: Boolean = false,
    val latestVersion: String = "",
    val releaseUrl: String = RELEASES_PAGE_URL,
    val errorMessage: String? = null
) {
    companion object {
        const val RELEASES_PAGE_URL = "https://github.com/HaYToKoRaZ/freezer-haytool/releases/latest"
    }
}

object UpdateChecker {

    private const val API_URL =
        "https://api.github.com/repos/HaYToKoRaZ/freezer-haytool/releases/latest"

    suspend fun checkLatest(currentVersion: String): UpdateCheckResult = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7000
                readTimeout = 7000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Freezer-HaYTooL-Android")
            }
            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                return@withContext UpdateCheckResult(
                    success = false,
                    errorMessage = "HTTP $code"
                )
            }
            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use {
                it.readText()
            }
            val json = JSONObject(body)
            val tag = json.optString("tag_name", "").trim()
            val htmlUrl = json.optString("html_url", UpdateCheckResult.RELEASES_PAGE_URL)
                .ifBlank { UpdateCheckResult.RELEASES_PAGE_URL }

            if (tag.isBlank()) {
                return@withContext UpdateCheckResult(
                    success = false,
                    errorMessage = "Empty release tag"
                )
            }

            val latestClean = tag.trimStart('v', 'V')
            val currentClean = currentVersion.trimStart('v', 'V')
            val newer = compareVersions(latestClean, currentClean) > 0

            UpdateCheckResult(
                success = true,
                hasUpdate = newer,
                latestVersion = latestClean,
                releaseUrl = htmlUrl
            )
        } catch (e: Exception) {
            UpdateCheckResult(
                success = false,
                errorMessage = e.message ?: "Network error"
            )
        } finally {
            conn?.disconnect()
        }
    }

    private fun compareVersions(a: String, b: String): Int {
        val pa = a.split(".").map { it.toIntOrNull() ?: 0 }
        val pb = b.split(".").map { it.toIntOrNull() ?: 0 }
        val max = maxOf(pa.size, pb.size)
        for (i in 0 until max) {
            val va = pa.getOrElse(i) { 0 }
            val vb = pb.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}
