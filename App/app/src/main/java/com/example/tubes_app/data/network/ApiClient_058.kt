package com.example.tubes_app.data.network

import android.content.Context
import com.example.tubes_app.data.local.SessionManager_058
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient_058 {

    private const val BASE_URL_058 = "http://10.50.238.3:3000/api/"

    fun getService_058(context: Context): ApiService_058 {
        val sessionManager_058 = SessionManager_058(context.applicationContext)

        val okHttpClient_058 = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor_058(sessionManager_058))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL_058)
            .client(okHttpClient_058)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService_058::class.java)
    }
}
