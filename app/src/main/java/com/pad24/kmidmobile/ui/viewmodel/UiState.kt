package com.pad24.kmidmobile.ui.viewmodel

/** Status data dari API untuk satu layar/section. */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
