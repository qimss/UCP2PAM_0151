package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.ApiResponse
import com.example.ternakku.modeldata.AuthRequest
import com.example.ternakku.modeldata.AuthResponse
import com.example.ternakku.modeldata.DataHewan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ServiceApiAuth {
    @POST("auth/register")
    suspend fun register(@Body request: AuthRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>
}