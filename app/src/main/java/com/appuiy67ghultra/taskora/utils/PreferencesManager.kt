package com.appuiy67ghultra.taskora.utils

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.*

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("taskora_prefs", Context.MODE_PRIVATE)

    var userName: String
        get() = prefs.getString("user_name", "User") ?: "User"
        set(value) = prefs.edit().putString("user_name", value).apply()

    var profileImageUri: String?
        get() = prefs.getString("profile_image_uri", null)
        set(value) = prefs.edit().putString("profile_image_uri", value).apply()

    var isHapticEnabled: Boolean
        get() = prefs.getBoolean("haptic_enabled", true)
        set(value) = prefs.edit().putBoolean("haptic_enabled", value).apply()

    var appTheme: String
        get() = prefs.getString("app_theme", "mint") ?: "mint"
        set(value) = prefs.edit().putString("app_theme", value).apply()

    var userSince: String
        get() {
            val savedDate = prefs.getString("user_since", null)
            if (savedDate == null) {
                val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                val currentDate = sdf.format(Date())
                val formatted = "User since $currentDate"
                prefs.edit().putString("user_since", formatted).apply()
                return formatted
            }
            return savedDate
        }
        set(value) = prefs.edit().putString("user_since", value).apply()
}
