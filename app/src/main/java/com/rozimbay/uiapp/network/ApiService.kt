package com.rozimbay.uiapp.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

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
}