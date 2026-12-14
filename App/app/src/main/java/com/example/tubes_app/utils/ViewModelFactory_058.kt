package com.example.tubes_app.utils

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tubes_app.data.local.SessionManager_058
import com.example.tubes_app.data.network.ApiClient_058
import com.example.tubes_app.data.repository.AuthRepository_058
import com.example.tubes_app.ui.auth.AuthViewModel_058

class ViewModelFactory_058(private val context: Context) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel_058::class.java)) {
            val repository_058 = AuthRepository_058(
                apiService_058 = ApiClient_058.getService_058(context),
                sessionManager_058 = SessionManager_058(context)
            )
            return AuthViewModel_058(repository_058) as T
        }
        throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
    }
}
