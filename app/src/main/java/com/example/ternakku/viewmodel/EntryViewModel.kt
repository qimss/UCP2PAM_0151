package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repository.RepositoryHewan
import kotlinx.coroutines.launch

data class HewanFormState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val isEntryValid: Boolean = false
)

class EntryViewModel(
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    var formState by mutableStateOf(HewanFormState())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun updateForm(newState: HewanFormState) {
        formState = newState.copy(isEntryValid = validate(newState))
        errorMessage = null
    }

    private fun validate(state: HewanFormState): Boolean {
        val hargaInt = state.harga.toIntOrNull()
        val namaValid = state.nama.isNotBlank() &&
                !state.nama.startsWith(" ") &&
                !state.nama.endsWith(" ") &&
                Regex("^[a-zA-Z\\s]+$").matches(state.nama.trim())
        val tanggalValid = state.tanggalLahir.isBlank() ||
                Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(state.tanggalLahir.trim())
        return namaValid &&
                state.jenis.isNotBlank() &&
                hargaInt != null && hargaInt > 0 &&
                tanggalValid
    }

    fun saveHewan(onSuccess: () -> Unit) {
        if (!validate(formState)) {
            errorMessage = "Periksa kembali input (harga > 0, tanggal YYYY-MM-DD)"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val payload = DataHewan(
                    nama = formState.nama.trim(),
                    jenis = formState.jenis.trim(),
                    tanggalLahir = formState.tanggalLahir.trim().ifBlank { null },
                    harga = formState.harga.toInt(),
                    status = formState.status
                )
                val response = repositoryHewan.createHewan(payload)
                if (response.isSuccessful) {
                    onSuccess()
                } else {
                    errorMessage = "Gagal menyimpan data (${response.code()})"
                }
            } catch (e: Exception) {
                errorMessage = e.message ?: "Terjadi kesalahan jaringan"
            } finally {
                isLoading = false
            }
        }
    }
}