package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.AuthRequest
import com.example.ternakku.repository.RepositoryAuth
import kotlinx.coroutines.launch
import org.json.JSONObject

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val message: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var uiState: AuthUiState by mutableStateOf(AuthUiState.Idle)
        private set

    fun resetState() {
        uiState = AuthUiState.Idle
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            uiState = AuthUiState.Error("Email dan password wajib diisi")
            return
        }
        if (email.trim().length > 100 || password.length > 100) {
            uiState = AuthUiState.Error("Email dan password maksimal 100 karakter")
            return
        }

        viewModelScope.launch {
            uiState = AuthUiState.Loading
            try {
                val response = repositoryAuth.login(
                    AuthRequest(email = email.trim(), password = password)
                )
                if (response.isSuccessful) {
                    uiState = AuthUiState.Success(response.body()?.message ?: "Login berhasil")
                    onSuccess()
                } else {
                    val errMsg = parseErrorMessage(response.errorBody()?.string(), "Login gagal")
                    uiState = AuthUiState.Error(errMsg)
                }
            } catch (e: Exception) {
                uiState = AuthUiState.Error(e.message ?: "Terjadi kesalahan jaringan")
            }
        }
    }

    fun register(username: String, email: String, password: String, onSuccess: () -> Unit) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            uiState = AuthUiState.Error("Semua field wajib diisi")
            return
        }
        if (username.trim().length > 100 || email.trim().length > 100 || password.length > 100) {
            uiState = AuthUiState.Error("Input maksimal 100 karakter")
            return
        }

        viewModelScope.launch {
            uiState = AuthUiState.Loading
            try {
                val response = repositoryAuth.register(
                    AuthRequest(
                        username = username.trim(),
                        email = email.trim(),
                        password = password
                    )
                )
                if (response.isSuccessful) {
                    uiState = AuthUiState.Success(response.body()?.message ?: "Registrasi berhasil")
                    onSuccess()
                } else {
                    val errMsg = parseErrorMessage(response.errorBody()?.string(), "Registrasi gagal")
                    uiState = AuthUiState.Error(errMsg)
                }
            } catch (e: Exception) {
                uiState = AuthUiState.Error(e.message ?: "Terjadi kesalahan jaringan")
            }
        }
    }

    private fun parseErrorMessage(raw: String?, fallback: String): String {
        if (raw.isNullOrBlank()) return fallback
        return try {
            val json = JSONObject(raw)
            when {
                json.has("message") -> json.getString("message")
                json.has("errors") -> json.getJSONArray("errors").getJSONObject(0).getString("msg")
                else -> fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }
}