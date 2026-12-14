package com.example.tubes_app.data.local

import android.content.Context
import android.content.SharedPreferences

class SessionManager_058(context: Context) {

    private val prefs_058: SharedPreferences =
        context.getSharedPreferences(PREF_NAME_058, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME_058 = "fotocopy_rangkuti_prefs_058"
        private const val KEY_TOKEN_058 = "token_058"
        private const val KEY_USER_ID_058 = "user_id_058"
        private const val KEY_NAMA_058 = "nama_058"
        private const val KEY_ROLE_058 = "role_058"
    }

    fun saveSession_058(token: String, userId: Int, nama: String, role: String) {
        prefs_058.edit().apply {
            putString(KEY_TOKEN_058, token)
            putInt(KEY_USER_ID_058, userId)
            putString(KEY_NAMA_058, nama)
            putString(KEY_ROLE_058, role)
            apply()
        }
    }

    fun getToken_058(): String? = prefs_058.getString(KEY_TOKEN_058, null)

    fun getUserId_058(): Int = prefs_058.getInt(KEY_USER_ID_058, -1)

    fun getNama_058(): String? = prefs_058.getString(KEY_NAMA_058, null)

    fun getRole_058(): String? = prefs_058.getString(KEY_ROLE_058, null)

    fun updateNama_058(nama: String) {
        prefs_058.edit().putString(KEY_NAMA_058, nama).apply()
    }

    fun isLoggedIn_058(): Boolean = !getToken_058().isNullOrEmpty()

    fun clearSession_058() {
        prefs_058.edit().clear().apply()
    }
}
