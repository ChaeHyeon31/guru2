package com.example.locationregi.data

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    fun saveLoginStatus(email: String) {
        prefs.edit().putString("logged_in_email", email).apply()
    }

    fun getLoggedInEmail(): String? = prefs.getString("logged_in_email", null)

    fun logout() {
        prefs.edit().remove("logged_in_email").apply()
    }
}