package com.example.tubes_app.data.repository

import com.example.tubes_app.data.local.SessionManager_058
import com.example.tubes_app.data.model.BaseResponse_058
import com.example.tubes_app.data.model.KatalogDeleteResponse_058
import com.example.tubes_app.data.model.KatalogItem_058
import com.example.tubes_app.data.network.KatalogApiService_058
import com.example.tubes_app.utils.SelectedImageFile_066
import com.example.tubes_app.utils.UiState_058
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import retrofit2.Response

class KatalogRepository_058(
    private val apiService_058: KatalogApiService_058,
    private val sessionManager_058: SessionManager_058
) {

    suspend fun getDaftarKatalog_058(
        search: String? = null,
        kategori: String? = null
    ): UiState_058<List<KatalogItem_058>> {
        return safeCall_058 {
            apiService_058.getDaftarKatalog_058(
                search = search?.takeIf { it.isNotBlank() },
                kategori = kategori?.takeIf { it.isNotBlank() }
            )
        }
    }

    suspend fun getDetailKatalog_058(id: Int): UiState_058<KatalogItem_058> {
        return safeCall_058 { apiService_058.getDetailKatalog_058(id) }
    }

    suspend fun simpanKatalog_058(
        id: Int? = null,
        namaItem: String,
        kategori: String,
        spesifikasi: String,
        harga: Int,
        stok: Int,
        gambar: SelectedImageFile_066? = null
    ): UiState_058<KatalogItem_058> {
        val namaBody = namaItem.toRequestBody("text/plain".toMediaTypeOrNull())
        val kategoriBody = kategori.toRequestBody("text/plain".toMediaTypeOrNull())
        val spesifikasiBody = spesifikasi.toRequestBody("text/plain".toMediaTypeOrNull())
        val hargaBody = harga.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val stokBody = stok.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val gambarPart = gambar?.let { img ->
            val requestBody = img.file.asRequestBody(img.mimeType.toMediaTypeOrNull())
            MultipartBody.Part.createFormData("gambar", img.file.name, requestBody)
        }

        return safeCall_058 {
            if (id == null) {
                apiService_058.tambahKatalog_058(
                    namaItem = namaBody,
                    kategori = kategoriBody,
                    spesifikasi = spesifikasiBody,
                    harga = hargaBody,
                    stok = stokBody,
                    gambar = gambarPart
                )
            } else {
                apiService_058.ubahKatalog_058(
                    id = id,
                    namaItem = namaBody,
                    kategori = kategoriBody,
                    spesifikasi = spesifikasiBody,
                    harga = hargaBody,
                    stok = stokBody,
                    gambar = gambarPart
                )
            }
        }
    }

    suspend fun hapusKatalog_058(id: Int): UiState_058<KatalogDeleteResponse_058> {
        return safeCall_058 { apiService_058.hapusKatalog_058(id) }
    }

    fun isLoggedIn_058(): Boolean = sessionManager_058.isLoggedIn_058()

    fun getRole_058(): String? = sessionManager_058.getRole_058()

    private suspend fun <T> safeCall_058(
        call: suspend () -> Response<BaseResponse_058<T>>
    ): UiState_058<T> {
        return try {
            val response_058 = call()
            val body_058 = response_058.body()
            if (response_058.isSuccessful && body_058?.status == true) {
                UiState_058.Success_058(body_058.data)
            } else {
                if (response_058.code() == 401) {
                    sessionManager_058.clearSession_058()
                }
                UiState_058.Error_058(errorMessage_058(response_058, body_058?.message))
            }
        } catch (e: Exception) {
            UiState_058.Error_058("Gagal terhubung ke server: ${e.localizedMessage}")
        }
    }

    private fun errorMessage_058(response_058: Response<*>, bodyMessage_058: String?): String {
        if (response_058.code() == 401) {
            return "Sesi Anda telah berakhir. Silakan login kembali."
        }
        if (!bodyMessage_058.isNullOrBlank()) return bodyMessage_058
        val raw_058 = response_058.errorBody()?.string()
        val parsed_058 = raw_058?.let {
            runCatching { JSONObject(it).optString("message") }.getOrNull()
        }
        return if (!parsed_058.isNullOrBlank()) parsed_058
        else "Terjadi kesalahan (${response_058.code()})"
    }
}
