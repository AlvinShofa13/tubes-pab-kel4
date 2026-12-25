package com.example.tubes_app.data.network

import com.example.tubes_app.data.model.AuthResponse_058
import com.example.tubes_app.data.model.BaseResponse_058
import com.example.tubes_app.data.model.LoginRequest_058
import com.example.tubes_app.data.model.RegisterRequest_058
import com.example.tubes_app.data.model.UpdatePasswordRequest_058
import com.example.tubes_app.data.model.UpdateProfileRequest_058
import com.example.tubes_app.data.model.User_058
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface ApiService_058 {

    @POST("register")
    suspend fun register_058(
        @Body request: RegisterRequest_058
    ): Response<BaseResponse_058<User_058>>

    @POST("login")
    suspend fun login_058(
        @Body request: LoginRequest_058
    ): Response<BaseResponse_058<AuthResponse_058>>

    @POST("logout")
    suspend fun logout_058(): Response<BaseResponse_058<Any?>>

    @GET("profile")
    suspend fun getProfile_058(): Response<BaseResponse_058<User_058>>

    @PUT("profile")
    suspend fun updateProfile_058(
        @Body request: UpdateProfileRequest_058
    ): Response<BaseResponse_058<User_058>>

    @PUT("profile/password")
    suspend fun updatePassword_058(
        @Body request: UpdatePasswordRequest_058
    ): Response<BaseResponse_058<Any?>>
}
