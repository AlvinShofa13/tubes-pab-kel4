package com.example.tubes_app.data.network

import android.content.Context
import com.example.tubes_app.BuildConfig
import com.example.tubes_app.data.local.SessionManager_058
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object PesananApiClient_066 {

    fun getService_066(context: Context): PesananApiService_066 {
        val sessionManager_058 = SessionManager_058(context.applicationContext)

        val okHttpClient_066 = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor_058(sessionManager_058))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient_066)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PesananApiService_066::class.java)
    }
}
