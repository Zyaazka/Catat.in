package com.defizya.catatin

import android.content.Context

class SessionManager(context: Context) {

    private val prefs =
        context.getSharedPreferences("catatin_session", Context.MODE_PRIVATE)

    fun saveUser(id: Int, nama: String, username: String, email: String) {
        prefs.edit()
            .putInt("user_id", id)
            .putString("nama", nama)
            .putString("username", username)
            .putString("email", email)
            .apply()
    }

    fun getUserId(): Int = prefs.getInt("user_id", -1)
    fun getNama(): String = prefs.getString("nama", "") ?: ""
    fun getUsername(): String = prefs.getString("username", "") ?: ""
    fun getEmail(): String = prefs.getString("email", "") ?: ""

    fun logout() {
        prefs.edit().clear().apply()
    }
}