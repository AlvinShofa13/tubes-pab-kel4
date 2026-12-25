package com.example.tubes_app.data.network

import com.example.tubes_app.data.model.BaseResponse_058
import com.example.tubes_app.data.model.KatalogDeleteResponse_058
import com.example.tubes_app.data.model.KatalogItem_058
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface KatalogApiService_058 {

    @GET("katalog")
    suspend fun getDaftarKatalog_058(
        @Query("search") search: String? = null,
        @Query("kategori") kategori: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<BaseResponse_058<List<KatalogItem_058>>>

    @GET("katalog/{id}")
    suspend fun getDetailKatalog_058(
        @Path("id") id: Int
    ): Response<BaseResponse_058<KatalogItem_058>>

    @Multipart
    @POST("katalog")
    suspend fun tambahKatalog_058(
        @Part("nama_item") namaItem: RequestBody,
        @Part("kategori") kategori: RequestBody,
        @Part("spesifikasi") spesifikasi: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("stok") stok: RequestBody,
        @Part gambar: MultipartBody.Part? = null
    ): Response<BaseResponse_058<KatalogItem_058>>

    @Multipart
    @PUT("katalog/{id}")
    suspend fun ubahKatalog_058(
        @Path("id") id: Int,
        @Part("nama_item") namaItem: RequestBody,
        @Part("kategori") kategori: RequestBody,
        @Part("spesifikasi") spesifikasi: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("stok") stok: RequestBody,
        @Part gambar: MultipartBody.Part? = null
    ): Response<BaseResponse_058<KatalogItem_058>>

    @DELETE("katalog/{id}")
    suspend fun hapusKatalog_058(
        @Path("id") id: Int
    ): Response<BaseResponse_058<KatalogDeleteResponse_058>>
}
