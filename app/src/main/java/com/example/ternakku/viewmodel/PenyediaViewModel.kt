package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.repository.AplikasiTernakKU

fun CreationExtras.aplikasiTernakKU(): AplikasiTernakKU =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernakKU)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(aplikasiTernakKU().container.repositoryAuth)
        }
        initializer {
            HomeViewModel(
                aplikasiTernakKU().container.repositoryHewan,
                aplikasiTernakKU().container.repositoryAuth
            )
        }
        initializer {
            EntryViewModel(aplikasiTernakKU().container.repositoryHewan)
        }
        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                aplikasiTernakKU().container.repositoryHewan
            )
        }
        initializer {
            EditViewModel(
                this.createSavedStateHandle(),
                aplikasiTernakKU().container.repositoryHewan
            )
        }
    }
}