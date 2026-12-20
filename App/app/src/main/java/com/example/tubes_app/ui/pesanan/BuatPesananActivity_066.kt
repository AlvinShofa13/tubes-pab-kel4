package com.example.tubes_app.ui.pesanan

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.tubes_app.R
import com.example.tubes_app.data.model.CreatePesananItemRequest_066
import com.example.tubes_app.data.model.KatalogOpsi_066
import com.example.tubes_app.ui.auth.LoginActivity_058
import com.example.tubes_app.utils.FormatUtils_066
import com.example.tubes_app.utils.PesananViewModelFactory_066
import com.example.tubes_app.utils.SelectedImageFile_066
import com.example.tubes_app.utils.UiState_058

class BuatPesananActivity_066 : AppCompatActivity() {

    companion object {
        const val EXTRA_KATALOG_ID_066 = "extra_katalog_id_066"
    }

    private val viewModel_066: PesananViewModel_066 by viewModels {
        PesananViewModelFactory_066(applicationContext)
    }

    private lateinit var spLayananUtama_066: Spinner
    private lateinit var tvInfoLayanan_066: TextView
    private lateinit var spUkuranKertas_066: Spinner
    private lateinit var spKetebalanKertas_066: Spinner
    private lateinit var spJenisJilid_066: Spinner
    private lateinit var tvJumlahCount_066: TextView
    private lateinit var etCatatan_066: EditText
    private lateinit var layoutPreviewGambar_066: LinearLayout
    private lateinit var ivPreviewGambar_066: ImageView
    private lateinit var tvNamaFileGambar_066: TextView
    private lateinit var tvUkuranFileGambar_066: TextView
    private lateinit var tvEstimasiTotal_066: TextView
    private lateinit var btnKirimPesanan_066: Button
    private lateinit var progressSubmit_066: ProgressBar
    private lateinit var progressKatalog_066: ProgressBar
    private lateinit var layoutKatalogError_066: LinearLayout
    private lateinit var tvKatalogError_066: TextView

    private val daftarKatalog_066 = mutableListOf<KatalogOpsi_066>()
    private val daftarJilid_066 = mutableListOf<KatalogOpsi_066?>()
    private var jumlahPesanan_066 = 1
    private var selectedImage_066: SelectedImageFile_066? = null
    private var preselectedKatalogId_066 = -1

    private val ukuranKertasOptions_066 = listOf(
        "A4 (21 x 29.7 cm)",
        "A5 (14.8 x 21 cm)",
        "F4 / Folio (21.5 x 33 cm)",
        "A3 (29.7 x 42 cm)"
    )

    private val ketebalanOptions_066 = listOf(
        "70 gsm",
        "80 gsm",
        "100 gsm",
        "160 gsm (Art Paper)",
        "200 gsm (Art Carton)"
    )

