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

        return chain.proceed(requestBuilder.build())
    }
}
