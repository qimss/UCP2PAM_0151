package com.example.ternakku.repository

import com.example.ternakku.apiservice.ServiceApiHewan
import com.example.ternakku.modeldata.ApiResponse
import com.example.ternakku.modeldata.DataHewan
import retrofit2.Response

interface RepositoryHewan {
    suspend fun getAllHewan(): Response<ApiResponse<List<DataHewan>>>
    suspend fun getHewanById(id: Int): Response<ApiResponse<DataHewan>>
    suspend fun createHewan(hewan: DataHewan): Response<ApiResponse<DataHewan>>
    suspend fun updateHewan(id: Int, hewan: DataHewan): Response<ApiResponse<DataHewan>>
    suspend fun deleteHewan(id: Int): Response<ApiResponse<Unit>>
}

class JaringanRepositoryHewan(
    private val serviceApiHewan: ServiceApiHewan
) : RepositoryHewan {

    override suspend fun getAllHewan(): Response<ApiResponse<List<DataHewan>>> =
        serviceApiHewan.getAllHewan()

    override suspend fun getHewanById(id: Int): Response<ApiResponse<DataHewan>> =
        serviceApiHewan.getHewanById(id)

    override suspend fun createHewan(hewan: DataHewan): Response<ApiResponse<DataHewan>> =
        serviceApiHewan.createHewan(hewan)

    override suspend fun updateHewan(id: Int, hewan: DataHewan): Response<ApiResponse<DataHewan>> =
        serviceApiHewan.updateHewan(id, hewan)

    override suspend fun deleteHewan(id: Int): Response<ApiResponse<Unit>> =
        serviceApiHewan.deleteHewan(id)
}