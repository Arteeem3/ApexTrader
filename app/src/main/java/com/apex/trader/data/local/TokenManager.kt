package com.apex.trader.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages JWT token persistence using SharedPreferences.
 * Provides save/get/clear operations for the auth token.
 */
class TokenManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit().putString(KEY_JWT_TOKEN, token).apply()
    }

    fun getToken(): String? {
        return prefs.getString(KEY_JWT_TOKEN, null)
    }

    fun clearToken() {
        prefs.edit().remove(KEY_JWT_TOKEN).apply()
    }

    fun saveLogin(login: String) {
        prefs.edit().putString(KEY_LOGIN, login).apply()
    }

    fun getLogin(): String? {
        return prefs.getString(KEY_LOGIN, null)
    }

    fun isLoggedIn(): Boolean = getToken() != null

    companion object {
        private const val PREFS_NAME = "apex_trader_prefs"
        private const val KEY_JWT_TOKEN = "jwt_token"
        private const val KEY_LOGIN = "user_login"
    }
}
