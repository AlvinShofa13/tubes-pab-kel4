package com.example.tubes_app.ui.katalog

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.tubes_app.R
import com.example.tubes_app.data.model.KatalogItem_058
import com.example.tubes_app.ui.pesanan.BuatPesananActivity_066
import com.example.tubes_app.ui.pesanan.PesanAtkActivity_066
import com.example.tubes_app.ui.utils.CustomerNavUtils_058
import com.example.tubes_app.utils.DetailKatalogViewModelFactory_053
import com.example.tubes_app.utils.FormatUtils_066
import com.example.tubes_app.utils.RingkasanKatalogHelper_053
import com.example.tubes_app.utils.UiState_058

class DetailKatalogActivity_053 : AppCompatActivity() {

    companion object {
        const val EXTRA_ID_KATALOG_053 = "extra_id_katalog_053"
    }

    private val viewModel_053: DetailKatalogViewModel_053 by viewModels {
        DetailKatalogViewModelFactory_053(applicationContext)
    }

    private lateinit var progressDetail_053: ProgressBar
    private lateinit var layoutError_053: LinearLayout
    private lateinit var tvPesanError_053: TextView
    private lateinit var btnCobaLagi_053: Button
    private lateinit var scrollKonten_053: ScrollView
    private lateinit var layoutAksiBawah_053: LinearLayout
    private lateinit var ivGambar_053: ImageView
    private lateinit var tvKategori_053: TextView
    private lateinit var tvStatusStok_053: TextView
    private lateinit var tvNama_053: TextView
    private lateinit var tvHarga_053: TextView
    private lateinit var tvSpesifikasi_053: TextView
    private lateinit var tvJumlahStok_053: TextView
    private lateinit var btnPesan_053: Button

