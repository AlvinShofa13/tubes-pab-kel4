package com.example.tubes_app.utils

import com.example.tubes_app.data.model.KatalogItem_058
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RingkasanKatalogHelperTest_053 {

    private fun buatContohKatalog_053(id_053: Int, stok_053: Int): KatalogItem_058 {
        return KatalogItem_058(
            id = id_053,
            namaItem = "Item $id_053",
            kategori = "ATK",
            spesifikasi = "Spesifikasi contoh",
            harga = 2500,
            stok = stok_053
        )
    }

    @Test
    fun hitungRingkasan_daftarKosong_semuaNol_053() {
        val hasil_053 = RingkasanKatalogHelper_053.hitungRingkasan_053(emptyList())
        assertEquals(0, hasil_053.totalItem_053)
        assertEquals(0, hasil_053.stokMenipis_053)
        assertEquals(0, hasil_053.stokHabis_053)
    }

    @Test
    fun hitungRingkasan_campuranStok_terhitungTepat_053() {
        val daftar_053 = listOf(
            buatContohKatalog_053(1, 50),
            buatContohKatalog_053(2, 11),
            buatContohKatalog_053(3, 10),
            buatContohKatalog_053(4, 1),
            buatContohKatalog_053(5, 0)
        )
        val hasil_053 = RingkasanKatalogHelper_053.hitungRingkasan_053(daftar_053)
        assertEquals(5, hasil_053.totalItem_053)
        assertEquals(2, hasil_053.stokMenipis_053)
        assertEquals(1, hasil_053.stokHabis_053)
    }

    @Test
    fun validasiInput_semuaValid_kembaliNull_053() {
        val error_053 = RingkasanKatalogHelper_053.validasiInputKatalog_053(
            nama_053 = "Print Warna A4",
            kategori_053 = "Printing",
            spesifikasi_053 = "HVS 80 gsm Full Color",
            hargaTeks_053 = "1500",
            stokTeks_053 = "100"
        )
        assertNull(error_053)
    }

    @Test
    fun validasiInput_fieldKosong_kembaliPesanWajibDiisi_053() {
        val error_053 = RingkasanKatalogHelper_053.validasiInputKatalog_053(
            nama_053 = "",
            kategori_053 = "ATK",
            spesifikasi_053 = "Tinta hitam",
            hargaTeks_053 = "3000",
            stokTeks_053 = "20"
        )
        assertEquals("Semua field wajib diisi", error_053)
    }

    @Test
    fun validasiInput_namaTerlaluPanjang_kembaliPesanBatasKarakter_053() {
        val namaPanjang_053 = "A".repeat(151)
        val error_053 = RingkasanKatalogHelper_053.validasiInputKatalog_053(
            nama_053 = namaPanjang_053,
            kategori_053 = "ATK",
            spesifikasi_053 = "Ukuran A4",
            hargaTeks_053 = "5000",
            stokTeks_053 = "10"
        )
        assertEquals("Nama item maksimal 150 karakter", error_053)
    }

    @Test
    fun validasiInput_kategoriTidakValid_kembaliPesanKategori_053() {
        val error_053 = RingkasanKatalogHelper_053.validasiInputKatalog_053(
            nama_053 = "Snack",
            kategori_053 = "Makanan",
            spesifikasi_053 = "Kemasan kecil",
            hargaTeks_053 = "2000",
            stokTeks_053 = "5"
        )
        assertEquals("Kategori tidak valid", error_053)
    }

    @Test
    fun validasiInput_hargaAtauStokNegatif_kembaliPesanAngka_053() {
        val errorHarga_053 = RingkasanKatalogHelper_053.validasiInputKatalog_053(
            nama_053 = "Jilid Spiral",
            kategori_053 = "Penjilidan",
            spesifikasi_053 = "Cover mika",
            hargaTeks_053 = "-500",
            stokTeks_053 = "10"
        )
        val errorStok_053 = RingkasanKatalogHelper_053.validasiInputKatalog_053(
            nama_053 = "Jilid Spiral",
            kategori_053 = "Penjilidan",
            spesifikasi_053 = "Cover mika",
            hargaTeks_053 = "12000",
            stokTeks_053 = "abc"
        )
        assertEquals("Harga harus berupa angka tidak negatif", errorHarga_053)
        assertEquals("Stok harus berupa angka tidak negatif", errorStok_053)
    }

    @Test
    fun validasiInput_hanyaSpasi_kembaliPesanWajibDiisi_053() {
        val error_053 = RingkasanKatalogHelper_053.validasiInputKatalog_053(
            nama_053 = "   ",
            kategori_053 = "ATK",
            spesifikasi_053 = "Kertas HVS",
            hargaTeks_053 = "1000",
            stokTeks_053 = "5"
        )
        assertEquals("Semua field wajib diisi", error_053)
    }

    @Test
    fun validasiInput_spesifikasiTerlaluPanjang_kembaliPesanBatasKarakter_053() {
        val spesifikasiPanjang_053 = "S".repeat(151)
        val error_053 = RingkasanKatalogHelper_053.validasiInputKatalog_053(
            nama_053 = "Print A3",
            kategori_053 = "Printing",
            spesifikasi_053 = spesifikasiPanjang_053,
            hargaTeks_053 = "5000",
            stokTeks_053 = "20"
        )
        assertEquals("Spesifikasi maksimal 150 karakter", error_053)
    }
}
