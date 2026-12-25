package com.example.tubes_app.ui.pesanan

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.tubes_app.R
import com.example.tubes_app.data.model.Pesanan_066
import com.example.tubes_app.ui.auth.LoginActivity_058
import com.example.tubes_app.utils.FormatUtils_066
import com.example.tubes_app.utils.PesananViewModelFactory_066
import com.example.tubes_app.utils.UiState_058
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class DetailPesananActivity_066 : AppCompatActivity() {

    companion object {
        const val EXTRA_PESANAN_ID_066 = "extra_pesanan_id_066"
    }

    private val viewModel_066: PesananViewModel_066 by viewModels {
        PesananViewModelFactory_066(applicationContext)
    }

    private val statusOptions_066 = listOf("Menunggu", "Diproses", "Siap Diambil", "Selesai")

    private lateinit var tvHeader_066: TextView
    private lateinit var progressDetail_066: ProgressBar
    private lateinit var layoutDetailError_066: LinearLayout
    private lateinit var tvDetailError_066: TextView
    private lateinit var scrollDetail_066: ScrollView
    private lateinit var tvStatusBadge_066: TextView
    private lateinit var tvNama_066: TextView
    private lateinit var tvNoHp_066: TextView
    private lateinit var tvTanggal_066: TextView
    private lateinit var tvMetodeBayar_066: TextView
    private lateinit var containerItems_066: LinearLayout
    private lateinit var tvCatatan_066: TextView
    private lateinit var tvTotal_066: TextView
    private lateinit var cardDetailDokumen_066: LinearLayout
    private lateinit var tvDetailDokumenHeader_066: TextView
    private lateinit var containerDetailDokumen_066: LinearLayout
    private lateinit var tvNoImage_066: TextView
    private lateinit var ivGambar_066: ImageView
    private lateinit var btnPerbesar_066: LinearLayout
    private lateinit var btnUploadSusulan_066: LinearLayout
    private lateinit var cardAdminControl_066: LinearLayout
    private lateinit var spStatusAdmin_066: Spinner
    private lateinit var tvAdminLockedNote_066: TextView
    private lateinit var progressAdminAction_066: ProgressBar
    private lateinit var btnSimpanStatus_066: Button
    private lateinit var btnBatalkanPesanan_066: LinearLayout

    private var pesananId_066 = -1
    private var currentOrder_066: Pesanan_066? = null
    private var isAdmin_066 = false
    private var isLoadingAdminAction_066 = false

    private val uploadSusulanLauncher_066 = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri == null || pesananId_066 <= 0) return@registerForActivityResult
        val result = FormatUtils_066.prepareImageFromUri_066(this, uri)
        result.onSuccess { img ->
            viewModel_066.uploadGambarPesanan_066(pesananId_066, img.file, img.mimeType)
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
            startActivity(Intent(this, LoginActivity_058::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            finish()
            return
        }

        setContentView(R.layout.activity_detail_pesanan_066)

        pesananId_066 = intent.getIntExtra(EXTRA_PESANAN_ID_066, -1)
        isAdmin_066 = viewModel_066.getRole_066() == "admin"

        if (pesananId_066 <= 0) {
            Toast.makeText(this, "ID pesanan tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initViews_066()
        setupListeners_066()
        observeViewModel_066()

        viewModel_066.loadDetailPesanan_066(pesananId_066)
    }

    private fun initViews_066() {
        tvHeader_066 = findViewById(R.id.tvDetailHeader_066)
        progressDetail_066 = findViewById(R.id.progressDetail_066)
        layoutDetailError_066 = findViewById(R.id.layoutDetailError_066)
        tvDetailError_066 = findViewById(R.id.tvDetailError_066)
        scrollDetail_066 = findViewById(R.id.scrollDetail_066)
        tvStatusBadge_066 = findViewById(R.id.tvDetailStatusBadge_066)
        tvNama_066 = findViewById(R.id.tvDetailNama_066)
        tvNoHp_066 = findViewById(R.id.tvDetailNoHp_066)
        tvTanggal_066 = findViewById(R.id.tvDetailTanggal_066)
        tvMetodeBayar_066 = findViewById(R.id.tvDetailMetodeBayar_066)
        containerItems_066 = findViewById(R.id.containerDetailItems_066)
        tvCatatan_066 = findViewById(R.id.tvDetailCatatan_066)
        tvTotal_066 = findViewById(R.id.tvDetailTotal_066)
        cardDetailDokumen_066 = findViewById(R.id.cardDetailDokumen_066)
        tvDetailDokumenHeader_066 = findViewById(R.id.tvDetailDokumenHeader_066)
        containerDetailDokumen_066 = findViewById(R.id.containerDetailDokumen_066)
        tvNoImage_066 = findViewById(R.id.tvNoImage_066)
        ivGambar_066 = findViewById(R.id.ivDetailGambar_066)
        btnPerbesar_066 = findViewById(R.id.btnPerbesarGambar_066)
        btnUploadSusulan_066 = findViewById(R.id.btnUploadSusulan_066)
        cardAdminControl_066 = findViewById(R.id.cardAdminControl_066)
        spStatusAdmin_066 = findViewById(R.id.spStatusAdmin_066)
        tvAdminLockedNote_066 = findViewById(R.id.tvAdminLockedNote_066)
        progressAdminAction_066 = findViewById(R.id.progressAdminAction_066)
        btnSimpanStatus_066 = findViewById(R.id.btnSimpanStatus_066)
        btnBatalkanPesanan_066 = findViewById(R.id.btnBatalkanPesanan_066)

        val statusAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statusOptions_066)
            .apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spStatusAdmin_066.adapter = statusAdapter
    }

    private fun setupListeners_066() {
        findViewById<ImageButton>(R.id.btnBack_066).setOnClickListener { finish() }

        findViewById<Button>(R.id.btnDetailRetry_066).setOnClickListener {
            viewModel_066.loadDetailPesanan_066(pesananId_066)
        }

        btnPerbesar_066.setOnClickListener {
            val url = FormatUtils_066.buildImageUrl_066(currentOrder_066?.buktiPembayaran)
            if (!url.isNullOrBlank()) {
                showImageLightbox_066(url)
            }
        }

        ivGambar_066.setOnClickListener {
            val url = FormatUtils_066.buildImageUrl_066(currentOrder_066?.buktiPembayaran)
            if (!url.isNullOrBlank()) {
                showImageLightbox_066(url)
            }
        }

        btnUploadSusulan_066.setOnClickListener {
            uploadSusulanLauncher_066.launch("image/*")
        }

        btnSimpanStatus_066.setOnClickListener {
            if (isAdminActionLocked_066() || isLoadingAdminAction_066) return@setOnClickListener
            val chosenStatus = spStatusAdmin_066.selectedItem?.toString() ?: return@setOnClickListener
            viewModel_066.updateStatusPesanan_066(pesananId_066, chosenStatus)
        }

        btnBatalkanPesanan_066.setOnClickListener {
            if (isAdminActionLocked_066() || isLoadingAdminAction_066) return@setOnClickListener
            val kode = currentOrder_066?.kodePesanan ?: "#$pesananId_066"
            MaterialAlertDialogBuilder(this)
                .setTitle("Batalkan Pesanan")
                .setMessage("Yakin ingin membatalkan dan menghapus pesanan #$kode? Tindakan ini tidak dapat dibatalkan.")
                .setNegativeButton("Tidak", null)
                .setPositiveButton("Ya, Batalkan") { _, _ ->
                    viewModel_066.deletePesanan_066(pesananId_066)
                }
                .show()
        }
    }

    private fun observeViewModel_066() {
        viewModel_066.detailPesananState_066.observe(this) { state ->
            when (state) {
                is UiState_058.Loading_058 -> {
                    progressDetail_066.visibility = View.VISIBLE
                    layoutDetailError_066.visibility = View.GONE
                    scrollDetail_066.visibility = View.GONE
                }
                is UiState_058.Success_058 -> {
                    progressDetail_066.visibility = View.GONE
                    layoutDetailError_066.visibility = View.GONE
                    scrollDetail_066.visibility = View.VISIBLE
                    state.data?.let { bindOrderDetail_066(it) }
                }
                is UiState_058.Error_058 -> {
                    progressDetail_066.visibility = View.GONE
                    scrollDetail_066.visibility = View.GONE
                    if (!viewModel_066.isLoggedIn_066()) {
                        Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                        redirectToLogin_066()
                        return@observe
                    }
                    layoutDetailError_066.visibility = View.VISIBLE
                    tvDetailError_066.text = state.message
                }
            }
        }

        viewModel_066.updateStatusState_066.observe(this) { state ->
            when (state) {
                is UiState_058.Loading_058 -> setAdminActionsLoading_066(true)
                is UiState_058.Success_058 -> {
                    setAdminActionsLoading_066(false)
                    state.data?.let { bindOrderDetail_066(it) }
                    Toast.makeText(this, "Status pesanan berhasil diperbarui", Toast.LENGTH_SHORT).show()
                }
                is UiState_058.Error_058 -> {
                    setAdminActionsLoading_066(false)
                    if (!viewModel_066.isLoggedIn_066()) {
                        redirectToLogin_066()
                        return@observe
                    }
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        viewModel_066.deletePesananState_066.observe(this) { state ->
            when (state) {
                is UiState_058.Loading_058 -> setAdminActionsLoading_066(true)
                is UiState_058.Success_058 -> {
                    setAdminActionsLoading_066(false)
                    Toast.makeText(this, "Pesanan berhasil dibatalkan dan dihapus", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is UiState_058.Error_058 -> {
                    setAdminActionsLoading_066(false)
                    if (!viewModel_066.isLoggedIn_066()) {
                        redirectToLogin_066()
                        return@observe
                    }
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        viewModel_066.uploadGambarState_066.observe(this) { state ->
            when (state) {
                is UiState_058.Loading_058 -> {
                    progressDetail_066.visibility = View.VISIBLE
                    btnUploadSusulan_066.isEnabled = false
                }
                is UiState_058.Success_058 -> {
                    progressDetail_066.visibility = View.GONE
                    btnUploadSusulan_066.isEnabled = true
                    Toast.makeText(this, "Bukti pembayaran berhasil diunggah", Toast.LENGTH_SHORT).show()
                    viewModel_066.loadDetailPesanan_066(pesananId_066)
                }
                is UiState_058.Error_058 -> {
                    progressDetail_066.visibility = View.GONE
                    btnUploadSusulan_066.isEnabled = true
                    if (!viewModel_066.isLoggedIn_066()) {
                        redirectToLogin_066()
                        return@observe
                    }
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun bindOrderDetail_066(order: Pesanan_066) {
        currentOrder_066 = order
        tvHeader_066.text = "Detail Pesanan #${order.kodePesanan}"
        tvNama_066.text = order.namaPelanggan ?: "-"
        tvNoHp_066.text = order.noHpPelanggan ?: "-"
        tvTanggal_066.text = FormatUtils_066.formatTanggal_066(order.createdAt)
        tvMetodeBayar_066.text = order.metodePembayaran?.takeIf { it.isNotBlank() } ?: "Bayar di Toko"
        tvCatatan_066.text = order.catatan?.takeIf { it.isNotBlank() } ?: "Tidak ada catatan tambahan."
        tvTotal_066.text = FormatUtils_066.formatRupiah_066(order.totalHarga)

        styleStatusBadge_066(order.statusPesanan)

        // Render rincian item detail_pesanan
        containerItems_066.removeAllViews()
        val items = order.items.orEmpty()
        if (items.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "Rincian item tidak tersedia"
                setTextColor(ContextCompat.getColor(this@DetailPesananActivity_066, R.color.on_surface_variant_058))
                textSize = 13f
            }
            containerItems_066.addView(emptyTv)
        } else {
            items.forEach { item ->
                val rowLayout = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setPadding(0, 6, 0, 6)
                }
                val leftCol = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }
                val titleTv = TextView(this).apply {
                    text = "${item.namaItem} (${item.jumlah}x)"
                    setTextColor(ContextCompat.getColor(this@DetailPesananActivity_066, R.color.on_surface_058))
                    textSize = 14f
                }
                val specParts = mutableListOf(item.kategori)
                if (!item.ukuranKertas.isNullOrBlank()) specParts.add(item.ukuranKertas)
                if (!item.ketebalanKertas.isNullOrBlank()) specParts.add("${item.ketebalanKertas} gsm")
                specParts.add("${FormatUtils_066.formatRupiah_066(item.hargaSatuan)}/unit")
                val specTv = TextView(this).apply {
                    text = specParts.joinToString(" • ")
                    setTextColor(ContextCompat.getColor(this@DetailPesananActivity_066, R.color.on_surface_variant_058))
                    textSize = 12f
                }
                val priceTv = TextView(this).apply {
                    text = FormatUtils_066.formatRupiah_066(item.subtotal)
                    setTextColor(ContextCompat.getColor(this@DetailPesananActivity_066, R.color.on_surface_058))
                    textSize = 13f
                }
                leftCol.addView(titleTv)
                leftCol.addView(specTv)
                rowLayout.addView(leftCol)
                rowLayout.addView(priceTv)
                containerItems_066.addView(rowLayout)
            }
        }

        // File dokumen cetak dari tabel dokumen_pesanan (1:N)
        val docList = order.dokumen.orEmpty()
        containerDetailDokumen_066.removeAllViews()
        if (docList.isNotEmpty()) {
            cardDetailDokumen_066.visibility = View.VISIBLE
            tvDetailDokumenHeader_066.text = if (docList.size > 1) {
                "File Dokumen Cetak (${docList.size} file)"
            } else {
                "File Dokumen Cetak"
            }
            val density = resources.displayMetrics.density
            docList.forEachIndexed { index, doc ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                    setBackgroundResource(R.drawable.bg_card_058)
                    val pad = (10 * density).toInt()
                    setPadding(pad, pad, pad, pad)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        if (index > 0) topMargin = (8 * density).toInt()
                    }
                }
                val icon = ImageView(this).apply {
                    setImageResource(R.drawable.ic_doc_file_066)
                    val sz = (24 * density).toInt()
                    layoutParams = LinearLayout.LayoutParams(sz, sz)
                }
                val pageSuffix = doc.jumlahHalaman?.takeIf { it > 0 }?.let { " ($it hal)" } ?: ""
                val nameTv = TextView(this).apply {
                    text = "${index + 1}. ${doc.namaFile}$pageSuffix"
                    setTextColor(ContextCompat.getColor(this@DetailPesananActivity_066, R.color.on_surface_058))
                    textSize = 13f
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.MIDDLE
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                        marginStart = (10 * density).toInt()
                        marginEnd = (8 * density).toInt()
                    }
                }
                val openBtn = TextView(this).apply {
                    text = "Buka"
                    setTextColor(ContextCompat.getColor(this@DetailPesananActivity_066, R.color.primary_058))
                    textSize = 12f
                    setTypeface(null, android.graphics.Typeface.BOLD)
                    setBackgroundResource(R.drawable.bg_outline_primary_066)
                    val hPad = (12 * density).toInt()
                    val vPad = (6 * density).toInt()
                    setPadding(hPad, vPad, hPad, vPad)
                    setOnClickListener {
                        val docUrl = FormatUtils_066.buildImageUrl_066(doc.filePath)
                        if (!docUrl.isNullOrBlank()) {
                            runCatching {
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(docUrl)))
                            }.onFailure {
                                Toast.makeText(
                                    this@DetailPesananActivity_066,
                                    "Tidak ada aplikasi untuk membuka dokumen ini.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }
                row.addView(icon)
                row.addView(nameTv)
                row.addView(openBtn)
                containerDetailDokumen_066.addView(row)
            }
        } else {
            cardDetailDokumen_066.visibility = View.GONE
        }

        // Bukti pembayaran
        val imageUrl = FormatUtils_066.buildImageUrl_066(order.buktiPembayaran)
        if (!imageUrl.isNullOrBlank()) {
            tvNoImage_066.visibility = View.GONE
            ivGambar_066.visibility = View.VISIBLE
            btnPerbesar_066.visibility = View.VISIBLE
            Glide.with(this).load(imageUrl).centerCrop().into(ivGambar_066)
        } else {
            tvNoImage_066.visibility = View.VISIBLE
            ivGambar_066.visibility = View.GONE
            btnPerbesar_066.visibility = View.GONE
        }

        // Kontrol khusus role
        if (isAdmin_066) {
            cardAdminControl_066.visibility = View.VISIBLE
            btnUploadSusulan_066.visibility = View.GONE
            val idx = statusOptions_066.indexOf(order.statusPesanan)
            if (idx >= 0) spStatusAdmin_066.setSelection(idx)
        } else {
            cardAdminControl_066.visibility = View.GONE
            btnUploadSusulan_066.visibility = if (order.statusPesanan == "Menunggu") View.VISIBLE else View.GONE
        }
        perbaruiKontrolAdmin_066()
    }

    private fun isAdminActionLocked_066(): Boolean = currentOrder_066?.statusPesanan == "Selesai"

    private fun perbaruiKontrolAdmin_066() {
        val locked_066 = isAdminActionLocked_066()
        val enabled_066 = !isLoadingAdminAction_066 && !locked_066
        btnSimpanStatus_066.isEnabled = enabled_066
        spStatusAdmin_066.isEnabled = enabled_066
        btnBatalkanPesanan_066.isEnabled = enabled_066
        btnBatalkanPesanan_066.isClickable = enabled_066

        val actionAlpha_066 = if (enabled_066) 1f else 0.5f
        btnSimpanStatus_066.alpha = actionAlpha_066
        btnBatalkanPesanan_066.alpha = actionAlpha_066
        spStatusAdmin_066.alpha = if (locked_066) 0.6f else 1f
        if (::tvAdminLockedNote_066.isInitialized) {
            tvAdminLockedNote_066.visibility = if (locked_066) View.VISIBLE else View.GONE
        }
    }

    private fun styleStatusBadge_066(status: String) {
        when (status) {
            "Siap Diambil" -> {
                tvStatusBadge_066.setBackgroundResource(R.drawable.bg_badge_success_066)
                tvStatusBadge_066.setTextColor(ContextCompat.getColor(this, R.color.on_success_058))
                tvStatusBadge_066.text = "Siap Diambil"
            }
            "Diproses" -> {
                tvStatusBadge_066.setBackgroundResource(R.drawable.bg_badge_warning_066)
                tvStatusBadge_066.setTextColor(ContextCompat.getColor(this, R.color.on_warning_066))
                tvStatusBadge_066.text = "Diproses"
            }
            "Menunggu" -> {
                tvStatusBadge_066.setBackgroundResource(R.drawable.bg_badge_neutral_066)
                tvStatusBadge_066.setTextColor(ContextCompat.getColor(this, R.color.on_surface_variant_058))
                tvStatusBadge_066.text = "Menunggu"
            }
            else -> {
                tvStatusBadge_066.setBackgroundResource(R.drawable.bg_badge_neutral_066)
                tvStatusBadge_066.setTextColor(ContextCompat.getColor(this, R.color.on_surface_variant_058))
                tvStatusBadge_066.text = status
            }
        }
    }

    private fun setAdminActionsLoading_066(loading: Boolean) {
        isLoadingAdminAction_066 = loading
        progressAdminAction_066.visibility = if (loading) View.VISIBLE else View.GONE
        perbaruiKontrolAdmin_066()
    }

    private fun redirectToLogin_066() {
        startActivity(Intent(this, LoginActivity_058::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    private fun showImageLightbox_066(imageUrl: String) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_image_lightbox_066)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.92).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )
        val ivFull = dialog.findViewById<ImageView>(R.id.ivLightboxImage_066)
        val btnClose = dialog.findViewById<ImageButton>(R.id.btnCloseLightbox_066)
        Glide.with(this).load(imageUrl).fitCenter().into(ivFull)
        btnClose.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }
}