    private var idKatalog_053: Int = -1
    private var katalogAktif_053: KatalogItem_058? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        idKatalog_053 = intent.getIntExtra(EXTRA_ID_KATALOG_053, -1)
        if (idKatalog_053 <= 0) {
            Toast.makeText(this, "ID katalog tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContentView(R.layout.activity_detail_katalog_053)

        inisialisasiView_053()
        aturListener_053()
        amatiStateDetail_053()
        if (savedInstanceState == null) {
            viewModel_053.ambilDetailKatalog_053(idKatalog_053)
        }
    }

    private fun inisialisasiView_053() {
        progressDetail_053 = findViewById(R.id.progressDetailKatalog_053)
        layoutError_053 = findViewById(R.id.layoutErrorDetail_053)
        tvPesanError_053 = findViewById(R.id.tvPesanErrorDetail_053)
        btnCobaLagi_053 = findViewById(R.id.btnCobaLagiDetail_053)
        scrollKonten_053 = findViewById(R.id.scrollKontenDetail_053)
        layoutAksiBawah_053 = findViewById(R.id.layoutAksiBawahDetail_053)
        ivGambar_053 = findViewById(R.id.ivGambarDetail_053)
        tvKategori_053 = findViewById(R.id.tvKategoriDetail_053)
        tvStatusStok_053 = findViewById(R.id.tvStatusStokDetail_053)
        tvNama_053 = findViewById(R.id.tvNamaDetail_053)
        tvHarga_053 = findViewById(R.id.tvHargaDetail_053)
        tvSpesifikasi_053 = findViewById(R.id.tvSpesifikasiDetail_053)
        tvJumlahStok_053 = findViewById(R.id.tvJumlahStokDetail_053)
        btnPesan_053 = findViewById(R.id.btnPesanDetail_053)
    }

    private fun aturListener_053() {
        findViewById<ImageButton>(R.id.btnKembaliDetail_053).setOnClickListener { finish() }

        btnCobaLagi_053.setOnClickListener {
            viewModel_053.ambilDetailKatalog_053(idKatalog_053)
        }

        btnPesan_053.setOnClickListener {
            katalogAktif_053?.let { lanjutPesan_053(it) }
        }
    }

    private fun amatiStateDetail_053() {
        viewModel_053.detailKatalogState_053.observe(this) { state_053 ->
            when (state_053) {
                is UiState_058.Loading_058 -> tampilkanLoading_053()
                is UiState_058.Success_058 -> {
                    val dataKatalog_053 = state_053.data
                    if (dataKatalog_053 == null) {
                        tampilkanError_053("Data katalog tidak ditemukan")
                    } else {
                        tampilkanDetail_053(dataKatalog_053)
                    }
                }
                is UiState_058.Error_058 -> tampilkanError_053(state_053.message)
            }
        }
    }

    private fun tampilkanLoading_053() {
        progressDetail_053.visibility = View.VISIBLE
        layoutError_053.visibility = View.GONE
        scrollKonten_053.visibility = View.GONE
        layoutAksiBawah_053.visibility = View.GONE
    }

    private fun tampilkanError_053(pesan_053: String) {
        progressDetail_053.visibility = View.GONE
        layoutError_053.visibility = View.VISIBLE
        scrollKonten_053.visibility = View.GONE
        layoutAksiBawah_053.visibility = View.GONE
        tvPesanError_053.text = pesan_053
    }

    private fun tampilkanDetail_053(katalog_053: KatalogItem_058) {
        katalogAktif_053 = katalog_053
        progressDetail_053.visibility = View.GONE
        layoutError_053.visibility = View.GONE
        scrollKonten_053.visibility = View.VISIBLE
        layoutAksiBawah_053.visibility = View.VISIBLE

        tvNama_053.text = katalog_053.namaItem
        tvHarga_053.text = FormatUtils_066.formatRupiah_066(katalog_053.harga)
        tvSpesifikasi_053.text = katalog_053.spesifikasi

        tampilkanGambar_053(katalog_053.gambarUrl)
        aturBadgeKategori_053(katalog_053.kategori)
        aturTampilanStokDanTombol_053(katalog_053)
    }

    private fun tampilkanGambar_053(gambarUrl_053: String?) {
        val urlLengkap_053 = FormatUtils_066.buildImageUrl_066(gambarUrl_053)
        if (!urlLengkap_053.isNullOrBlank()) {
            ivGambar_053.setPadding(0, 0, 0, 0)
            ivGambar_053.scaleType = ImageView.ScaleType.CENTER_CROP
            Glide.with(this)
                .load(urlLengkap_053)
                .placeholder(R.drawable.ic_description_058)
                .error(R.drawable.ic_description_058)
                .centerCrop()
                .into(ivGambar_053)
        } else {
            val padPx_053 = (56 * resources.displayMetrics.density).toInt()
            ivGambar_053.setPadding(padPx_053, padPx_053, padPx_053, padPx_053)
            ivGambar_053.scaleType = ImageView.ScaleType.CENTER_INSIDE
            ivGambar_053.setImageResource(R.drawable.ic_description_058)
        }
    }

    private fun aturBadgeKategori_053(kategori_053: String) {
        val latar_053 = when (kategori_053) {
            "Printing" -> R.drawable.bg_badge_primary_058
            "Penjilidan" -> R.drawable.bg_badge_secondary_058
            else -> R.drawable.bg_badge_neutral_066
        }
        val warnaTeks_053 = when (kategori_053) {
            "Printing" -> R.color.on_primary_container_058
            "Penjilidan" -> R.color.on_secondary_container_058
            else -> R.color.on_surface_variant_058
        }
        tvKategori_053.text = kategori_053
        tvKategori_053.setBackgroundResource(latar_053)
        tvKategori_053.setTextColor(ContextCompat.getColor(this, warnaTeks_053))
    }

    private fun aturTampilanStokDanTombol_053(katalog_053: KatalogItem_058) {
        when {
            katalog_053.stok <= 0 -> {
                tvStatusStok_053.text = "Stok Habis"
                tvStatusStok_053.setBackgroundResource(R.drawable.bg_badge_primary_058)
                tvStatusStok_053.setTextColor(ContextCompat.getColor(this, R.color.error_058))
                tvJumlahStok_053.text = "0 (Habis)"
                btnPesan_053.isEnabled = false
                btnPesan_053.alpha = 0.5f
                btnPesan_053.text = "Stok Habis"
            }
            katalog_053.stok <= RingkasanKatalogHelper_053.BATAS_STOK_MENIPIS_053 -> {
                tvStatusStok_053.text = "Stok Menipis"
                tvStatusStok_053.setBackgroundResource(R.drawable.bg_badge_warning_066)
                tvStatusStok_053.setTextColor(ContextCompat.getColor(this, R.color.on_warning_066))
                tvJumlahStok_053.text = "${katalog_053.stok} tersisa"
                aturTombolPesanAktif_053(katalog_053.kategori)
            }
            else -> {
                tvStatusStok_053.text = "Stok Tersedia"
                tvStatusStok_053.setBackgroundResource(R.drawable.bg_badge_success_066)
                tvStatusStok_053.setTextColor(ContextCompat.getColor(this, R.color.on_success_058))
                tvJumlahStok_053.text = "${katalog_053.stok} tersedia"
                aturTombolPesanAktif_053(katalog_053.kategori)
            }
        }
    }

    private fun aturTombolPesanAktif_053(kategori_053: String) {
        btnPesan_053.isEnabled = true
        btnPesan_053.alpha = 1.0f
        btnPesan_053.text = if (kategori_053.equals("ATK", ignoreCase = true)) {
            "Pesan ATK Ini"
        } else {
            "Pesan Layanan Ini"
        }
    }

    // Arahkan pelanggan ke form ATK atau cetak sesuai kategori item
    private fun lanjutPesan_053(katalog_053: KatalogItem_058) {
        if (!viewModel_053.sudahLogin_053()) {
            CustomerNavUtils_058.bukaLogin_058(this)
            return
        }
        val intentTujuan_053 = if (katalog_053.kategori.equals("ATK", ignoreCase = true)) {
            Intent(this, PesanAtkActivity_066::class.java).apply {
                putExtra(PesanAtkActivity_066.EXTRA_ADD_KATALOG_ID_066, katalog_053.id)
            }
        } else {
            Intent(this, BuatPesananActivity_066::class.java).apply {
                putExtra(BuatPesananActivity_066.EXTRA_KATALOG_ID_066, katalog_053.id)
            }
        }
        startActivity(intentTujuan_053)
    }
}
