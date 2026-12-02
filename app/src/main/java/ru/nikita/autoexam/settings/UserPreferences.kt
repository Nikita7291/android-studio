package ru.nikita.autoexam.settings

import android.content.Context

class UserPreferences(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    var userName: String
        get() = preferences.getString(KEY_USER_NAME, "").orEmpty()
        set(value) {
            preferences.edit().putString(KEY_USER_NAME, value).apply()
        }

    var notificationsEnabled: Boolean
        get() = preferences.getBoolean(KEY_NOTIFICATIONS, true)
        set(value) {
            preferences.edit().putBoolean(KEY_NOTIFICATIONS, value).apply()
        }

    companion object {
        private const val PREFERENCES_NAME = "user_preferences"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_NOTIFICATIONS = "notifications_enabled"
    }
}
