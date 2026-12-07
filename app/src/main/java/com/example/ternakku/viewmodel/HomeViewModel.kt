package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repository.RepositoryAuth
import com.example.ternakku.repository.RepositoryHewan
import kotlinx.coroutines.launch

sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan> = emptyList()) : StatusUiHewan
    data class Error(val message: String) : StatusUiHewan
    data object Loading : StatusUiHewan
}

class HomeViewModel(
    private val repositoryHewan: RepositoryHewan,
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var statusUiHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    private var allHewan: List<DataHewan> = emptyList()

    val username: String
        get() = repositoryAuth.getUsername() ?: "Peternak"

    init {
        loadHewan()
    }

    fun loadHewan() {
        viewModelScope.launch {
            statusUiHewan = StatusUiHewan.Loading
            try {
                val response = repositoryHewan.getAllHewan()
                if (response.isSuccessful) {
                    allHewan = response.body()?.data ?: emptyList()
                    applyFilter()
                } else {
                    statusUiHewan = StatusUiHewan.Error("Gagal memuat data (${response.code()})")
                }
            } catch (e: Exception) {
                statusUiHewan = StatusUiHewan.Error(e.message ?: "Tidak dapat terhubung ke server")
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        applyFilter()
    }

    private fun applyFilter() {
        val filtered = if (searchQuery.isBlank()) {
            allHewan
        } else {
            allHewan.filter {
                it.nama.contains(searchQuery, ignoreCase = true) ||
                        it.jenis.contains(searchQuery, ignoreCase = true) ||
                        it.status.contains(searchQuery, ignoreCase = true)
            }
        }
        statusUiHewan = StatusUiHewan.Success(filtered)
    }

    fun logout(onLoggedOut: () -> Unit) {
        repositoryAuth.logout()
        onLoggedOut()
    }
}