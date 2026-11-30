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

data class AdminUserManageRequest(
    @SerializedName("user_id") val userId: Int,
    val action: String,
    val balance: Double? = null,
    val status: String? = null,
    @SerializedName("full_name") val fullName: String? = null
)

data class CreateStoryRequest(
    val title: String,
    val caption: String,
    @SerializedName("accent_hex") val accentHex: String,
    @SerializedName("duration_hours") val durationHours: Int
)

data class DeleteStoryRequest(
    @SerializedName("story_id") val storyId: Int
)

data class UserProfileDto(
    val id: Int = 0,
    @SerializedName("full_name") val fullName: String = "",
    val phone: String = "",
    val role: String = "user",
    val status: String = "active",
    val balance: Double = 0.0,
    @SerializedName("notifications_enabled") val notificationsEnabled: Boolean = true,
    val language: String = "uz"
)

data class StoryItemDto(
    val id: Int = 0,
    val title: String = "",
    val caption: String = "",
    @SerializedName("accent_hex") val accentHex: String = "#5B3DF5",
    @SerializedName("duration_hours") val durationHours: Int = 24,
    @SerializedName("expires_at") val expiresAt: String = "",
    @SerializedName("created_at") val createdAt: String = ""
)

data class AdminStatsDto(
    @SerializedName("total_users") val totalUsers: Int = 0,
    @SerializedName("blocked_users") val blockedUsers: Int = 0,
    @SerializedName("today_users") val todayUsers: Int = 0,
    @SerializedName("total_balance") val totalBalance: Double = 0.0,
    @SerializedName("active_stories") val activeStories: Int = 0
)

data class AdminDashboardData(
    val stats: AdminStatsDto = AdminStatsDto(),
    val users: List<UserProfileDto> = emptyList(),
    val stories: List<StoryItemDto> = emptyList()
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

data class StoriesResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<StoryItemDto> = emptyList()
)

data class AdminDashboardResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: AdminDashboardData? = null
)

data class CreateStoryResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: StoryItemDto? = null
)
