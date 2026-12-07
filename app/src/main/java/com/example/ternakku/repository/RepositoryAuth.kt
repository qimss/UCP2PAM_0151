package com.example.ternakku.repository

import com.example.ternakku.apiservice.ServiceApiAuth
import com.example.ternakku.modeldata.AuthRequest
import com.example.ternakku.modeldata.AuthResponse
import retrofit2.Response

interface RepositoryAuth {
    suspend fun register(request: AuthRequest): Response<AuthResponse>
    suspend fun login(request: AuthRequest): Response<AuthResponse>
    fun logout()
    fun isLoggedIn(): Boolean
    fun getUsername(): String?
}

class JaringanRepositoryAuth(
    private val serviceApiAuth: ServiceApiAuth,
    private val tokenManager: TokenManager
) : RepositoryAuth {

    override suspend fun register(request: AuthRequest): Response<AuthResponse> {
        return serviceApiAuth.register(request)
    }

    override suspend fun login(request: AuthRequest): Response<AuthResponse> {
        val response = serviceApiAuth.login(request)
        if (response.isSuccessful) {
            response.body()?.let { body ->
                body.token?.let { tokenManager.saveToken(it) }
                body.user?.username?.let { tokenManager.saveUsername(it) }
            }
        }
        return response
    }

    override fun logout() {
        tokenManager.clearSession()
    }

    override fun isLoggedIn(): Boolean {
        return !tokenManager.getToken().isNullOrBlank()
    }

    override fun getUsername(): String? {
        return tokenManager.getUsername()
    }
}