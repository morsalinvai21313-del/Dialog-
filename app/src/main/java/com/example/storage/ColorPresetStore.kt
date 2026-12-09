package com.example.storage

import android.content.Context
import org.json.JSONArray

class ColorPresetStore(context: Context) {

    private val prefs = context.getSharedPreferences("dialoge_makare_saved_colors", Context.MODE_PRIVATE)

    fun loadCustomColors(): List<String> {
        val raw = prefs.getString(KEY_CUSTOM_COLORS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i)
                    if (item.isNotBlank()) add(item)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCustomColor(hexArgb: String): List<String> {
        val normalized = hexArgb.trim().uppercase()
        val current = loadCustomColors().filterNot { it.equals(normalized, ignoreCase = true) }
        val updated = (listOf(normalized) + current).take(12)
        prefs.edit().putString(KEY_CUSTOM_COLORS, JSONArray(updated).toString()).apply()
        return updated
    }

    companion object {
        private const val KEY_CUSTOM_COLORS = "custom_argb_colors"
    }
}
