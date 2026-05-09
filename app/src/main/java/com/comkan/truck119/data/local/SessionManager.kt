package com.comkan.truck119.data.local

import android.content.Context
import androidx.core.content.edit

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveLoginSession(
        userId: Long,
        userType: String,
        accessToken: String,
        refreshToken: String
    ) {
        prefs.edit {
            putLong(KEY_USER_ID, userId)
            putString(KEY_USER_TYPE, userType)
            putString(KEY_ACCESS_TOKEN, accessToken)
            putString(KEY_REFRESH_TOKEN, refreshToken)
            putBoolean(KEY_IS_LOGGED_IN, true)
        }
    }

    fun saveUserType(userType: String) {
        prefs.edit {
            putString(KEY_USER_TYPE, userType)
        }
    }

    fun getUserId(): Long {
        return prefs.getLong(KEY_USER_ID, 0L)
    }

    fun getUserType(): String {
        return prefs.getString(KEY_USER_TYPE, USER_TYPE_PENDING) ?: USER_TYPE_PENDING
    }

    fun getAccessToken(): String {
        return prefs.getString(KEY_ACCESS_TOKEN, "") ?: ""
    }

    fun getRefreshToken(): String {
        return prefs.getString(KEY_REFRESH_TOKEN, "") ?: ""
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false) &&
                getAccessToken().isNotBlank()
    }

    fun isPendingUser(): Boolean {
        return getUserType() == USER_TYPE_PENDING
    }

    fun clearSession() {
        prefs.edit {
            clear()
        }
    }

    companion object {
        private const val PREF_NAME = "truck119_session"

        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_TYPE = "user_type"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"

        const val USER_TYPE_PENDING = "pending"
        const val USER_TYPE_TRUCK_OWNER = "truck_owner"
        const val USER_TYPE_REPAIR_SHOP = "repair_shop"
    }
}