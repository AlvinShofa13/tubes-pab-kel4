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
    @SerializedName("ukuran_kertas") val ukuranKertas: String? = null,
    @SerializedName("ketebalan_kertas") val ketebalanKertas: String? = null,
    @SerializedName("harga_satuan") val hargaSatuan: Int,
    val jumlah: Int,
    val subtotal: Int
)

data class DokumenPesanan_066(
    val id: Int,
    @SerializedName("nama_file") val namaFile: String,
    @SerializedName("file_path") val filePath: String,
    @SerializedName("jumlah_halaman") val jumlahHalaman: Int? = null
)

data class Pesanan_066(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("kode_pesanan") val kodePesanan: String,
    @SerializedName("total_harga") val totalHarga: Int,
    @SerializedName("metode_pembayaran") val metodePembayaran: String? = null,
    @SerializedName("bukti_pembayaran") val buktiPembayaran: String? = null,
    val catatan: String? = null,
    @SerializedName("status_pesanan") val statusPesanan: String,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("nama_pelanggan") val namaPelanggan: String? = null,
    @SerializedName("email_pelanggan") val emailPelanggan: String? = null,
    @SerializedName("no_hp_pelanggan") val noHpPelanggan: String? = null,
    @SerializedName("ringkasan_item") val ringkasanItem: String? = null,
    val items: List<DetailPesananItem_066>? = null,
    val dokumen: List<DokumenPesanan_066>? = null
)

data class CreatePesananItemRequest_066(
    @SerializedName("katalog_id") val katalogId: Int,
    val jumlah: Int,
    @SerializedName("ukuran_kertas") val ukuranKertas: String? = null,
    @SerializedName("ketebalan_kertas") val ketebalanKertas: String? = null
)

data class CreatePesananRequest_066(
    @SerializedName("metode_pembayaran") val metodePembayaran: String = "Bayar di Toko",
    val catatan: String? = null,
    val items: List<CreatePesananItemRequest_066>,
    @SerializedName("ukuran_kertas") val ukuranKertas: String? = null,
    @SerializedName("ketebalan_kertas") val ketebalanKertas: String? = null
)

data class UploadGambarResponse_066(
    val id: Int,
    @SerializedName("kode_pesanan") val kodePesanan: String,
    @SerializedName("bukti_pembayaran") val buktiPembayaran: String
)

data class UpdateStatusRequest_066(
    @SerializedName("status_pesanan") val statusPesanan: String
)

data class DeletePesananResponse_066(
    val id: Int,
    @SerializedName("kode_pesanan") val kodePesanan: String
)
