package com.example.storage

import android.content.Context
import android.content.SharedPreferences
import com.example.dialogs.ThemeSettings

class ThemePreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("dialoge_makare_theme_prefs", Context.MODE_PRIVATE)

    fun loadTheme(): ThemeSettings {
        return ThemeSettings(
            darkMode = prefs.getBoolean(KEY_DARK_MODE, true),
            accentColorHex = prefs.getString(KEY_ACCENT_COLOR, "#0A84FF") ?: "#0A84FF",
            backgroundColorHex = prefs.getString(KEY_BG_COLOR, "#090D16") ?: "#090D16",
            cardCornerRadiusDp = prefs.getInt(KEY_CORNER_RADIUS, 20),
            glassOpacityPercent = prefs.getInt(KEY_GLASS_OPACITY, 82)
        )
    }

    fun saveTheme(settings: ThemeSettings) {
        prefs.edit()
            .putBoolean(KEY_DARK_MODE, settings.darkMode)
            .putString(KEY_ACCENT_COLOR, settings.accentColorHex)
            .putString(KEY_BG_COLOR, settings.backgroundColorHex)
            .putInt(KEY_CORNER_RADIUS, settings.cardCornerRadiusDp.coerceIn(8, 32))
            .putInt(KEY_GLASS_OPACITY, settings.glassOpacityPercent.coerceIn(40, 100))
            .apply()
    }

    fun resetDefaults(): ThemeSettings {
        val defaults = ThemeSettings()
        saveTheme(defaults)
        return defaults
    }

    companion object {
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_ACCENT_COLOR = "accent_color"
        private const val KEY_BG_COLOR = "bg_color"
        private const val KEY_CORNER_RADIUS = "card_corner_radius"
        private const val KEY_GLASS_OPACITY = "glass_opacity"
    }
}
