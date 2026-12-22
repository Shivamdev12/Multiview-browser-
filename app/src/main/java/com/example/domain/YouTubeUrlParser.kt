package com.example.domain

import java.net.URI

/**
 * Extracts a canonical 11-character YouTube video ID from common YouTube URL formats
 * or a raw video ID string.
 */
object YouTubeUrlParser {

    private val videoIdRegex = Regex("^[A-Za-z0-9_-]{11}$")
    private val pathPrefixes = listOf("/embed/", "/shorts/", "/live/", "/v/", "/e/")
    private val supportedHosts = setOf(
        "youtube.com",
        "www.youtube.com",
        "m.youtube.com",
        "music.youtube.com",
        "youtu.be",
        "www.youtu.be",
        "youtube-nocookie.com",
        "www.youtube-nocookie.com",
    )

    fun extractVideoId(rawInput: String): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null

        // Allow direct 11-character video IDs
        if (videoIdRegex.matches(trimmed)) {
            return trimmed
        }

        // Handle URLs pasted without scheme (e.g., "youtu.be/abc12345678")
        val normalized = if (
            trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }

        val uri = runCatching { URI(normalized) }.getOrNull() ?: return null
        val host = uri.host?.lowercase() ?: return null
        if (host !in supportedHosts) return null

        val path = uri.path ?: ""

        // youtu.be/<id>
        if (host.endsWith("youtu.be")) {
            val candidate = path.trim('/').substringBefore('/').substringBefore('?')
            return candidate.takeIf { videoIdRegex.matches(it) }
        }

        // /watch?v=<id>
        val query = uri.rawQuery
        if (!query.isNullOrBlank()) {
            query.split('&').forEach { pair ->
                val parts = pair.split('=', limit = 2)
                if (parts.size == 2 && parts[0] == "v") {
                    val candidate = parts[1].substringBefore('#').trim()
                    if (videoIdRegex.matches(candidate)) {
                        return candidate
                    }
                }
            }
        }

        // /embed/<id>, /shorts/<id>, /live/<id>, /v/<id>
        for (prefix in pathPrefixes) {
            if (path.startsWith(prefix)) {
                val candidate = path.removePrefix(prefix).substringBefore('/').substringBefore('?')
                if (videoIdRegex.matches(candidate)) {
                    return candidate
                }
            }
        }

        return null
    }
}
