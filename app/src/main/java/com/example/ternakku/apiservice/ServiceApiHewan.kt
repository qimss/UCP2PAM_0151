package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.ApiResponse
import com.example.ternakku.modeldata.DataHewan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ServiceApiHewan{
    @GET("hewan")
    suspend fun getAllHewan(): Response<ApiResponse<List<DataHewan>>>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<ApiResponse<DataHewan>>

    @POST("hewan")
    suspend fun createHewan(@Body hewan: DataHewan): Response<ApiResponse<DataHewan>>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body hewan: DataHewan
    ): Response<ApiResponse<DataHewan>>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<ApiResponse<Unit>>
}