package com.example.tubes_app.data.model

import com.google.gson.annotations.SerializedName

data class KatalogOpsi_066(
    val id: Int,
    @SerializedName("nama_item") val namaItem: String,
    val kategori: String,
    val spesifikasi: String,
    val harga: Int,
    val stok: Int,
    @SerializedName("gambar_url") val gambarUrl: String?
)

data class DetailPesananItem_066(
    val id: Int,
    @SerializedName("katalog_id") val katalogId: Int,
    @SerializedName("nama_item") val namaItem: String,
    val kategori: String,
    val spesifikasi: String,
    @SerializedName("harga_satuan") val hargaSatuan: Int,
    val jumlah: Int,
    val subtotal: Int
)

data class Pesanan_066(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("kode_pesanan") val kodePesanan: String,
    @SerializedName("total_harga") val totalHarga: Int,
    @SerializedName("catatan_cetak") val catatanCetak: String?,
    @SerializedName("file_gambar") val fileGambar: String?,
    @SerializedName("status_pesanan") val statusPesanan: String,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("nama_pelanggan") val namaPelanggan: String?,
    @SerializedName("email_pelanggan") val emailPelanggan: String?,
    @SerializedName("no_hp_pelanggan") val noHpPelanggan: String?,
    @SerializedName("ringkasan_item") val ringkasanItem: String?,
    val items: List<DetailPesananItem_066>?
)

data class CreatePesananItemRequest_066(
    @SerializedName("katalog_id") val katalogId: Int,
    val jumlah: Int
)

data class CreatePesananRequest_066(
    @SerializedName("catatan_cetak") val catatanCetak: String,
    val items: List<CreatePesananItemRequest_066>
)

data class UploadGambarResponse_066(
    val id: Int,
    @SerializedName("kode_pesanan") val kodePesanan: String,
    @SerializedName("file_gambar") val fileGambar: String
)

data class UpdateStatusRequest_066(
    @SerializedName("status_pesanan") val statusPesanan: String
)

data class DeletePesananResponse_066(
    val id: Int,
    @SerializedName("kode_pesanan") val kodePesanan: String
)
