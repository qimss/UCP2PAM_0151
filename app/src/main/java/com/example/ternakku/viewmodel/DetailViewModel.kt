package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repository.RepositoryHewan
import com.example.ternakku.uicontroller.routes.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusDetailHewan {
    data class Success(val hewan: DataHewan) : StatusDetailHewan
    data class Error(val message: String) : StatusDetailHewan
    data object Loading : StatusDetailHewan
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.hewanIdArg])

    var statusDetail: StatusDetailHewan by mutableStateOf(StatusDetailHewan.Loading)
        private set

    init {
        loadDetailHewan()
    }

    fun loadDetailHewan() {
        viewModelScope.launch {
            statusDetail = StatusDetailHewan.Loading
            try {
                val response = repositoryHewan.getHewanById(idHewan)
                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    statusDetail = StatusDetailHewan.Success(data)
                } else {
                    statusDetail = StatusDetailHewan.Error("Data hewan tidak ditemukan")
                }
            } catch (e: Exception) {
                statusDetail = StatusDetailHewan.Error(e.message ?: "Terjadi kesalahan jaringan")
            }
        }
    }

    fun deleteHewan(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val response = repositoryHewan.deleteHewan(idHewan)
                if (response.isSuccessful) {
                    onSuccess()
                } else {
                    statusDetail = StatusDetailHewan.Error("Gagal menghapus data")
                }
            } catch (e: Exception) {
                statusDetail = StatusDetailHewan.Error(e.message ?: "Terjadi kesalahan jaringan")
            }
        }
    }
}