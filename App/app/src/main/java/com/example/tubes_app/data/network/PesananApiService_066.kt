package com.example.tubes_app.data.network

import com.example.tubes_app.data.model.BaseResponse_058
import com.example.tubes_app.data.model.CreatePesananRequest_066
import com.example.tubes_app.data.model.DeletePesananResponse_066
import com.example.tubes_app.data.model.DokumenPesanan_066
import com.example.tubes_app.data.model.KatalogOpsi_066
import com.example.tubes_app.data.model.Pesanan_066
import com.example.tubes_app.data.model.UpdateStatusRequest_066
import com.example.tubes_app.data.model.UploadGambarResponse_066
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface PesananApiService_066 {

    @GET("pesanan/opsi-katalog")
    suspend fun getOpsiKatalog_066(): Response<BaseResponse_058<List<KatalogOpsi_066>>>

    @GET("pesanan")
    suspend fun getDaftarPesanan_066(
        @Query("status") status: String? = null
    ): Response<BaseResponse_058<List<Pesanan_066>>>

    @GET("pesanan/{id}")
    suspend fun getDetailPesanan_066(
        @Path("id") id: Int
    ): Response<BaseResponse_058<Pesanan_066>>

    @POST("pesanan")
    suspend fun createPesanan_066(
        @Body request: CreatePesananRequest_066
    ): Response<BaseResponse_058<Pesanan_066>>

    @Multipart
    @POST("pesanan/{id}/upload")
    suspend fun uploadGambarPesanan_066(
        @Path("id") id: Int,
        @Part gambar: MultipartBody.Part
    ): Response<BaseResponse_058<UploadGambarResponse_066>>

    @Multipart
    @POST("pesanan/{id}/upload-dokumen")
    suspend fun uploadDokumenPesanan_066(
        @Path("id") id: Int,
        @Part dokumen: MultipartBody.Part,
        @Part("nama_file") namaFile: RequestBody,
        @Part("jumlah_halaman") jumlahHalaman: RequestBody? = null
    ): Response<BaseResponse_058<DokumenPesanan_066>>

    @PUT("pesanan/{id}/status")
    suspend fun updateStatusPesanan_066(
        @Path("id") id: Int,
        @Body request: UpdateStatusRequest_066
    ): Response<BaseResponse_058<Pesanan_066>>

    @DELETE("pesanan/{id}")
    suspend fun deletePesanan_066(
        @Path("id") id: Int
    ): Response<BaseResponse_058<DeletePesananResponse_066>>
}
