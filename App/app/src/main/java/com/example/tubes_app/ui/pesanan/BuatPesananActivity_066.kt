package com.example.tubes_app.ui.pesanan

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RadioGroup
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
import com.example.tubes_app.ui.utils.CustomerNavUtils_058
import com.example.tubes_app.utils.FormatUtils_066
import com.example.tubes_app.utils.PesananViewModelFactory_066
import com.example.tubes_app.utils.SelectedDocumentFile_066
import com.example.tubes_app.utils.SelectedImageFile_066
import com.example.tubes_app.utils.UiState_058

class BuatPesananActivity_066 : AppCompatActivity() {

    companion object {
        const val EXTRA_KATALOG_ID_066 = "extra_katalog_id_066"
    }

    private data class OpsiTarif_066(
        val kode: String,
        val label: String,
        val tambahanHarga: Int
    ) {
        fun displayLabel(): String {
            val extraText = if (tambahanHarga > 0) "+${FormatUtils_066.formatRupiah_066(tambahanHarga)}" else "+Rp 0"
            return "$label ($extraText)"
        }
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
    private lateinit var tvTarifPerLembar_066: TextView
    private lateinit var etCatatan_066: EditText
    private lateinit var tvRingkasanDokumen_066: TextView
    private lateinit var containerDokumenList_066: LinearLayout
    private lateinit var rgMetodeBayar_066: RadioGroup
    private lateinit var layoutInfoTransfer_066: LinearLayout
    private lateinit var layoutInfoQris_066: LinearLayout
    private lateinit var tvHintBuktiBayar_066: TextView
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

    private val daftarPrinting_066 = mutableListOf<KatalogOpsi_066>()
    private val daftarJilid_066 = mutableListOf<KatalogOpsi_066?>()
    private var jumlahPesanan_066 = 1
    private val selectedDocs_066 = mutableListOf<SelectedDocumentFile_066>()
    private var selectedImage_066: SelectedImageFile_066? = null
    private var preselectedKatalogId_066 = -1

    private val maxDokumen_066 = 10

    private val ukuranKertasOptions_066 = listOf(
        OpsiTarif_066("A5", "A5 (14.8 x 21 cm)", 0),
        OpsiTarif_066("A4", "A4 (21 x 29.7 cm)", 0),
        OpsiTarif_066("F4", "F4 / Folio (21.5 x 33 cm)", 200),
        OpsiTarif_066("A3", "A3 (29.7 x 42 cm)", 1500)
    )

    private val ketebalanOptions_066 = listOf(
        OpsiTarif_066("70", "70 gsm", 0),
        OpsiTarif_066("80", "80 gsm", 100),
        OpsiTarif_066("100", "100 gsm", 300),
        OpsiTarif_066("160", "160 gsm (Art Paper)", 1500),
        OpsiTarif_066("200", "200 gsm (Art Carton)", 2500)
    )

    private val pickDocumentLauncher_066 = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNullOrEmpty()) return@registerForActivityResult

        var addedCount = 0
        var lastError: String? = null
        for (uri in uris) {
            if (selectedDocs_066.size >= maxDokumen_066) {
                lastError = "Maksimal $maxDokumen_066 file dokumen per pesanan."
                break
            }
            val result_066 = FormatUtils_066.prepareDocumentFromUri_066(this, uri)
            result_066.onSuccess { doc ->
                selectedDocs_066.add(doc)
                addedCount++
            }.onFailure { err ->
                lastError = err.message ?: "Format dokumen tidak didukung. Gunakan PDF/DOCX/JPG/PNG."
            }
        }

