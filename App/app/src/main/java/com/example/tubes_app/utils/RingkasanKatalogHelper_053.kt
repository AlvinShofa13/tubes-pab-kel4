package com.example.tubes_app.utils

import com.example.tubes_app.data.model.KatalogItem_058

data class RingkasanKatalog_053(
    val totalItem_053: Int,
    val stokMenipis_053: Int,
    val stokHabis_053: Int
)

object RingkasanKatalogHelper_053 {

    const val BATAS_STOK_MENIPIS_053 = 10
    const val MAKS_PANJANG_TEKS_053 = 150
    private val KATEGORI_VALID_053 = setOf("ATK", "Printing", "Penjilidan")

    // Hitung total item, stok menipis (1..10), dan stok habis (<= 0) untuk ringkasan admin
    fun hitungRingkasan_053(daftarKatalog_053: List<KatalogItem_058>): RingkasanKatalog_053 {
        val total_053 = daftarKatalog_053.size
        val menipis_053 = daftarKatalog_053.count { it.stok in 1..BATAS_STOK_MENIPIS_053 }
        val habis_053 = daftarKatalog_053.count { it.stok <= 0 }
        return RingkasanKatalog_053(
            totalItem_053 = total_053,
            stokMenipis_053 = menipis_053,
            stokHabis_053 = habis_053
        )
    }

    // Validasi input form katalog admin agar selaras dengan aturan backend
    fun validasiInputKatalog_053(
        nama_053: String,
        kategori_053: String,
        spesifikasi_053: String,
        hargaTeks_053: String,
        stokTeks_053: String
    ): String? {
        if (nama_053.isEmpty() || spesifikasi_053.isEmpty() || hargaTeks_053.isEmpty() || stokTeks_053.isEmpty()) {
            return "Semua field wajib diisi"
        }
        if (nama_053.length > MAKS_PANJANG_TEKS_053) {
            return "Nama item maksimal 150 karakter"
        }
        if (kategori_053 !in KATEGORI_VALID_053) {
            return "Kategori tidak valid"
        }
        if (spesifikasi_053.length > MAKS_PANJANG_TEKS_053) {
            return "Spesifikasi maksimal 150 karakter"
        }
        val harga_053 = hargaTeks_053.toIntOrNull()
        if (harga_053 == null || harga_053 < 0) {
            return "Harga harus berupa angka tidak negatif"
        }
        val stok_053 = stokTeks_053.toIntOrNull()
        if (stok_053 == null || stok_053 < 0) {
            return "Stok harus berupa angka tidak negatif"
        }
        return null
    }
}
