package com.example.tubes_app.ui.katalog

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tubes_app.data.model.KatalogDeleteResponse_058
import com.example.tubes_app.data.model.KatalogItem_058
import com.example.tubes_app.data.repository.KatalogRepository_058
import com.example.tubes_app.utils.SelectedImageFile_066
import com.example.tubes_app.utils.UiState_058
import kotlinx.coroutines.launch

class KatalogViewModel_058(
    private val repository_058: KatalogRepository_058
) : ViewModel() {

    private val _daftarKatalogState_058 =
        MutableLiveData<UiState_058<List<KatalogItem_058>>>()
    val daftarKatalogState_058: LiveData<UiState_058<List<KatalogItem_058>>> =
        _daftarKatalogState_058

    private val _simpanKatalogState_058 = MutableLiveData<UiState_058<KatalogItem_058>>()
    val simpanKatalogState_058: LiveData<UiState_058<KatalogItem_058>> = _simpanKatalogState_058

    private val _hapusKatalogState_058 = MutableLiveData<UiState_058<KatalogDeleteResponse_058>>()
    val hapusKatalogState_058: LiveData<UiState_058<KatalogDeleteResponse_058>> =
        _hapusKatalogState_058

    fun loadKatalog_058(search: String? = null, kategori: String? = null) {
        _daftarKatalogState_058.value = UiState_058.Loading_058
        viewModelScope.launch {
            _daftarKatalogState_058.value = repository_058.getDaftarKatalog_058(search, kategori)
        }
    }

    fun simpanKatalog_058(
        id: Int?,
        namaItem: String,
        kategori: String,
        spesifikasi: String,
        harga: Int,
        stok: Int,
        gambar: SelectedImageFile_066? = null
    ) {
        _simpanKatalogState_058.value = UiState_058.Loading_058
        viewModelScope.launch {
            _simpanKatalogState_058.value = repository_058.simpanKatalog_058(
                id = id,
                namaItem = namaItem,
                kategori = kategori,
                spesifikasi = spesifikasi,
                harga = harga,
                stok = stok,
                gambar = gambar
            )
        }
    }

    fun hapusKatalog_058(id: Int) {
        _hapusKatalogState_058.value = UiState_058.Loading_058
        viewModelScope.launch {
            _hapusKatalogState_058.value = repository_058.hapusKatalog_058(id)
        }
    }

    fun resetSimpanState_058() {
        _simpanKatalogState_058.value = UiState_058.Success_058(null)
    }

    fun resetHapusState_058() {
        _hapusKatalogState_058.value = UiState_058.Loading_058
    }

    fun isLoggedIn_058(): Boolean = repository_058.isLoggedIn_058()

    fun getRole_058(): String? = repository_058.getRole_058()
}
