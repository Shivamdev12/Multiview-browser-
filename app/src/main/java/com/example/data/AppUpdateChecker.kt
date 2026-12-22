package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ReleaseInfo(
    val tagName: String,
    val versionCode: Int,
    val releaseNotes: String,
    val apkDownloadUrl: String?,
    val htmlUrl: String,
)

sealed class UpdateCheckOutcome {
    data object NotConfigured : UpdateCheckOutcome()
    data class UpdateAvailable(val release: ReleaseInfo) : UpdateCheckOutcome()
    data class UpToDate(val latestTag: String) : UpdateCheckOutcome()
    data object RepoPrivateOrMissing : UpdateCheckOutcome()
    data class NetworkError(val reason: String) : UpdateCheckOutcome()
}

class AppUpdateChecker(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build(),
) {
    private val repoSlugRegex = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")

    fun isValidRepoSlug(repo: String): Boolean = repoSlugRegex.matches(repo.trim())

    suspend fun checkLatestRelease(
        repoSlug: String,
        currentVersionCode: Int,
    ): UpdateCheckOutcome = withContext(Dispatchers.IO) {
        val cleanedRepo = repoSlug.trim().removePrefix("https://github.com/").trim('/')
        if (cleanedRepo.isEmpty()) {
            return@withContext UpdateCheckOutcome.NotConfigured
        }
        if (!isValidRepoSlug(cleanedRepo)) {
            return@withContext UpdateCheckOutcome.RepoPrivateOrMissing
        }

        val apiUrl = "https://api.github.com/repos/$cleanedRepo/releases/latest"
        val request = Request.Builder()
            .url(apiUrl)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "StreamGrid-Android")
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                when (response.code) {
                    401, 403, 404 -> return@withContext UpdateCheckOutcome.RepoPrivateOrMissing
                    !in 200..299 -> return@withContext UpdateCheckOutcome.NetworkError("HTTP ${response.code}")
                }
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val tag = json.optString("tag_name").trim()
                val htmlUrl = json.optString("html_url").trim()
                val notes = json.optString("body").trim()
                val assets = json.optJSONArray("assets")

                var apkUrl: String? = null
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name")
                        val url = asset.optString("browser_download_url")
                        if (name.endsWith(".apk", ignoreCase = true) && isTrustedGitHubUrl(url)) {
                            apkUrl = url
                            break
                        }
                    }
                }

                val parsedCode = parseBuildCodeFromTag(tag)
                val safeHtmlUrl = htmlUrl.takeIf { isTrustedGitHubUrl(it) }
                    ?: "https://github.com/$cleanedRepo/releases/latest"

                if (parsedCode > currentVersionCode) {
                    UpdateCheckOutcome.UpdateAvailable(
                        ReleaseInfo(
                            tagName = tag.ifEmpty { "v1.0.$parsedCode" },
                            versionCode = parsedCode,
                            releaseNotes = notes,
                            apkDownloadUrl = apkUrl,
                            htmlUrl = safeHtmlUrl,
                        ),
                    )
                } else {
                    UpdateCheckOutcome.UpToDate(latestTag = tag.ifEmpty { "v1.0.$currentVersionCode" })
                }
            }
        }.getOrElse { error ->
            UpdateCheckOutcome.NetworkError(error.localizedMessage ?: "Network error")
        }
    }

    companion object {
        // Parses run number from tags like "v1.0.7" -> 7
        fun parseBuildCodeFromTag(tag: String): Int {
            val cleaned = tag.trim().removePrefix("v").removePrefix("V")
            val lastSegment = cleaned.substringAfterLast('.')
            return lastSegment.toIntOrNull() ?: 0
        }

        fun isTrustedGitHubUrl(rawUrl: String): Boolean {
            return rawUrl.startsWith("https://github.com/") ||
                rawUrl.startsWith("https://objects.githubusercontent.com/")
        }
    }
}
