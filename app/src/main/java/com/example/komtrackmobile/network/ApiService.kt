package com.example.komtrackmobile.network

import com.example.komtrackmobile.data.*
import okhttp3.ResponseBody
import retrofit2.http.*

interface ApiService {
    // --- AUTH ---
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/auth/register")
    suspend fun registerUser(@Body request: RegisterRequest): ResponseBody

    @POST("api/auth/logout")
    suspend fun logout(@Header("Authorization") token: String): ResponseBody

    @POST("api/auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): ResponseBody

    @POST("api/auth/reset-password-confirm")
    suspend fun resetPasswordConfirm(@Body request: ResetPasswordConfirmRequest): ResponseBody

    // --- PROFIL USER ---
    @GET("api/users/profile")
    suspend fun getProfile(@Header("Authorization") token: String): User

    @PUT("api/users/profile")
    suspend fun updateProfile(@Header("Authorization") token: String, @Body request: EditProfileRequest): User

    @DELETE("api/users/profile")
    suspend fun deleteAccount(@Header("Authorization") token: String): retrofit2.Response<ResponseBody>

    @PUT("api/users/change-password")
    suspend fun changePassword(@Header("Authorization") token: String, @Body request: ChangePasswordRequest): ResponseBody

    @GET("api/users/my-points")
    suspend fun getMyPoints(@Header("Authorization") token: String): PoinResponse

    // --- DETAIL USER (MONITORING) ---
    @GET("api/users/{id}")
    suspend fun getUserDetail(@Header("Authorization") token: String, @Path("id") id: Long): User

    // --- PENGUMUMAN ---
    @GET("api/announcements")
    suspend fun getAllPengumuman(@Header("Authorization") token: String): List<Pengumuman>

    @GET("api/announcements/{id}")
    suspend fun getAnnouncementDetail(@Header("Authorization") token: String, @Path("id") id: Int): Pengumuman

    @POST("api/announcements")
    suspend fun createAnnouncement(@Header("Authorization") token: String, @Body request: AnnouncementRequest): Any

    @PUT("api/announcements/{id}")
    suspend fun updateAnnouncement(@Header("Authorization") token: String, @Path("id") id: Int, @Body request: AnnouncementRequest): ResponseBody

    // [INI YANG TADI HILANG]
    @DELETE("api/announcements/{id}")
    suspend fun deleteAnnouncement(@Header("Authorization") token: String, @Path("id") id: Int): ResponseBody

    // --- KEGIATAN ---
    @GET("api/kegiatan")
    suspend fun getAllKegiatan(@Header("Authorization") token: String): List<Kegiatan>

    @GET("api/kegiatan/search")
    suspend fun searchKegiatan(@Header("Authorization") token: String, @Query("query") query: String): List<Kegiatan>

    @GET("api/kegiatan/{id}")
    suspend fun getKegiatanDetail(@Header("Authorization") token: String, @Path("id") id: Int): Kegiatan

    @POST("api/kegiatan")
    suspend fun createKegiatan(@Header("Authorization") token: String, @Body request: KegiatanRequest): Any

    @PUT("api/kegiatan/{id}")
    suspend fun updateKegiatan(@Header("Authorization") token: String, @Path("id") id: Int, @Body request: KegiatanRequest): ResponseBody

    @DELETE("api/kegiatan/{id}")
    suspend fun deleteKegiatan(@Header("Authorization") token: String, @Path("id") id: Int): Any

    // --- ABSENSI & MONITORING ---
    @POST("api/absensi/{kegiatanId}")
    suspend fun doAbsensi(@Header("Authorization") token: String, @Path("kegiatanId") kegiatanId: Int): Any

    @GET("api/absensi/my-history")
    suspend fun getMyHistory(@Header("Authorization") token: String): List<Absensi>

    @GET("api/absensi/rekap/{kegiatanId}")
    suspend fun getRekapAbsensi(
        @Header("Authorization") token: String,
        @Path("kegiatanId") kegiatanId: Int
    ): List<Absensi>

    @GET("api/users")
    suspend fun getAllUsers(@Header("Authorization") token: String): List<UserLeaderboardDTO>

    @GET("api/users/search")
    suspend fun searchUsers(@Header("Authorization") token: String, @Query("query") query: String): List<UserLeaderboardDTO>
}