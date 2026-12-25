package com.example.tubes_app.data.repository

import com.example.tubes_app.data.local.SessionManager_058
import com.example.tubes_app.data.model.AuthResponse_058
import com.example.tubes_app.data.model.BaseResponse_058
import com.example.tubes_app.data.model.LoginRequest_058
import com.example.tubes_app.data.model.RegisterRequest_058
import com.example.tubes_app.data.model.UpdatePasswordRequest_058
import com.example.tubes_app.data.model.UpdateProfileRequest_058
import com.example.tubes_app.data.model.User_058
import com.example.tubes_app.data.network.ApiService_058
import com.example.tubes_app.utils.UiState_058
import org.json.JSONObject
import retrofit2.Response

/**
 * Satu-satunya pintu akses API Auth dan penyimpanan sesi.
 * View (Activity) tidak boleh memanggil ApiService atau SessionManager langsung.
 */
class AuthRepository_058(
    private val apiService_058: ApiService_058,
    private val sessionManager_058: SessionManager_058
) {

    suspend fun login_058(email: String, password: String): UiState_058<AuthResponse_058> {
        val state_058 = safeCall_058 {
            apiService_058.login_058(LoginRequest_058(email, password))
        }
        if (state_058 is UiState_058.Success_058) {
            state_058.data?.let { auth_058 ->
                sessionManager_058.saveSession_058(
                    token = auth_058.token,
                    userId = auth_058.user.id,
                    nama = auth_058.user.nama,
                    role = auth_058.user.role
                )
            }
        }
        return state_058
    }

    suspend fun register_058(
        nama: String,
        email: String,
        password: String,
        noHp: String
    ): UiState_058<User_058> {
        return safeCall_058 {
            apiService_058.register_058(RegisterRequest_058(nama, email, password, noHp))
        }
    }

    suspend fun getProfile_058(): UiState_058<User_058> {
        return safeCall_058 { apiService_058.getProfile_058() }
    }

    suspend fun updateProfile_058(
        nama: String,
        email: String,
        noHp: String
    ): UiState_058<User_058> {
        val state_058 = safeCall_058 {
            apiService_058.updateProfile_058(UpdateProfileRequest_058(nama, email, noHp))
        }
        if (state_058 is UiState_058.Success_058) {
            state_058.data?.let { sessionManager_058.updateNama_058(it.nama) }
        }
        return state_058
    }

    suspend fun updatePassword_058(
        passwordLama: String,
        passwordBaru: String
    ): UiState_058<Unit> {
        val state_058 = safeCall_058 {
            apiService_058.updatePassword_058(UpdatePasswordRequest_058(passwordLama, passwordBaru))
        }
        return when (state_058) {
            is UiState_058.Success_058 -> UiState_058.Success_058(Unit)
            is UiState_058.Error_058 -> state_058
            else -> UiState_058.Error_058("Gagal memperbarui password")
        }
    }

    suspend fun logout_058(): UiState_058<Unit> {
        try {
            apiService_058.logout_058()
        } catch (_: Exception) {
            // Sesi lokal tetap dibersihkan meskipun server tidak terjangkau
        }
        sessionManager_058.clearSession_058()
        return UiState_058.Success_058(Unit)
    }

    fun isLoggedIn_058(): Boolean = sessionManager_058.isLoggedIn_058()

    fun getRole_058(): String? = sessionManager_058.getRole_058()

    fun getNama_058(): String? = sessionManager_058.getNama_058()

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
        if (!bodyMessage_058.isNullOrBlank()) return bodyMessage_058
        val raw_058 = response_058.errorBody()?.string()
        val parsed_058 = raw_058?.let {
            runCatching { JSONObject(it).optString("message") }.getOrNull()
        }
        return if (!parsed_058.isNullOrBlank()) parsed_058
        else "Terjadi kesalahan (${response_058.code()})"
    }
}
