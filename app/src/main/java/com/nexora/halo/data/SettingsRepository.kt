package com.nexora.halo.data

import android.content.Context
import android.graphics.Color

/** Small persistent settings store. All values are local to this device. */
class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("nexora_halo", Context.MODE_PRIVATE)

    var backgroundColor: Int
        get() = prefs.getInt("background", Color.BLACK)
        set(value) { prefs.edit().putInt("background", value).apply() }
    var alpha: Int
        get() = prefs.getInt("alpha", 76).coerceIn(0, 100)
        set(value) { prefs.edit().putInt("alpha", value.coerceIn(0, 100)).apply() }
    var blur: Int
        get() = prefs.getInt("blur", 22).coerceIn(0, 60)
        set(value) { prefs.edit().putInt("blur", value.coerceIn(0, 60)).apply() }
    var borderColor: Int
        get() = prefs.getInt("border", Color.WHITE)
        set(value) { prefs.edit().putInt("border", value).apply() }
    var glowColor: Int
        get() = prefs.getInt("glow", 0xFF55B9FF.toInt())
        set(value) { prefs.edit().putInt("glow", value).apply() }
    var glow: Int
        get() = prefs.getInt("glow_intensity", 22).coerceIn(0, 100)
        set(value) { prefs.edit().putInt("glow_intensity", value.coerceIn(0, 100)).apply() }
    var widthDp: Int
        get() = prefs.getInt("width", 190).coerceIn(130, 330)
        set(value) { prefs.edit().putInt("width", value.coerceIn(130, 330)).apply() }
    var heightDp: Int
        get() = prefs.getInt("height", 36).coerceIn(28, 90)
        set(value) { prefs.edit().putInt("height", value.coerceIn(28, 90)).apply() }
    var radiusDp: Int
        get() = prefs.getInt("radius", 28).coerceIn(12, 60)
        set(value) { prefs.edit().putInt("radius", value.coerceIn(12, 60)).apply() }
    var offsetX: Int
        get() = prefs.getInt("offset_x", 0).coerceIn(-120, 120)
        set(value) { prefs.edit().putInt("offset_x", value.coerceIn(-120, 120)).apply() }
    var offsetY: Int
        get() = prefs.getInt("offset_y", 0).coerceIn(-40, 160)
        set(value) { prefs.edit().putInt("offset_y", value.coerceIn(-40, 160)).apply() }
    var animationSpeed: Float
        get() = prefs.getFloat("speed", 1f).coerceIn(0.25f, 2.5f)
        set(value) { prefs.edit().putFloat("speed", value.coerceIn(0.25f, 2.5f)).apply() }

    var latestNotification: String
        get() = prefs.getString("latest_notification", "") ?: ""
        set(value) { prefs.edit().putString("latest_notification", value.take(180)).apply() }
}
