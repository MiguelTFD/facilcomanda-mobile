package com.facilcomanda.mobile.data.session

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JwtSessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val preferences = context.getSharedPreferences("auth-storage", Context.MODE_PRIVATE)

    var token: String?
        get() = preferences.getString(KEY_TOKEN, null)
        private set(value) = preferences.edit().putString(KEY_TOKEN, value).apply()

    var userId: Long
        get() = preferences.getLong(KEY_USER_ID, -1L)
        private set(value) = preferences.edit().putLong(KEY_USER_ID, value).apply()

    var roleName: String?
        get() = preferences.getString(KEY_ROLE, null)
        private set(value) = preferences.edit().putString(KEY_ROLE, value).apply()

    var displayName: String?
        get() = preferences.getString(KEY_NAME, null)
        private set(value) = preferences.edit().putString(KEY_NAME, value).apply()

    fun save(token: String, userId: Long, roleName: String, displayName: String) {
        preferences.edit()
            .putString(KEY_TOKEN, token)
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_ROLE, roleName)
            .putString(KEY_NAME, displayName)
            .apply()
    }

    fun clear() {
        preferences.edit().clear().apply()
    }

    fun isMeseroSession(): Boolean = !token.isNullOrBlank() && roleName == "MESERO"

    private companion object {
        const val KEY_TOKEN = "token"
        const val KEY_USER_ID = "user_id"
        const val KEY_ROLE = "role"
        const val KEY_NAME = "name"
    }
}
