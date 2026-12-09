package com.example.utilities

import java.util.Locale

object ColorUtils {

    val studioPresetColors = listOf(
        "#FF0A84FF", // iOS Blue
        "#FF38BDF8", // Electric Cyan
        "#FF6366F1", // Indigo
        "#FFBF5AF2", // Purple
        "#FF30D158", // Emerald
        "#FFFF9F0A", // Amber
        "#FFFF453A", // Rose
        "#FF14B8A6", // Teal
        "#FFFFFFFF", // White
        "#FF0F172A", // Midnight Slate
        "#FF1C2538", // Deep Navy
        "#FF000000"  // Pure Black
    )

    fun parseColorSafe(hex: String, fallback: Int = 0xFF0A84FF.toInt()): Int {
        return try {
            val clean = hex.trim().removePrefix("#")
            when (clean.length) {
                6 -> (0xFF000000L or clean.toLong(16)).toInt()
                8 -> clean.toLong(16).toInt()
                else -> fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }

    fun isValidHex(hex: String): Boolean {
        val clean = hex.trim().let { if (it.startsWith("#")) it else "#$it" }
        return clean.matches(Regex("^#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$"))
    }

    fun toHexArgb(color: Int): String = String.format(Locale.US, "#%08X", color)

    fun toHexRgb(color: Int): String = String.format(Locale.US, "#%06X", 0xFFFFFF and color)

    fun alphaOf(color: Int): Int = (color ushr 24) and 0xFF

    fun redOf(color: Int): Int = (color ushr 16) and 0xFF

    fun greenOf(color: Int): Int = (color ushr 8) and 0xFF

    fun blueOf(color: Int): Int = color and 0xFF

    fun fromArgb(a: Int, r: Int, g: Int, b: Int): Int {
        return ((a.coerceIn(0, 255) shl 24) or
            (r.coerceIn(0, 255) shl 16) or
            (g.coerceIn(0, 255) shl 8) or
            b.coerceIn(0, 255))
    }

    fun withAlphaPercent(color: Int, alphaPercent: Int): Int {
        val clamped = alphaPercent.coerceIn(0, 100)
        val existingAlpha = alphaOf(color)
        val newAlpha = ((existingAlpha * clamped) / 100f).toInt().coerceIn(0, 255)
        return (newAlpha shl 24) or (color and 0x00FFFFFF)
    }

    fun darken(color: Int, factor: Float = 0.82f): Int {
        val a = alphaOf(color)
        val r = (redOf(color) * factor).toInt().coerceIn(0, 255)
        val g = (greenOf(color) * factor).toInt().coerceIn(0, 255)
        val b = (blueOf(color) * factor).toInt().coerceIn(0, 255)
        return fromArgb(a, r, g, b)
    }

    fun lighten(color: Int, factor: Float = 0.16f): Int {
        val a = alphaOf(color)
        val r0 = redOf(color)
        val g0 = greenOf(color)
        val b0 = blueOf(color)
        val r = (r0 + (255 - r0) * factor).toInt().coerceIn(0, 255)
        val g = (g0 + (255 - g0) * factor).toInt().coerceIn(0, 255)
        val b = (b0 + (255 - b0) * factor).toInt().coerceIn(0, 255)
        return fromArgb(a, r, g, b)
    }

    fun isLightColor(color: Int): Boolean {
        val luminance = (0.299 * redOf(color) + 0.587 * greenOf(color) + 0.114 * blueOf(color)) / 255.0
        return luminance > 0.6
    }
}
