package com.rozimbay.uiapp.network

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val phone: String,
    val password: String
)

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    val phone: String,
    val password: String
)

data class DemoTopupRequest(
    val amount: Double
)

data class UpdateSettingsRequest(
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("old_password") val oldPassword: String? = null,
    @SerializedName("new_password") val newPassword: String? = null,
    @SerializedName("notifications_enabled") val notificationsEnabled: Boolean? = null,
    val language: String? = null
)

data class UserProfileDto(
    val id: Int = 0,
    @SerializedName("full_name") val fullName: String = "",
    val phone: String = "",
    val balance: Double = 0.0,
    @SerializedName("notifications_enabled") val notificationsEnabled: Boolean = true,
    val language: String = "uz"
)

data class AuthPayload(
    val token: String = "",
    val user: UserProfileDto? = null
)

data class AuthResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: AuthPayload? = null
)

data class ProfileResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: UserProfileDto? = null
)

data class ActionResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: UserProfileDto? = null
)