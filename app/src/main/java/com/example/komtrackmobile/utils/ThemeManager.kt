package com.example.komtrackmobile.utils

import android.content.Context
import android.content.SharedPreferences

class ThemeManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    // Defaultnya FALSE (Mode Terang) kalau belum pernah disetting
    fun isDarkMode(): Boolean {
        return prefs.getBoolean("is_dark_mode", false)
    }

    fun setDarkMode(isDark: Boolean) {
        prefs.edit().putBoolean("is_dark_mode", isDark).apply()
    }
}