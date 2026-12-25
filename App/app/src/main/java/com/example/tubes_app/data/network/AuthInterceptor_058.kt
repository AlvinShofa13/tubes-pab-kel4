package com.example.tubes_app.data.network

import com.example.tubes_app.data.local.SessionManager_058
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor_058(private val sessionManager_058: SessionManager_058) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token_058 = sessionManager_058.getToken_058()

        val requestBuilder = originalRequest.newBuilder()
        if (!token_058.isNullOrEmpty()) {
            requestBuilder.addHeader("Authorization", "Bearer $token_058")
        }

        val response = chain.proceed(requestBuilder.build())
        if (response.code == 401 && !token_058.isNullOrEmpty()) {
            // Sesi kedaluwarsa/tidak valid: bersihkan token lokal agar UI diarahkan ulang ke Login.
            sessionManager_058.clearSession_058()
        }
        return response
    }
}
