package com.example.weatherappwithfragments.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("skycast_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_REMEMBER_ME = "remember_me"
        private const val KEY_LOGIN_TIMESTAMP = "login_timestamp"
        private const val KEY_PREFERRED_LANGUAGE = "preferred_language"
    }

    /** Save user session data */
    fun saveUserSession(userId: Int, email: String, rememberMe: Boolean = false) {
        prefs.edit {
            putInt(KEY_USER_ID, userId)
            putString(KEY_USER_EMAIL, email)
            putBoolean(KEY_IS_LOGGED_IN, true)
            putBoolean(KEY_REMEMBER_ME, rememberMe)
            putLong(KEY_LOGIN_TIMESTAMP, System.currentTimeMillis())
        }
    }

    /** Check if user is logged in */
    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    /** Get current user ID */
    fun getCurrentUserId(): Int? = if (isLoggedIn()) prefs.getInt(KEY_USER_ID, -1) else null

    /** Get current user email */
    fun getCurrentUserEmail(): String? = if (isLoggedIn()) prefs.getString(KEY_USER_EMAIL, null) else null

    /** Clear user session */
    fun clearSession() {
        prefs.edit {
            remove(KEY_USER_ID)
            remove(KEY_USER_EMAIL)
            remove(KEY_IS_LOGGED_IN)
            remove(KEY_REMEMBER_ME)
            remove(KEY_LOGIN_TIMESTAMP)
            remove(KEY_PREFERRED_LANGUAGE)
        }
    }

    /** Preferred language (default = "en") */
    var preferredLanguage: String
        get() = prefs.getString(KEY_PREFERRED_LANGUAGE, "en") ?: "en"
        set(value) = prefs.edit { putString(KEY_PREFERRED_LANGUAGE, value) }

    /** Check if session is still valid (not expired). 30 days unless remember me is enabled */
    fun isSessionValid(): Boolean {
        if (!isLoggedIn()) return false

        val loginTimestamp = prefs.getLong(KEY_LOGIN_TIMESTAMP, 0)
        if (isRememberMeEnabled()) return true

        val thirtyDaysInMillis = 30L * 24 * 60 * 60 * 1000
        return System.currentTimeMillis() - loginTimestamp < thirtyDaysInMillis
    }

    /** Private helper for internal checks */
    private fun isRememberMeEnabled(): Boolean = prefs.getBoolean(KEY_REMEMBER_ME, false)
}
