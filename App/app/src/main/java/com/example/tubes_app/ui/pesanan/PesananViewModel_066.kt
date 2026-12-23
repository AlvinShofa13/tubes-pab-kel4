package com.example.tubes_app.ui.pesanan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tubes_app.data.model.CreatePesananItemRequest_066
import com.example.tubes_app.data.model.DeletePesananResponse_066
import com.example.tubes_app.data.model.KatalogOpsi_066
import com.example.tubes_app.data.model.Pesanan_066
import com.example.tubes_app.data.model.UploadGambarResponse_066
import com.example.tubes_app.data.repository.PesananRepository_066
import com.example.tubes_app.utils.SelectedDocumentFile_066
import com.example.tubes_app.utils.UiState_058
import kotlinx.coroutines.launch
import java.io.File

class PesananViewModel_066(
    private val repository_066: PesananRepository_066
) : ViewModel() {

    private val _opsiKatalogState_066 = MutableLiveData<UiState_058<List<KatalogOpsi_066>>>()
    val opsiKatalogState_066: LiveData<UiState_058<List<KatalogOpsi_066>>> = _opsiKatalogState_066

    private val _daftarPesananState_066 = MutableLiveData<UiState_058<List<Pesanan_066>>>()
    val daftarPesananState_066: LiveData<UiState_058<List<Pesanan_066>>> = _daftarPesananState_066

    private val _detailPesananState_066 = MutableLiveData<UiState_058<Pesanan_066>>()
    val detailPesananState_066: LiveData<UiState_058<Pesanan_066>> = _detailPesananState_066

    private val _createPesananState_066 = MutableLiveData<UiState_058<Pesanan_066>>()
    val createPesananState_066: LiveData<UiState_058<Pesanan_066>> = _createPesananState_066

    private val _uploadGambarState_066 = MutableLiveData<UiState_058<UploadGambarResponse_066>>()
    val uploadGambarState_066: LiveData<UiState_058<UploadGambarResponse_066>> = _uploadGambarState_066

    private val _updateStatusState_066 = MutableLiveData<UiState_058<Pesanan_066>>()
    val updateStatusState_066: LiveData<UiState_058<Pesanan_066>> = _updateStatusState_066

    private val _deletePesananState_066 = MutableLiveData<UiState_058<DeletePesananResponse_066>>()
    val deletePesananState_066: LiveData<UiState_058<DeletePesananResponse_066>> = _deletePesananState_066

    fun loadOpsiKatalog_066() {
        _opsiKatalogState_066.value = UiState_058.Loading_058
        viewModelScope.launch {
            _opsiKatalogState_066.value = repository_066.getOpsiKatalog_066()
        }
    }

    fun loadDaftarPesanan_066(status: String? = null) {
        _daftarPesananState_066.value = UiState_058.Loading_058
        viewModelScope.launch {
            _daftarPesananState_066.value = repository_066.getDaftarPesanan_066(status)
        }
    }

    fun loadDetailPesanan_066(pesananId: Int) {
        _detailPesananState_066.value = UiState_058.Loading_058
        viewModelScope.launch {
            _detailPesananState_066.value = repository_066.getDetailPesanan_066(pesananId)
        }
    }

    fun createPesanan_066(
        metodePembayaran: String = "Bayar di Toko",
        catatan: String? = null,
        items: List<CreatePesananItemRequest_066>,
        ukuranKertas: String? = null,
        ketebalanKertas: String? = null,
        docFiles: List<SelectedDocumentFile_066> = emptyList(),
        imageFile: File? = null,
        imageMimeType: String? = null
    ) {
        _createPesananState_066.value = UiState_058.Loading_058
        viewModelScope.launch {
            _createPesananState_066.value = repository_066.createPesananWithAttachments_066(
                metodePembayaran = metodePembayaran,
                catatan = catatan,
                items = items,
                ukuranKertas = ukuranKertas,
                ketebalanKertas = ketebalanKertas,
                docFiles = docFiles,
                imageFile = imageFile,
                imageMimeType = imageMimeType
            )
        }
    }

    fun uploadGambarPesanan_066(pesananId: Int, imageFile: File, mimeType: String) {
        _uploadGambarState_066.value = UiState_058.Loading_058
        viewModelScope.launch {
            _uploadGambarState_066.value = repository_066.uploadGambarPesanan_066(
                pesananId = pesananId,
                imageFile = imageFile,
                mimeType = mimeType
            )
        }
    }

    fun updateStatusPesanan_066(pesananId: Int, statusPesanan: String) {
        _updateStatusState_066.value = UiState_058.Loading_058
        viewModelScope.launch {
            _updateStatusState_066.value = repository_066.updateStatusPesanan_066(
                pesananId = pesananId,
                statusPesanan = statusPesanan
            )
        }
    }

    fun deletePesanan_066(pesananId: Int) {
        _deletePesananState_066.value = UiState_058.Loading_058
        viewModelScope.launch {
            _deletePesananState_066.value = repository_066.deletePesanan_066(pesananId)
        }
    }

    fun isLoggedIn_066(): Boolean = repository_066.isLoggedIn_066()

    fun getRole_066(): String? = repository_066.getRole_066()

    fun getNama_066(): String? = repository_066.getNama_066()
}
