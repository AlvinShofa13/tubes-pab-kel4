package com.example.tubes_app.utils

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tubes_app.data.local.SessionManager_058
import com.example.tubes_app.data.network.KatalogApiClient_058
import com.example.tubes_app.data.repository.KatalogRepository_058
import com.example.tubes_app.ui.katalog.DetailKatalogViewModel_053

class DetailKatalogViewModelFactory_053(
    private val context_053: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetailKatalogViewModel_053::class.java)) {
            val repository_053 = KatalogRepository_058(
                apiService_058 = KatalogApiClient_058.getService_058(context_053),
                sessionManager_058 = SessionManager_058(context_053)
            )
            return DetailKatalogViewModel_053(repository_053) as T
        }
        throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
    }
}
