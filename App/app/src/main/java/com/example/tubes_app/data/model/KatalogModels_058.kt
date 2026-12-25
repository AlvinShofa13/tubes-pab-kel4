package com.example.tubes_app.data.model

import com.google.gson.annotations.SerializedName

data class KatalogItem_058(
    val id: Int,
    @SerializedName("nama_item") val namaItem: String,
    val kategori: String,
    val spesifikasi: String,
    val harga: Int,
    val stok: Int,
    @SerializedName("gambar_url") val gambarUrl: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class KatalogDeleteResponse_058(
    val id: Int
)
