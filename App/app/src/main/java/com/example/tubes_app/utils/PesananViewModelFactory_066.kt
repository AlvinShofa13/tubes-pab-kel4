package com.example.tubes_app.utils

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tubes_app.data.local.SessionManager_058
import com.example.tubes_app.data.network.PesananApiClient_066
import com.example.tubes_app.data.repository.PesananRepository_066
import com.example.tubes_app.ui.pesanan.PesananViewModel_066

class PesananViewModelFactory_066(private val context: Context) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PesananViewModel_066::class.java)) {
            val repository_066 = PesananRepository_066(
                apiService_066 = PesananApiClient_066.getService_066(context),
                sessionManager_058 = SessionManager_058(context)
            )
            return PesananViewModel_066(repository_066) as T
        }
        throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
    }
}
