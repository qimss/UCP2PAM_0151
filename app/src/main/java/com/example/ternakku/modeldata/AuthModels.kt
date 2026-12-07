package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class AuthRequest(
    val username: String? = null,
    val email: String,
    val password: String
)

@Serializable
data class UserData(
    val id: String,
    val username: String,
    val email: String? = null
)

@Serializable
data class AuthResponse(
    val message: String,
    val token: String? = null,
    val user: UserData? = null,
    val data: UserData? = null
)