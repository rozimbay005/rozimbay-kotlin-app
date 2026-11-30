package com.rozimbay.uiapp.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    @POST("login.php")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("register.php")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @GET("profile.php")
    suspend fun getProfile(@Header("Authorization") bearerToken: String): ProfileResponse

    @POST("demo_topup.php")
    suspend fun demoTopup(
        @Header("Authorization") bearerToken: String,
        @Body body: DemoTopupRequest
    ): ActionResponse

    @POST("settings_update.php")
    suspend fun updateSettings(
        @Header("Authorization") bearerToken: String,
        @Body body: UpdateSettingsRequest
    ): ActionResponse

    @GET("stories.php")
    suspend fun getStories(@Header("Authorization") bearerToken: String): StoriesResponse

    @GET("admin_dashboard.php")
    suspend fun getAdminDashboard(
        @Header("Authorization") bearerToken: String,
        @Query("q") query: String = ""
    ): AdminDashboardResponse

    @POST("admin_user_manage.php")
    suspend fun manageAdminUser(
        @Header("Authorization") bearerToken: String,
        @Body body: AdminUserManageRequest
    ): ActionResponse

    @POST("admin_story_create.php")
    suspend fun createStory(
        @Header("Authorization") bearerToken: String,
        @Body body: CreateStoryRequest
    ): CreateStoryResponse

    @POST("admin_story_delete.php")
    suspend fun deleteStory(
        @Header("Authorization") bearerToken: String,
        @Body body: DeleteStoryRequest
    ): ActionResponse
}
