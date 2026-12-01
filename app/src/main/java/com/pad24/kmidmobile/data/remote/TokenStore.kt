package com.pad24.kmidmobile.data.remote

import android.content.Context
import android.content.SharedPreferences

/** Simpan token Sanctum + data user di SharedPreferences (cukup untuk tugas; produksi bisa pakai EncryptedSharedPreferences). */
class TokenStore(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("kmid_auth", Context.MODE_PRIVATE)

    var token: String?
        get() = prefs.getString(KEY_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_TOKEN, value).apply()

    var userName: String?
        get() = prefs.getString(KEY_NAME, null)
        set(value) = prefs.edit().putString(KEY_NAME, value).apply()

    var userEmail: String?
        get() = prefs.getString(KEY_EMAIL, null)
        set(value) = prefs.edit().putString(KEY_EMAIL, value).apply()

    val isLoggedIn: Boolean get() = !token.isNullOrBlank()

    fun save(response: TokenResponse) {
        prefs.edit()
            .putString(KEY_TOKEN, response.token)
            .putString(KEY_NAME, response.user.name)
            .putString(KEY_EMAIL, response.user.email)
            .apply()
    }

    fun clear() = prefs.edit().clear().apply()

    private companion object {
        const val KEY_TOKEN = "token"
        const val KEY_NAME = "name"
        const val KEY_EMAIL = "email"
    }
}