        if (addedCount > 0) {
            renderSelectedDocs_066(autoUpdateCount = true)
        }
        if (lastError != null) {
            Toast.makeText(this, lastError, Toast.LENGTH_LONG).show()
        }
    }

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

    override fun onResume() {
        super.onResume()
        CustomerNavUtils_058.perbaruiStatusLogin_058(this)
    }

    private fun initViews_066() {
        spLayananUtama_066 = findViewById(R.id.spLayananUtama_066)
        tvInfoLayanan_066 = findViewById(R.id.tvInfoLayanan_066)
        spUkuranKertas_066 = findViewById(R.id.spUkuranKertas_066)
        spKetebalanKertas_066 = findViewById(R.id.spKetebalanKertas_066)
        spJenisJilid_066 = findViewById(R.id.spJenisJilid_066)
        tvJumlahCount_066 = findViewById(R.id.tvJumlahCount_066)
        tvTarifPerLembar_066 = findViewById(R.id.tvTarifPerLembar_066)
        etCatatan_066 = findViewById(R.id.etCatatanTambahan_066)
        tvRingkasanDokumen_066 = findViewById(R.id.tvRingkasanDokumen_066)
        containerDokumenList_066 = findViewById(R.id.containerDokumenList_066)
        rgMetodeBayar_066 = findViewById(R.id.rgMetodeBayar_066)
        layoutInfoTransfer_066 = findViewById(R.id.layoutInfoTransfer_066)
        layoutInfoQris_066 = findViewById(R.id.layoutInfoQris_066)
        tvHintBuktiBayar_066 = findViewById(R.id.tvHintBuktiBayar_066)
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
            ukuranKertasOptions_066.map { it.displayLabel() }
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spUkuranKertas_066.adapter = ukuranAdapter
        spUkuranKertas_066.setSelection(1) // default A4

        val ketebalanAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            ketebalanOptions_066.map { it.displayLabel() }
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spKetebalanKertas_066.adapter = ketebalanAdapter
        spKetebalanKertas_066.setSelection(1) // default 80 gsm
    }

    private fun setupListeners_066() {
        findViewById<ImageButton>(R.id.btnBack_066).setOnClickListener { finish() }

        CustomerNavUtils_058.setup_058(this, CustomerNavUtils_058.Tab_058.PESAN_CETAK)

        findViewById<TextView>(R.id.btnKePesanAtk_066).setOnClickListener {
            startActivity(Intent(this, PesanAtkActivity_066::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            })
        }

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
            val selectedMain = getSelectedPrintKatalog_066()
            val maxStok = selectedMain?.stok ?: 999
            if (jumlahPesanan_066 < maxStok) {
                jumlahPesanan_066++
                tvJumlahCount_066.text = jumlahPesanan_066.toString()
                updateEstimasiTotal_066()
            } else {
                Toast.makeText(this, "Stok tersedia hanya $maxStok", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<TextView>(R.id.btnPilihDokumen_066).setOnClickListener {
            if (selectedDocs_066.size >= maxDokumen_066) {
                Toast.makeText(this, "Maksimal $maxDokumen_066 file dokumen per pesanan.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            pickDocumentLauncher_066.launch(
                arrayOf(
                    "application/pdf",
                    "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "image/jpeg",
                    "image/png"
                )
            )
        }

        rgMetodeBayar_066.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbTransferBank_066 -> {
                    layoutInfoTransfer_066.visibility = View.VISIBLE
                    layoutInfoQris_066.visibility = View.GONE
                    tvHintBuktiBayar_066.text = "Unggah Bukti Transfer BCA (JPG/PNG, maks. 5 MB)"
                }
                R.id.rbQris_066 -> {
                    layoutInfoTransfer_066.visibility = View.GONE
                    layoutInfoQris_066.visibility = View.VISIBLE
                    tvHintBuktiBayar_066.text = "Unggah Bukti Pembayaran QRIS (JPG/PNG, maks. 5 MB)"
                }
                else -> {
                    layoutInfoTransfer_066.visibility = View.GONE
                    layoutInfoQris_066.visibility = View.GONE
                    tvHintBuktiBayar_066.text = "Lampiran Referensi Cetak — Opsional (JPG/PNG, maks. 5 MB)"
                }
            }
        }

        findViewById<TextView>(R.id.btnSalinRekening_066).setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("No. Rekening BCA", "1234567890"))
            Toast.makeText(this, "No. Rekening BCA 1234-5678-90 disalin", Toast.LENGTH_SHORT).show()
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
        spUkuranKertas_066.onItemSelectedListener = recalcListener
        spKetebalanKertas_066.onItemSelectedListener = recalcListener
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
                    btnKirimPesanan_066.isEnabled = daftarPrinting_066.isNotEmpty()
                }
                is UiState_058.Error_058 -> {
                    progressKatalog_066.visibility = View.GONE
                    if (!viewModel_066.isLoggedIn_066()) {
                        redirectToLogin_066()
                        return@observe
                    }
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
                    selectedDocs_066.forEach { it.file.delete() }
                    selectedDocs_066.clear()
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
                    if (!viewModel_066.isLoggedIn_066()) {
                        redirectToLogin_066()
                        return@observe
                    }
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun populateKatalogSpinners_066(list: List<KatalogOpsi_066>) {
        // Hanya kategori Printing (tanpa ATK & tanpa Penjilidan), nama dibersihkan dari label ukuran kertas
        daftarPrinting_066.clear()
        daftarPrinting_066.addAll(
            list.filter { it.kategori.equals("Printing", ignoreCase = true) }
        )

        val printLabels = daftarPrinting_066.map {
            val cleanName = FormatUtils_066.cleanPrintServiceName_066(it.namaItem)
            "$cleanName — ${FormatUtils_066.formatRupiah_066(it.harga)}/lbr"
        }
        val mainAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, printLabels)
            .apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spLayananUtama_066.adapter = mainAdapter

        if (preselectedKatalogId_066 > 0) {
            val idx = daftarPrinting_066.indexOfFirst { it.id == preselectedKatalogId_066 }
            if (idx >= 0) spLayananUtama_066.setSelection(idx)
        }

        // Opsi Penjilidan terpisah di card sendiri
        daftarJilid_066.clear()
        daftarJilid_066.add(null)
        val jilidLabels = mutableListOf("Tanpa Jilid")
        list.filter { it.kategori.equals("Penjilidan", ignoreCase = true) }.forEach {
            daftarJilid_066.add(it)
            jilidLabels.add("${it.namaItem} (+${FormatUtils_066.formatRupiah_066(it.harga)})")
        }
        val jilidAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, jilidLabels)
            .apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spJenisJilid_066.adapter = jilidAdapter

        updateSelectedLayananInfo_066()
        updateEstimasiTotal_066()
    }

    private fun getSelectedPrintKatalog_066(): KatalogOpsi_066? {
        val pos = spLayananUtama_066.selectedItemPosition
        return if (pos in daftarPrinting_066.indices) daftarPrinting_066[pos] else null
    }

    private fun getSelectedUkuran_066(): OpsiTarif_066 {
        val pos = spUkuranKertas_066.selectedItemPosition
        return if (pos in ukuranKertasOptions_066.indices) ukuranKertasOptions_066[pos] else ukuranKertasOptions_066[1]
    }

    private fun getSelectedKetebalan_066(): OpsiTarif_066 {
        val pos = spKetebalanKertas_066.selectedItemPosition
        return if (pos in ketebalanOptions_066.indices) ketebalanOptions_066[pos] else ketebalanOptions_066[1]
    }

    private fun getSelectedJilid_066(): KatalogOpsi_066? {
        val pos = spJenisJilid_066.selectedItemPosition
        return if (pos in daftarJilid_066.indices) daftarJilid_066[pos] else null
    }

    private fun updateSelectedLayananInfo_066() {
        val main = getSelectedPrintKatalog_066()
        if (main != null) {
            tvInfoLayanan_066.text = "Tarif dasar ${FormatUtils_066.formatRupiah_066(main.harga)}/lembar • Stok tersedia: ${main.stok}"
        } else {
            tvInfoLayanan_066.text = ""
        }
    }

    private fun updateEstimasiTotal_066() {
        val main = getSelectedPrintKatalog_066()
        val ukuran = getSelectedUkuran_066()
        val ketebalan = getSelectedKetebalan_066()
        val jilid = getSelectedJilid_066()

        val tarifPerLembar = (main?.harga ?: 0) + ukuran.tambahanHarga + ketebalan.tambahanHarga
        tvTarifPerLembar_066.text = "Tarif per lembar: ${FormatUtils_066.formatRupiah_066(tarifPerLembar)}"

        var total = tarifPerLembar * jumlahPesanan_066
        if (jilid != null) {
            total += jilid.harga
        }
        tvEstimasiTotal_066.text = FormatUtils_066.formatRupiah_066(total)
    }

    private fun submitPesanan_066() {
        val main = getSelectedPrintKatalog_066()
        if (main == null) {
            Toast.makeText(this, "Pilih jenis layanan print terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }
        if (jumlahPesanan_066 <= 0) {
            Toast.makeText(this, "Jumlah lembar/rangkap minimal 1", Toast.LENGTH_SHORT).show()
            return
        }
        if (main.stok < jumlahPesanan_066) {
            Toast.makeText(this, "Stok kertas/layanan tidak mencukupi (sisa ${main.stok})", Toast.LENGTH_SHORT).show()
            return
        }

        val jilid = getSelectedJilid_066()
        val ukuran = getSelectedUkuran_066()
        val ketebalan = getSelectedKetebalan_066()

        val items = mutableListOf(
            CreatePesananItemRequest_066(
                katalogId = main.id,
                jumlah = jumlahPesanan_066,
                ukuranKertas = ukuran.kode,
                ketebalanKertas = ketebalan.kode
            )
        )
        if (jilid != null) {
            if (jilid.stok < 1) {
                Toast.makeText(this, "Stok ${jilid.namaItem} sedang habis", Toast.LENGTH_SHORT).show()
                return
            }
            items.add(CreatePesananItemRequest_066(katalogId = jilid.id, jumlah = 1))
        }

        val metodeBayar = when (rgMetodeBayar_066.checkedRadioButtonId) {
            R.id.rbTransferBank_066 -> "Transfer Bank"
            R.id.rbQris_066 -> "QRIS"
            else -> "Bayar di Toko"
        }
        val catatanUser = etCatatan_066.text.toString().trim().takeIf { it.isNotEmpty() }

        viewModel_066.createPesanan_066(
            metodePembayaran = metodeBayar,
            catatan = catatanUser,
            items = items,
            ukuranKertas = ukuran.kode,
            ketebalanKertas = ketebalan.kode,
            docFiles = selectedDocs_066.toList(),
            imageFile = selectedImage_066?.file,
            imageMimeType = selectedImage_066?.mimeType
        )
    }

    private fun renderSelectedDocs_066(autoUpdateCount: Boolean) {
        containerDokumenList_066.removeAllViews()
        if (selectedDocs_066.isEmpty()) {
            tvRingkasanDokumen_066.visibility = View.GONE
            containerDokumenList_066.visibility = View.GONE
            return
        }

        tvRingkasanDokumen_066.visibility = View.VISIBLE
        containerDokumenList_066.visibility = View.VISIBLE

        val inflater = LayoutInflater.from(this)
        selectedDocs_066.forEachIndexed { index, doc ->
            val row = inflater.inflate(R.layout.item_dokumen_cetak_066, containerDokumenList_066, false)
            val tvName = row.findViewById<TextView>(R.id.tvItemDocName_066)
            val tvMeta = row.findViewById<TextView>(R.id.tvItemDocMeta_066)
            val btnRemove = row.findViewById<ImageButton>(R.id.btnItemDocRemove_066)

            val sizeText = FormatUtils_066.formatFileSize_066(doc.sizeBytes)
            tvName.text = "${index + 1}. ${doc.displayName}"
            tvMeta.text = if (doc.pageCount != null && doc.pageCount > 0) {
                "${doc.pageCount} halaman terdeteksi • $sizeText"
            } else {
                "Siap dicetak • $sizeText • Isi halaman manual"
            }

            btnRemove.setOnClickListener {
                doc.file.delete()
                selectedDocs_066.remove(doc)
                renderSelectedDocs_066(autoUpdateCount = true)
            }
            containerDokumenList_066.addView(row)
        }

        val totalDetectedPages = selectedDocs_066.mapNotNull { it.pageCount }.sum()
        val undetectedCount = selectedDocs_066.count { it.pageCount == null }

        tvRingkasanDokumen_066.text = buildString {
            append("${selectedDocs_066.size} file dokumen terpilih")
            if (totalDetectedPages > 0) {
                append(" • Total $totalDetectedPages halaman")
            }
            if (undetectedCount > 0) {
                append(" ($undetectedCount file hitung manual)")
            }
        }

        if (autoUpdateCount && totalDetectedPages > 0) {
            val maxStok = getSelectedPrintKatalog_066()?.stok?.takeIf { it > 0 } ?: 9999
            val appliedPages = totalDetectedPages.coerceAtMost(maxStok)
            jumlahPesanan_066 = appliedPages
            tvJumlahCount_066.text = jumlahPesanan_066.toString()
            updateEstimasiTotal_066()

            val toastMsg = if (appliedPages < totalDetectedPages) {
                "Total $totalDetectedPages halaman terdeteksi (dibatasi stok $maxStok lembar)"
            } else {
                "Total $totalDetectedPages halaman terdeteksi — jumlah lembar diperbarui"
            }
            Toast.makeText(this, toastMsg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun redirectToLogin_066() {
        startActivity(Intent(this, LoginActivity_058::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        selectedDocs_066.forEach { it.file.delete() }
        selectedDocs_066.clear()
        selectedImage_066?.file?.delete()
    }
}
