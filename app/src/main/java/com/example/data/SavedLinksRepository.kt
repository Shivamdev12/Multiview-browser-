package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SavedLink(
    val videoId: String,
    val url: String,
    val label: String,
    val isFavorite: Boolean = false,
    val savedAtMs: Long = System.currentTimeMillis(),
)

/**
 * Lightweight local persistence for saved & favorited YouTube links using SharedPreferences + JSON.
 */
class SavedLinksRepository(context: Context? = null) {

    private val prefs = context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private var inMemoryFallback: List<SavedLink> = emptyList()

    fun loadAll(): List<SavedLink> {
        val raw = prefs?.getString(KEY_LINKS_JSON, null) ?: return sortLinks(inMemoryFallback)
        val parsed = runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val videoId = obj.optString("videoId").trim()
                    val url = obj.optString("url").trim()
                    if (videoId.isEmpty() || url.isEmpty()) continue
                    add(
                        SavedLink(
                            videoId = videoId,
                            url = url,
                            label = obj.optString("label").ifBlank { videoId },
                            isFavorite = obj.optBoolean("isFavorite", false),
                            savedAtMs = obj.optLong("savedAtMs", 0L),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
        return sortLinks(parsed)
    }

    fun saveLink(videoId: String, url: String, label: String): List<SavedLink> {
        val cleanLabel = label.trim().ifEmpty { videoId }
        val current = loadAll().toMutableList()
        val existingIdx = current.indexOfFirst { it.videoId == videoId }
        if (existingIdx >= 0) {
            val prev = current[existingIdx]
            current[existingIdx] = prev.copy(
                url = url,
                label = cleanLabel,
                savedAtMs = System.currentTimeMillis(),
            )
        } else {
            current.add(
                0,
                SavedLink(
                    videoId = videoId,
                    url = url,
                    label = cleanLabel,
                    isFavorite = false,
                    savedAtMs = System.currentTimeMillis(),
                ),
            )
        }
        return persist(current)
    }

    fun toggleFavorite(videoId: String): List<SavedLink> {
        val updated = loadAll().map { item ->
            if (item.videoId == videoId) item.copy(isFavorite = !item.isFavorite) else item
        }
        return persist(updated)
    }

    fun deleteLink(videoId: String): List<SavedLink> {
        val updated = loadAll().filterNot { it.videoId == videoId }
        return persist(updated)
    }

    private fun persist(list: List<SavedLink>): List<SavedLink> {
        val sorted = sortLinks(list).take(MAX_SAVED_LINKS)
        if (prefs == null) {
            inMemoryFallback = sorted
            return sorted
        }
        val array = JSONArray()
        sorted.forEach { link ->
            val obj = JSONObject()
                .put("videoId", link.videoId)
                .put("url", link.url)
                .put("label", link.label)
                .put("isFavorite", link.isFavorite)
                .put("savedAtMs", link.savedAtMs)
            array.put(obj)
        }
        prefs.edit().putString(KEY_LINKS_JSON, array.toString()).apply()
        return sorted
    }

    private fun sortLinks(list: List<SavedLink>): List<SavedLink> {
        return list.sortedWith(
            compareByDescending<SavedLink> { it.isFavorite }
                .thenByDescending { it.savedAtMs },
        )
    }

    companion object {
        private const val PREFS_NAME = "streamgrid_saved_links"
        private const val KEY_LINKS_JSON = "saved_links_json"
        private const val MAX_SAVED_LINKS = 30
    }
}
