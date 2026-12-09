package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repository.RepositoryHewan
import com.example.ternakku.uicontroller.routes.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.hewanIdArg])

    var formState by mutableStateOf(HewanFormState())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadHewan()
    }

    private fun loadHewan() {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = repositoryHewan.getHewanById(idHewan)
                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    val loaded = HewanFormState(
                        nama = data.nama,
                        jenis = data.jenis,
                        tanggalLahir = data.tanggalLahir ?: "",
                        harga = data.harga.toString(),
                        status = data.status
                    )
                    formState = loaded.copy(isEntryValid = validate(loaded))
                } else {
                    errorMessage = "Gagal memuat data hewan"
                }
            } catch (e: Exception) {
                errorMessage = e.message ?: "Terjadi kesalahan jaringan"
            } finally {
                isLoading = false
            }
        }
    }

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

    fun updateHewan(onSuccess: () -> Unit) {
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
                val response = repositoryHewan.updateHewan(idHewan, payload)
                if (response.isSuccessful) {
                    onSuccess()
                } else {
                    errorMessage = "Gagal memperbarui data (${response.code()})"
                }
            } catch (e: Exception) {
                errorMessage = e.message ?: "Terjadi kesalahan jaringan"
            } finally {
                isLoading = false
            }
        }
    }
}