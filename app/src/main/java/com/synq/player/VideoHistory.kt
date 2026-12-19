package com.synq.player

import android.content.Context
import android.net.Uri

data class VideoEntry(val uri: Uri, val displayName: String)

class VideoHistory(context: Context) {
    private val preferences = context.getSharedPreferences("video_history", Context.MODE_PRIVATE)

    fun getAll(): List<VideoEntry> {
        val count = preferences.getInt(KEY_COUNT, 0).coerceIn(0, MAX_ITEMS)
        return (0 until count).mapNotNull { index ->
            val uri = preferences.getString(uriKey(index), null)?.let(Uri::parse) ?: return@mapNotNull null
            val name = preferences.getString(nameKey(index), null) ?: return@mapNotNull null
            VideoEntry(uri, name)
        }
    }

    fun add(entry: VideoEntry) {
        val updated = (listOf(entry) + getAll().filterNot { it.uri == entry.uri }).take(MAX_ITEMS)
        save(updated)
    }

    fun clear() {
        save(emptyList())
    }

    private fun save(entries: List<VideoEntry>) {
        val oldCount = preferences.getInt(KEY_COUNT, 0).coerceIn(0, MAX_ITEMS)
        val editor = preferences.edit()
        for (index in 0 until maxOf(oldCount, entries.size)) {
            editor.remove(uriKey(index)).remove(nameKey(index))
        }
        entries.forEachIndexed { index, entry ->
            editor.putString(uriKey(index), entry.uri.toString())
                .putString(nameKey(index), entry.displayName)
        }
        editor.putInt(KEY_COUNT, entries.size).apply()
    }

    private fun uriKey(index: Int) = "uri_$index"

    private fun nameKey(index: Int) = "name_$index"

    private companion object {
        const val KEY_COUNT = "count"
        const val MAX_ITEMS = 20
    }
}