    private val pickImageLauncher_066 = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri == null) return@registerForActivityResult

        val result_066 = FormatUtils_066.prepareImageFromUri_066(this, uri)
        result_066.onSuccess { img ->
            selectedImage_066?.file?.delete()
            selectedImage_066 = img
            layoutPreviewGambar_066.visibility = View.VISIBLE
            tvNamaFileGambar_066.text = img.displayName
            tvUkuranFileGambar_066.text = "Siap dikirim • ${FormatUtils_066.formatFileSize_066(img.sizeBytes)}"
            Glide.with(this).load(img.file).centerCrop().into(ivPreviewGambar_066)
        }.onFailure { err ->
            Toast.makeText(
                this,
                err.message ?: "Format file tidak didukung. Gunakan JPG/PNG.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!viewModel_066.isLoggedIn_066()) {
            redirectToLogin_066()
            return
        }

        setContentView(R.layout.activity_buat_pesanan_066)
        preselectedKatalogId_066 = intent.getIntExtra(EXTRA_KATALOG_ID_066, -1)

        initViews_066()
        setupStaticSpinners_066()
        setupListeners_066()
        observeViewModel_066()

        viewModel_066.loadOpsiKatalog_066()
    }

    private fun initViews_066() {
        spLayananUtama_066 = findViewById(R.id.spLayananUtama_066)
        tvInfoLayanan_066 = findViewById(R.id.tvInfoLayanan_066)
        spUkuranKertas_066 = findViewById(R.id.spUkuranKertas_066)
        spKetebalanKertas_066 = findViewById(R.id.spKetebalanKertas_066)
        spJenisJilid_066 = findViewById(R.id.spJenisJilid_066)
        tvJumlahCount_066 = findViewById(R.id.tvJumlahCount_066)
        etCatatan_066 = findViewById(R.id.etCatatanTambahan_066)
        layoutPreviewGambar_066 = findViewById(R.id.layoutPreviewGambar_066)
        ivPreviewGambar_066 = findViewById(R.id.ivPreviewGambar_066)
        tvNamaFileGambar_066 = findViewById(R.id.tvNamaFileGambar_066)
        tvUkuranFileGambar_066 = findViewById(R.id.tvUkuranFileGambar_066)
        tvEstimasiTotal_066 = findViewById(R.id.tvEstimasiTotal_066)
        btnKirimPesanan_066 = findViewById(R.id.btnKirimPesanan_066)
        progressSubmit_066 = findViewById(R.id.progressSubmit_066)
        progressKatalog_066 = findViewById(R.id.progressKatalog_066)
        layoutKatalogError_066 = findViewById(R.id.layoutKatalogError_066)
        tvKatalogError_066 = findViewById(R.id.tvKatalogError_066)
    }

    private fun setupStaticSpinners_066() {
        val ukuranAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            ukuranKertasOptions_066
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spUkuranKertas_066.adapter = ukuranAdapter

        val ketebalanAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            ketebalanOptions_066
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spKetebalanKertas_066.adapter = ketebalanAdapter
        spKetebalanKertas_066.setSelection(1) // default 80 gsm
    }

    private fun setupListeners_066() {
        findViewById<ImageButton>(R.id.btnBack_066).setOnClickListener { finish() }

        findViewById<Button>(R.id.btnRetryKatalog_066).setOnClickListener {
            viewModel_066.loadOpsiKatalog_066()
        }

        findViewById<TextView>(R.id.btnMinusJumlah_066).setOnClickListener {
            if (jumlahPesanan_066 > 1) {
                jumlahPesanan_066--
                tvJumlahCount_066.text = jumlahPesanan_066.toString()
                updateEstimasiTotal_066()
            }
        }

        findViewById<TextView>(R.id.btnPlusJumlah_066).setOnClickListener {
            val selectedMain = getSelectedMainKatalog_066()
            val maxStok = selectedMain?.stok ?: 999
            if (jumlahPesanan_066 < maxStok) {
                jumlahPesanan_066++
                tvJumlahCount_066.text = jumlahPesanan_066.toString()
                updateEstimasiTotal_066()
            } else {
                Toast.makeText(this, "Stok tersedia hanya $maxStok", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<TextView>(R.id.btnPilihGambar_066).setOnClickListener {
            pickImageLauncher_066.launch("image/*")
        }

        findViewById<ImageButton>(R.id.btnHapusGambar_066).setOnClickListener {
            selectedImage_066?.file?.delete()
            selectedImage_066 = null
            layoutPreviewGambar_066.visibility = View.GONE
        }

        val recalcListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                updateSelectedLayananInfo_066()
                updateEstimasiTotal_066()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        spLayananUtama_066.onItemSelectedListener = recalcListener
        spJenisJilid_066.onItemSelectedListener = recalcListener

        btnKirimPesanan_066.setOnClickListener { submitPesanan_066() }
    }

    private fun observeViewModel_066() {
        viewModel_066.opsiKatalogState_066.observe(this) { state ->
            when (state) {
                is UiState_058.Loading_058 -> {
                    progressKatalog_066.visibility = View.VISIBLE
                    layoutKatalogError_066.visibility = View.GONE
                    btnKirimPesanan_066.isEnabled = false
                }
                is UiState_058.Success_058 -> {
                    progressKatalog_066.visibility = View.GONE
                    layoutKatalogError_066.visibility = View.GONE
                    populateKatalogSpinners_066(state.data.orEmpty())
                    btnKirimPesanan_066.isEnabled = daftarKatalog_066.isNotEmpty()
                }
                is UiState_058.Error_058 -> {
                    progressKatalog_066.visibility = View.GONE
                    layoutKatalogError_066.visibility = View.VISIBLE
                    tvKatalogError_066.text = state.message
                    btnKirimPesanan_066.isEnabled = false
                }
            }
        }

        viewModel_066.createPesananState_066.observe(this) { state ->
            when (state) {
                is UiState_058.Loading_058 -> {
                    progressSubmit_066.visibility = View.VISIBLE
                    btnKirimPesanan_066.isEnabled = false
                }
                is UiState_058.Success_058 -> {
                    progressSubmit_066.visibility = View.GONE
                    btnKirimPesanan_066.isEnabled = true
                    selectedImage_066?.file?.delete()
                    selectedImage_066 = null
                    val kode = state.data?.kodePesanan ?: ""
                    Toast.makeText(
                        this,
                        "Pesanan #$kode berhasil dikirim (Menunggu konfirmasi toko)",
                        Toast.LENGTH_LONG
                    ).show()
                    startActivity(Intent(this, PesananSayaActivity_066::class.java))
                    finish()
                }
                is UiState_058.Error_058 -> {
                    progressSubmit_066.visibility = View.GONE
                    btnKirimPesanan_066.isEnabled = true
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun populateKatalogSpinners_066(list: List<KatalogOpsi_066>) {
        daftarKatalog_066.clear()
        daftarKatalog_066.addAll(list)

        val mainLabels = daftarKatalog_066.map {
            "${it.namaItem} — ${FormatUtils_066.formatRupiah_066(it.harga)}"
        }
        val mainAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, mainLabels)
            .apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spLayananUtama_066.adapter = mainAdapter

        if (preselectedKatalogId_066 > 0) {
            val idx = daftarKatalog_066.indexOfFirst { it.id == preselectedKatalogId_066 }
            if (idx >= 0) spLayananUtama_066.setSelection(idx)
        }

        // Opsi penjilidan opsional diambil dari katalog kategori Penjilidan
        daftarJilid_066.clear()
        daftarJilid_066.add(null) // index 0 = Tanpa Jilid
        val jilidLabels = mutableListOf("Tanpa Jilid")
        daftarKatalog_066.filter { it.kategori.equals("Penjilidan", ignoreCase = true) }.forEach {
            daftarJilid_066.add(it)
            jilidLabels.add("${it.namaItem} (+${FormatUtils_066.formatRupiah_066(it.harga)})")
        }
        val jilidAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, jilidLabels)
            .apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spJenisJilid_066.adapter = jilidAdapter

        updateSelectedLayananInfo_066()
        updateEstimasiTotal_066()
    }

    private fun getSelectedMainKatalog_066(): KatalogOpsi_066? {
        val pos = spLayananUtama_066.selectedItemPosition
        return if (pos in daftarKatalog_066.indices) daftarKatalog_066[pos] else null
    }

    private fun getSelectedJilid_066(): KatalogOpsi_066? {
        val pos = spJenisJilid_066.selectedItemPosition
        return if (pos in daftarJilid_066.indices) daftarJilid_066[pos] else null
    }

    private fun updateSelectedLayananInfo_066() {
        val main = getSelectedMainKatalog_066()
        if (main != null) {
            tvInfoLayanan_066.text = "${main.kategori} • ${main.spesifikasi} • Stok: ${main.stok}"
        } else {
            tvInfoLayanan_066.text = ""
        }
    }

    private fun updateEstimasiTotal_066() {
        val main = getSelectedMainKatalog_066()
        val jilid = getSelectedJilid_066()

        var total = 0
        if (main != null) {
            total += main.harga * jumlahPesanan_066
        }
        if (jilid != null && jilid.id != main?.id) {
            total += jilid.harga
        }
        tvEstimasiTotal_066.text = FormatUtils_066.formatRupiah_066(total)
    }

    private fun submitPesanan_066() {
        val main = getSelectedMainKatalog_066()
        if (main == null) {
            Toast.makeText(this, "Pilih layanan atau produk ATK terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }
        if (jumlahPesanan_066 <= 0) {
            Toast.makeText(this, "Jumlah pesanan minimal 1", Toast.LENGTH_SHORT).show()
            return
        }
        if (main.stok < jumlahPesanan_066) {
            Toast.makeText(this, "Stok ${main.namaItem} tidak mencukupi (sisa ${main.stok})", Toast.LENGTH_SHORT).show()
            return
        }

        val jilid = getSelectedJilid_066()
        val items = mutableListOf(
            CreatePesananItemRequest_066(katalogId = main.id, jumlah = jumlahPesanan_066)
        )
        if (jilid != null && jilid.id != main.id) {
            if (jilid.stok < 1) {
                Toast.makeText(this, "Stok ${jilid.namaItem} sedang habis", Toast.LENGTH_SHORT).show()
                return
            }
            items.add(CreatePesananItemRequest_066(katalogId = jilid.id, jumlah = 1))
        }

        val ukuran = spUkuranKertas_066.selectedItem?.toString().orEmpty()
        val ketebalan = spKetebalanKertas_066.selectedItem?.toString().orEmpty()
        val jilidLabel = jilid?.namaItem ?: "Tanpa Jilid"
        val catatanUser = etCatatan_066.text.toString().trim()

        val catatanGabungan = buildString {
            append("Ukuran: $ukuran | Ketebalan: $ketebalan | Jilid: $jilidLabel")
            if (catatanUser.isNotEmpty()) {
                append(" | Catatan: $catatanUser")
            }
        }

        viewModel_066.createPesanan_066(
            catatanCetak = catatanGabungan,
            items = items,
            imageFile = selectedImage_066?.file,
            mimeType = selectedImage_066?.mimeType
        )
    }

    private fun redirectToLogin_066() {
        startActivity(Intent(this, LoginActivity_058::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        selectedImage_066?.file?.delete()
    }
}
