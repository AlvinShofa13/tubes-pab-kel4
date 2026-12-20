package com.example.tubes_app.data.repository

import com.example.tubes_app.data.local.SessionManager_058
import com.example.tubes_app.data.model.BaseResponse_058
import com.example.tubes_app.data.model.CreatePesananItemRequest_066
import com.example.tubes_app.data.model.CreatePesananRequest_066
import com.example.tubes_app.data.model.DeletePesananResponse_066
import com.example.tubes_app.data.model.KatalogOpsi_066
import com.example.tubes_app.data.model.Pesanan_066
import com.example.tubes_app.data.model.UpdateStatusRequest_066
import com.example.tubes_app.data.model.UploadGambarResponse_066
import com.example.tubes_app.data.network.PesananApiService_066
import com.example.tubes_app.utils.UiState_058
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import retrofit2.Response
import java.io.File

class PesananRepository_066(
    private val apiService_066: PesananApiService_066,
    private val sessionManager_058: SessionManager_058
) {

    suspend fun getOpsiKatalog_066(): UiState_058<List<KatalogOpsi_066>> {
        return safeCall_066 { apiService_066.getOpsiKatalog_066() }
    }

    suspend fun getDaftarPesanan_066(status: String? = null): UiState_058<List<Pesanan_066>> {
        return safeCall_066 { apiService_066.getDaftarPesanan_066(status) }
    }

    suspend fun getDetailPesanan_066(pesananId: Int): UiState_058<Pesanan_066> {
        return safeCall_066 { apiService_066.getDetailPesanan_066(pesananId) }
    }

    suspend fun createPesananWithImage_066(
        catatanCetak: String,
        items: List<CreatePesananItemRequest_066>,
        imageFile: File?,
        mimeType: String?
    ): UiState_058<Pesanan_066> {
        val createResult_066 = safeCall_066 {
            apiService_066.createPesanan_066(CreatePesananRequest_066(catatanCetak, items))
        }

        if (createResult_066 !is UiState_058.Success_058 || createResult_066.data == null) {
            return createResult_066
        }

        val createdOrder_066 = createResult_066.data
        if (imageFile == null) {
            return createResult_066
        }

        val uploadResult_066 = uploadGambarPesanan_066(
            pesananId = createdOrder_066.id,
            imageFile = imageFile,
            mimeType = mimeType ?: "image/jpeg"
        )

        return when (uploadResult_066) {
            is UiState_058.Success_058 -> {
                UiState_058.Success_058(
                    createdOrder_066.copy(fileGambar = uploadResult_066.data?.fileGambar)
                )
            }
            is UiState_058.Error_058 -> {
                UiState_058.Error_058(
                    "Pesanan #${createdOrder_066.kodePesanan} tersimpan, tetapi unggah gambar gagal: ${uploadResult_066.message}"
                )
            }
            is UiState_058.Loading_058 -> createResult_066
        }
    }

    suspend fun uploadGambarPesanan_066(
        pesananId: Int,
        imageFile: File,
        mimeType: String = "image/jpeg"
    ): UiState_058<UploadGambarResponse_066> {
        return safeCall_066 {
            val requestBody_066 = imageFile.asRequestBody(mimeType.toMediaTypeOrNull())
            val multipart_066 = MultipartBody.Part.createFormData(
                "gambar",
                imageFile.name,
                requestBody_066
            )
            apiService_066.uploadGambarPesanan_066(pesananId, multipart_066)
        }
    }

    suspend fun updateStatusPesanan_066(
        pesananId: Int,
        statusPesanan: String
    ): UiState_058<Pesanan_066> {
        return safeCall_066 {
            apiService_066.updateStatusPesanan_066(
                pesananId,
                UpdateStatusRequest_066(statusPesanan)
            )
        }
    }

    suspend fun deletePesanan_066(pesananId: Int): UiState_058<DeletePesananResponse_066> {
        return safeCall_066 { apiService_066.deletePesanan_066(pesananId) }
    }

    fun isLoggedIn_066(): Boolean = sessionManager_058.isLoggedIn_058()

    fun getRole_066(): String? = sessionManager_058.getRole_058()

    fun getNama_066(): String? = sessionManager_058.getNama_058()

    private suspend fun <T> safeCall_066(
        call: suspend () -> Response<BaseResponse_058<T>>
    ): UiState_058<T> {
        return try {
            val response_066 = call()
            val body_066 = response_066.body()
            if (response_066.isSuccessful && body_066?.status == true) {
                UiState_058.Success_058(body_066.data)
            } else {
                UiState_058.Error_058(extractErrorMessage_066(response_066, body_066?.message))
            }
        } catch (e: Exception) {
            UiState_058.Error_058("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi lokal"}")
        }
    }

    private fun extractErrorMessage_066(response_066: Response<*>, bodyMessage_066: String?): String {
        if (!bodyMessage_066.isNullOrBlank()) return bodyMessage_066
        val raw_066 = response_066.errorBody()?.string()
        val parsed_066 = raw_066?.let {
            runCatching { JSONObject(it).optString("message") }.getOrNull()
        }
        return if (!parsed_066.isNullOrBlank()) parsed_066
        else "Terjadi kesalahan (${response_066.code()})"
    }
}
