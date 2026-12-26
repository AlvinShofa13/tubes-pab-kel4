package com.example.tubes_app.ui.katalog

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.WindowManager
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
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.bumptech.glide.Glide
import com.example.tubes_app.R
import com.example.tubes_app.data.model.KatalogItem_058
import com.example.tubes_app.ui.auth.LoginActivity_058
import com.example.tubes_app.utils.FormatUtils_066
import com.example.tubes_app.utils.KatalogViewModelFactory_058
import com.example.tubes_app.utils.RingkasanKatalogHelper_053
import com.example.tubes_app.utils.SelectedImageFile_066
import com.example.tubes_app.utils.UiState_058
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class KelolaKatalogAdminActivity_058 : AppCompatActivity() {

    private val viewModel_058: KatalogViewModel_058 by viewModels {
        KatalogViewModelFactory_058(applicationContext)
    }

    private lateinit var etSearch_058: EditText
    private lateinit var swipeRefresh_058: SwipeRefreshLayout
    private lateinit var rvKatalog_058: RecyclerView
    private lateinit var progressKatalog_058: ProgressBar
    private lateinit var layoutEmptyError_058: LinearLayout
    private lateinit var tvEmptyTitle_058: TextView
    private lateinit var tvEmptyDesc_058: TextView
    private lateinit var btnRetry_058: Button
    private lateinit var tvTotalKatalog_053: TextView
    private lateinit var tvStokMenipis_053: TextView
    private lateinit var tvStokHabis_053: TextView
    private lateinit var adapter_058: KatalogAdminAdapter_058
    private lateinit var chipMap_058: Map<String?, TextView>

    private var selectedKategori_058: String? = null
    private var currentList_058: List<KatalogItem_058> = emptyList()
    private var isErrorState_058 = false

    private var dialogForm_058: Dialog? = null
    private var editingItem_058: KatalogItem_058? = null
    private var selectedFormImage_058: SelectedImageFile_066? = null
    private var isSavingForm_058 = false

    private val searchHandler_058 = Handler(Looper.getMainLooper())
    private val searchRunnable_058 = Runnable {
        viewModel_058.loadKatalog_058(
            search = etSearch_058.text?.toString()?.trim(),
            kategori = selectedKategori_058
        )
    }

    private val pickImageLauncher_058 = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri_058 ->
        if (uri_058 == null) return@registerForActivityResult
        val result_058 = FormatUtils_066.prepareImageFromUri_066(this, uri_058)
        result_058.onSuccess { img_058 ->
            selectedFormImage_058?.file?.delete()
            selectedFormImage_058 = img_058
            dialogForm_058?.let { dialog_058 ->
                if (dialog_058.isShowing) {
                    val preview_058 = dialog_058.findViewById<ImageView>(R.id.ivFormGambarPreview_058)
                    val tvNama_058 = dialog_058.findViewById<TextView>(R.id.tvFormGambarNama_058)
                    val btnHapus_058 = dialog_058.findViewById<TextView>(R.id.btnFormHapusGambar_058)
                    preview_058.setPadding(0, 0, 0, 0)
                    preview_058.scaleType = ImageView.ScaleType.CENTER_CROP
                    Glide.with(this).load(img_058.file).centerCrop().into(preview_058)
                    tvNama_058.text = img_058.displayName
                    btnHapus_058.visibility = View.VISIBLE
                }
            }
        }.onFailure { err_058 ->
            Toast.makeText(
                this,
                err_058.message ?: "Format gambar tidak didukung. Gunakan JPG/PNG maks 5 MB.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!viewModel_058.isLoggedIn_058()) {
            redirectToLogin_058()
            return
        }
        if (viewModel_058.getRole_058() != "admin") {
            Toast.makeText(this, "Halaman khusus Admin Fotocopy Rangkuti", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContentView(R.layout.activity_kelola_katalog_admin_058)

        initViews_058()
        setupListeners_058()
        observeViewModel_058()
    }

    override fun onResume() {
        super.onResume()
        if (::etSearch_058.isInitialized && viewModel_058.isLoggedIn_058()) {
            viewModel_058.loadKatalog_058(
                search = etSearch_058.text?.toString()?.trim(),
                kategori = selectedKategori_058
            )
        }
    }

    private fun initViews_058() {
        etSearch_058 = findViewById(R.id.etSearchAdminKatalog_058)
        swipeRefresh_058 = findViewById(R.id.swipeRefreshAdminKatalog_058)
        rvKatalog_058 = findViewById(R.id.rvAdminKatalog_058)
        progressKatalog_058 = findViewById(R.id.progressAdminKatalog_058)
        layoutEmptyError_058 = findViewById(R.id.layoutAdminKatalogEmpty_058)
        tvEmptyTitle_058 = findViewById(R.id.tvAdminKatalogEmptyTitle_058)
        tvEmptyDesc_058 = findViewById(R.id.tvAdminKatalogEmptyDesc_058)
        btnRetry_058 = findViewById(R.id.btnAdminKatalogRetry_058)
        tvTotalKatalog_053 = findViewById(R.id.tvTotalKatalogAdmin_053)
        tvStokMenipis_053 = findViewById(R.id.tvStokMenipisAdmin_053)
        tvStokHabis_053 = findViewById(R.id.tvStokHabisAdmin_053)

        chipMap_058 = mapOf(
            null to findViewById(R.id.chipAdminSemua_058),
            "ATK" to findViewById(R.id.chipAdminAtk_058),
            "Printing" to findViewById(R.id.chipAdminPrinting_058),
            "Penjilidan" to findViewById(R.id.chipAdminPenjilidan_058)
        )

        adapter_058 = KatalogAdminAdapter_058(
            onEdit_058 = { item_058 -> bukaFormDialog_058(item_058) },
            onDelete_058 = { item_058 -> konfirmasiHapus_058(item_058) }
        )
        rvKatalog_058.layoutManager = LinearLayoutManager(this)
        rvKatalog_058.adapter = adapter_058
    }

    private fun setupListeners_058() {
        findViewById<ImageButton>(R.id.btnBack_058).setOnClickListener { finish() }

        findViewById<Button>(R.id.btnTambahKatalog_058).setOnClickListener {
            bukaFormDialog_058(null)
        }

        etSearch_058.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                searchHandler_058.removeCallbacks(searchRunnable_058)
                searchHandler_058.postDelayed(searchRunnable_058, 350)
            }
        })

        chipMap_058.forEach { (kategori_058, chipView_058) ->
            chipView_058.setOnClickListener { pilihKategori_058(kategori_058) }
        }

        swipeRefresh_058.setOnRefreshListener {
            viewModel_058.loadKatalog_058(
                search = etSearch_058.text?.toString()?.trim(),
                kategori = selectedKategori_058
            )
        }

        btnRetry_058.setOnClickListener {
            viewModel_058.loadKatalog_058(
                search = etSearch_058.text?.toString()?.trim(),
                kategori = selectedKategori_058
            )
        }
    }

    private fun observeViewModel_058() {
        viewModel_058.daftarKatalogState_058.observe(this) { state_058 ->
            when (state_058) {
                is UiState_058.Loading_058 -> {
                    if (!swipeRefresh_058.isRefreshing) {
                        progressKatalog_058.visibility = View.VISIBLE
                    }
                    layoutEmptyError_058.visibility = View.GONE
                }
                is UiState_058.Success_058 -> {
                    progressKatalog_058.visibility = View.GONE
                    swipeRefresh_058.isRefreshing = false
                    isErrorState_058 = false
                    currentList_058 = state_058.data.orEmpty()
                    renderList_058()
                }
                is UiState_058.Error_058 -> {
                    progressKatalog_058.visibility = View.GONE
                    swipeRefresh_058.isRefreshing = false
                    isErrorState_058 = true
                    if (!viewModel_058.isLoggedIn_058()) {
                        Toast.makeText(this, state_058.message, Toast.LENGTH_SHORT).show()
                        redirectToLogin_058()
                        return@observe
                    }
                    rvKatalog_058.visibility = View.GONE
                    layoutEmptyError_058.visibility = View.VISIBLE
                    tvEmptyTitle_058.text = "Gagal Memuat Katalog"
                    tvEmptyDesc_058.text = state_058.message
                    btnRetry_058.visibility = View.VISIBLE
                }
            }
        }

        viewModel_058.simpanKatalogState_058.observe(this) { state_058 ->
            when (state_058) {
                is UiState_058.Loading_058 -> setFormLoading_058(true)
                is UiState_058.Success_058 -> {
                    setFormLoading_058(false)
                    dialogForm_058?.dismiss()
                    dialogForm_058 = null
                    editingItem_058 = null
                    selectedFormImage_058?.file?.delete()
                    selectedFormImage_058 = null
                    Toast.makeText(this, "Item katalog berhasil disimpan", Toast.LENGTH_SHORT).show()
                    viewModel_058.loadKatalog_058(
                        search = etSearch_058.text?.toString()?.trim(),
                        kategori = selectedKategori_058
                    )
                }
                is UiState_058.Error_058 -> {
                    setFormLoading_058(false)
                    if (!viewModel_058.isLoggedIn_058()) {
                        dialogForm_058?.dismiss()
                        Toast.makeText(this, state_058.message, Toast.LENGTH_SHORT).show()
                        redirectToLogin_058()
                        return@observe
                    }
                    Toast.makeText(this, state_058.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        viewModel_058.hapusKatalogState_058.observe(this) { state_058 ->
            when (state_058) {
                is UiState_058.Loading_058 -> {
                    progressKatalog_058.visibility = View.VISIBLE
                }
                is UiState_058.Success_058 -> {
                    progressKatalog_058.visibility = View.GONE
                    Toast.makeText(this, "Item katalog berhasil dihapus", Toast.LENGTH_SHORT).show()
                    viewModel_058.loadKatalog_058(
                        search = etSearch_058.text?.toString()?.trim(),
                        kategori = selectedKategori_058
                    )
                }
                is UiState_058.Error_058 -> {
                    progressKatalog_058.visibility = View.GONE
                    if (!viewModel_058.isLoggedIn_058()) {
                        Toast.makeText(this, state_058.message, Toast.LENGTH_SHORT).show()
                        redirectToLogin_058()
                        return@observe
                    }
                    Toast.makeText(this, state_058.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun renderList_058() {
        perbaruiRingkasanKatalog_053()
        if (currentList_058.isEmpty()) {
            rvKatalog_058.visibility = View.GONE
            layoutEmptyError_058.visibility = View.VISIBLE
            tvEmptyTitle_058.text = if (etSearch_058.text.isNullOrBlank()) {
                "Belum Ada Item Katalog"
            } else {
                "Item Katalog Tidak Ditemukan"
            }
            tvEmptyDesc_058.text = if (etSearch_058.text.isNullOrBlank()) {
                "Tekan tombol Tambah Item untuk membuat layanan baru."
            } else {
                "Coba kata kunci lain atau ubah filter kategori."
            }
            btnRetry_058.visibility = View.GONE
        } else {
            layoutEmptyError_058.visibility = View.GONE
            rvKatalog_058.visibility = View.VISIBLE
            adapter_058.submitList_058(currentList_058)
        }
    }

    private fun perbaruiRingkasanKatalog_053() {
        val ringkasan_053 = RingkasanKatalogHelper_053.hitungRingkasan_053(currentList_058)
        tvTotalKatalog_053.text = ringkasan_053.totalItem_053.toString()
        tvStokMenipis_053.text = ringkasan_053.stokMenipis_053.toString()
        tvStokHabis_053.text = ringkasan_053.stokHabis_053.toString()
    }

    private fun pilihKategori_058(kategori_058: String?) {
        selectedKategori_058 = kategori_058
        val activeBg_058 = ContextCompat.getDrawable(this, R.drawable.bg_chip_active_066)
        val inactiveBg_058 = ContextCompat.getDrawable(this, R.drawable.bg_chip_inactive_066)
        val activeText_058 = ContextCompat.getColor(this, R.color.on_primary_058)
        val inactiveText_058 = ContextCompat.getColor(this, R.color.on_surface_variant_058)
        chipMap_058.forEach { (value_058, view_058) ->
            val active_058 = value_058 == kategori_058
            view_058.background = if (active_058) activeBg_058 else inactiveBg_058
            view_058.setTextColor(if (active_058) activeText_058 else inactiveText_058)
        }
        viewModel_058.loadKatalog_058(
            search = etSearch_058.text?.toString()?.trim(),
            kategori = selectedKategori_058
        )
    }

    private fun bukaFormDialog_058(existing_058: KatalogItem_058?) {
        editingItem_058 = existing_058
        selectedFormImage_058?.file?.delete()
        selectedFormImage_058 = null
        isSavingForm_058 = false

        val dialog_058 = Dialog(this)
        dialog_058.setContentView(R.layout.dialog_katalog_form_058)
        dialog_058.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.94).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )
        dialogForm_058 = dialog_058

        val tvTitle_058 = dialog_058.findViewById<TextView>(R.id.tvFormKatalogTitle_058)
        val etNama_058 = dialog_058.findViewById<EditText>(R.id.etFormNama_058)
        val spKategori_058 = dialog_058.findViewById<Spinner>(R.id.spFormKategori_058)
        val etSpesifikasi_058 = dialog_058.findViewById<EditText>(R.id.etFormSpesifikasi_058)
        val etHarga_058 = dialog_058.findViewById<EditText>(R.id.etFormHarga_058)
        val etStok_058 = dialog_058.findViewById<EditText>(R.id.etFormStok_058)
        val ivPreview_058 = dialog_058.findViewById<ImageView>(R.id.ivFormGambarPreview_058)
        val tvGambarNama_058 = dialog_058.findViewById<TextView>(R.id.tvFormGambarNama_058)
        val btnPilihGambar_058 = dialog_058.findViewById<TextView>(R.id.btnFormPilihGambar_058)
        val btnHapusGambar_058 = dialog_058.findViewById<TextView>(R.id.btnFormHapusGambar_058)
        val btnBatal_058 = dialog_058.findViewById<Button>(R.id.btnFormBatal_058)
        val btnSimpan_058 = dialog_058.findViewById<Button>(R.id.btnFormSimpan_058)

        val kategoriOptions_058 = listOf("ATK", "Printing", "Penjilidan")
        val spinnerAdapter_058 = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            kategoriOptions_058
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spKategori_058.adapter = spinnerAdapter_058

        if (existing_058 == null) {
            tvTitle_058.text = "Tambah Item Katalog"
            tvGambarNama_058.text = "Belum ada gambar dipilih"
        } else {
            tvTitle_058.text = "Edit Item Katalog"
            etNama_058.setText(existing_058.namaItem)
            etSpesifikasi_058.setText(existing_058.spesifikasi)
            etHarga_058.setText(existing_058.harga.toString())
            etStok_058.setText(existing_058.stok.toString())
            val idx_058 = kategoriOptions_058.indexOf(existing_058.kategori)
            if (idx_058 >= 0) spKategori_058.setSelection(idx_058)

            val existingUrl_058 = FormatUtils_066.buildImageUrl_066(existing_058.gambarUrl)
            if (!existingUrl_058.isNullOrBlank()) {
                ivPreview_058.setPadding(0, 0, 0, 0)
                ivPreview_058.scaleType = ImageView.ScaleType.CENTER_CROP
                Glide.with(this)
                    .load(existingUrl_058)
                    .placeholder(R.drawable.ic_print_058)
                    .error(R.drawable.ic_print_058)
                    .centerCrop()
                    .into(ivPreview_058)
                tvGambarNama_058.text = "Gambar saat ini — pilih gambar baru untuk mengganti"
            } else {
                tvGambarNama_058.text = "Belum ada gambar"
            }
        }

        btnPilihGambar_058.setOnClickListener {
            pickImageLauncher_058.launch("image/*")
        }

        btnHapusGambar_058.setOnClickListener {
            selectedFormImage_058?.file?.delete()
            selectedFormImage_058 = null
            btnHapusGambar_058.visibility = View.GONE
            tvGambarNama_058.text = "Belum ada gambar dipilih"
            ivPreview_058.setPadding(30, 30, 30, 30)
            ivPreview_058.scaleType = ImageView.ScaleType.CENTER_INSIDE
            ivPreview_058.setImageResource(R.drawable.ic_print_058)
        }

        btnBatal_058.setOnClickListener { dialog_058.dismiss() }

        btnSimpan_058.setOnClickListener {
            val nama_058 = etNama_058.text?.toString()?.trim().orEmpty()
            val kategori_058 = spKategori_058.selectedItem?.toString().orEmpty()
            val spesifikasi_058 = etSpesifikasi_058.text?.toString()?.trim().orEmpty()
            val hargaRaw_058 = etHarga_058.text?.toString()?.trim().orEmpty()
            val stokRaw_058 = etStok_058.text?.toString()?.trim().orEmpty()

            val pesanValidasi_053 = RingkasanKatalogHelper_053.validasiInputKatalog_053(
                nama_053 = nama_058,
                kategori_053 = kategori_058,
                spesifikasi_053 = spesifikasi_058,
                hargaTeks_053 = hargaRaw_058,
                stokTeks_053 = stokRaw_058
            )
            if (pesanValidasi_053 != null) {
                Toast.makeText(this, pesanValidasi_053, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel_058.simpanKatalog_058(
                id = existing_058?.id,
                namaItem = nama_058,
                kategori = kategori_058,
                spesifikasi = spesifikasi_058,
                harga = hargaRaw_058.toInt(),
                stok = stokRaw_058.toInt(),
                gambar = selectedFormImage_058
            )
        }

        dialog_058.setOnDismissListener {
            if (!isSavingForm_058) {
                selectedFormImage_058?.file?.delete()
                selectedFormImage_058 = null
            }
            if (dialogForm_058 === dialog_058) {
                dialogForm_058 = null
            }
        }

        dialog_058.show()
    }

    private fun setFormLoading_058(loading: Boolean) {
        isSavingForm_058 = loading
        val dialog_058 = dialogForm_058 ?: return
        dialog_058.findViewById<ProgressBar>(R.id.progressFormKatalog_058).visibility =
            if (loading) View.VISIBLE else View.GONE
        dialog_058.findViewById<Button>(R.id.btnFormSimpan_058).isEnabled = !loading
        dialog_058.findViewById<Button>(R.id.btnFormBatal_058).isEnabled = !loading
    }

    private fun konfirmasiHapus_058(item_058: KatalogItem_058) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Item Katalog")
            .setMessage("Yakin ingin menghapus \"${item_058.namaItem}\"? Item yang sudah dipakai pada pesanan tidak dapat dihapus.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewModel_058.hapusKatalog_058(item_058.id)
            }
            .show()
    }

    private fun redirectToLogin_058() {
        startActivity(Intent(this, LoginActivity_058::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    override fun onDestroy() {
        searchHandler_058.removeCallbacks(searchRunnable_058)
        dialogForm_058?.dismiss()
        dialogForm_058 = null
        super.onDestroy()
    }
}
