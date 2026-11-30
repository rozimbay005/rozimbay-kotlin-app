package com.rozimbay.uiapp.session

import android.content.Context

data class SavedSession(
    val token: String,
    val fullName: String,
    val phone: String,
    val role: String,
    val status: String,
    val balance: Double,
    val notificationsEnabled: Boolean,
    val language: String
) {
    val isAdmin: Boolean
        get() = role.equals("admin", ignoreCase = true)
}

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("rozimbay_ui_session", Context.MODE_PRIVATE)

    fun saveSession(
        token: String,
        fullName: String,
        phone: String,
        role: String,
        status: String,
        balance: Double,
        notificationsEnabled: Boolean = true,
        language: String = "uz"
    ) {
        prefs.edit()
            .putString("token", token)
            .putString("full_name", fullName)
            .putString("phone", phone)
            .putString("role", role)
            .putString("status", status)
            .putString("balance", balance.toString())
            .putBoolean("notifications_enabled", notificationsEnabled)
            .putString("language", language)
            .apply()
    }

    fun updateProfileData(
        fullName: String,
        balance: Double,
        notificationsEnabled: Boolean,
        language: String
    ) {
        prefs.edit()
            .putString("full_name", fullName)
            .putString("balance", balance.toString())
            .putBoolean("notifications_enabled", notificationsEnabled)
            .putString("language", language)
            .apply()
    }

    fun getSession(): SavedSession? {
        val token = prefs.getString("token", null) ?: return null
        if (token.isBlank()) return null
        val balanceStr = prefs.getString("balance", "0.0") ?: "0.0"
        return SavedSession(
            token = token,
            fullName = prefs.getString("full_name", "Foydalanuvchi") ?: "Foydalanuvchi",
            phone = prefs.getString("phone", "") ?: "",
            role = prefs.getString("role", "user") ?: "user",
            status = prefs.getString("status", "active") ?: "active",
            balance = balanceStr.toDoubleOrNull() ?: 0.0,
            notificationsEnabled = prefs.getBoolean("notifications_enabled", true),
            language = prefs.getString("language", "uz") ?: "uz"
        )
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
