package com.example.tubes_app.ui.katalog

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tubes_app.data.model.KatalogItem_058
import com.example.tubes_app.data.repository.KatalogRepository_058
import com.example.tubes_app.utils.UiState_058
import kotlinx.coroutines.launch

class DetailKatalogViewModel_053(
    private val repository_053: KatalogRepository_058
) : ViewModel() {

    private val _detailKatalogState_053 = MutableLiveData<UiState_058<KatalogItem_058>>()
    val detailKatalogState_053: LiveData<UiState_058<KatalogItem_058>> = _detailKatalogState_053

    fun ambilDetailKatalog_053(idKatalog_053: Int) {
        _detailKatalogState_053.value = UiState_058.Loading_058
        viewModelScope.launch {
            _detailKatalogState_053.value = repository_053.getDetailKatalog_058(idKatalog_053)
        }
    }

    fun sudahLogin_053(): Boolean = repository_053.isLoggedIn_058()
}
