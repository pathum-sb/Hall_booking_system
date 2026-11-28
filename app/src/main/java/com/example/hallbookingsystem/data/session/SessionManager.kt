package com.example.hallbookingsystem.data.session

import android.content.Context

class SessionManager(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    fun saveUserId(userId: Long) {
        preferences.edit().putLong(KEY_USER_ID, userId).apply()
    }

    fun getUserId(): Long? =
        if (preferences.contains(KEY_USER_ID)) preferences.getLong(KEY_USER_ID, INVALID_USER_ID).takeIf { it > 0L } else null

    fun clear() {
        preferences.edit().clear().apply()
    }

    private companion object {
        const val PREFERENCES_NAME = "hall_reservation_session"
        const val KEY_USER_ID = "authenticated_user_id"
        const val INVALID_USER_ID = -1L
    }
}
