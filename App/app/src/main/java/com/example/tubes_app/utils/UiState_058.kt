package com.example.tubes_app.utils

sealed class UiState_058<out T> {
    object Loading_058 : UiState_058<Nothing>()
    data class Success_058<T>(val data: T?) : UiState_058<T>()
    data class Error_058(val message: String) : UiState_058<Nothing>()
}
