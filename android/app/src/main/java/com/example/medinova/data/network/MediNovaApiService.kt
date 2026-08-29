package com.example.medinova.data.network

import com.example.medinova.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface MediNovaApiService {

    @POST("api/v1/auth/signup")
    suspend fun signup(@Body body: RequestBody): Response<Map<String, String>>

    @POST("api/v1/auth/login")
    suspend fun login(@Body body: RequestBody): Response<Map<String, String>>

    @Multipart
    @POST("api/v1/medicines/scan")
    suspend fun scanMedicine(@Part file: MultipartBody.Part): Response<Map<String, String>>

    @POST("api/v1/medicines/safety-check")
    suspend fun checkSafety(@Body body: RequestBody): Response<Map<String, String>>

    @GET("api/v1/medicines/cabinet")
    suspend fun getCabinet(@Query("email") email: String): Response<Map<String, String>>

    @POST("api/v1/medicines/cabinet/add")
    suspend fun addToCabinet(@Body body: RequestBody): Response<Map<String, String>>

    @GET("api/v1/consultations/doctors")
    suspend fun getDoctors(): Response<Map<String, String>>

    @POST("api/v1/consultations/book")
    suspend fun bookAppointment(@Body body: RequestBody): Response<Map<String, String>>

    @GET("api/v1/consultations/appointments")
    suspend fun getAppointments(
        @Query("email") email: String,
        @Query("role") role: String
    ): Response<Map<String, String>>

    @POST("api/v1/consultations/chat")
    suspend fun chatAssistant(@Body body: RequestBody): Response<Map<String, String>>

    @POST("api/v1/consultations/generate-handoff")
    suspend fun generateHandoff(@Body body: RequestBody): Response<Map<String, String>>

    @POST("api/v1/consultations/verify-handoff")
    suspend fun verifyHandoff(@Body body: RequestBody): Response<Map<String, String>>

    @POST("api/v1/emergency/escalate")
    suspend fun escalateEmergency(@Body body: RequestBody): Response<Map<String, String>>

    @POST("api/v1/redistribution/donate")
    suspend fun donateMedicine(@Body body: RequestBody): Response<Map<String, String>>

    @GET("api/v1/redistribution/listings")
    suspend fun getDonationListings(): Response<Map<String, String>>
}
