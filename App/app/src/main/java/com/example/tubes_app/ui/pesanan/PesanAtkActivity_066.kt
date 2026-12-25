package com.example.tubes_app.ui.pesanan

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.tubes_app.R
import com.example.tubes_app.data.local.CartItemAtk_066
import com.example.tubes_app.data.local.KeranjangAtkManager_066
import com.example.tubes_app.data.model.CreatePesananItemRequest_066
import com.example.tubes_app.data.model.KatalogOpsi_066
import com.example.tubes_app.ui.auth.HomePelangganActivity_058
import com.example.tubes_app.ui.auth.LoginActivity_058
import com.example.tubes_app.ui.utils.CustomerNavUtils_058
import com.example.tubes_app.utils.FormatUtils_066
import com.example.tubes_app.utils.PesananViewModelFactory_066
import com.example.tubes_app.utils.SelectedImageFile_066
import com.example.tubes_app.utils.UiState_058

class PesanAtkActivity_066 : AppCompatActivity() {

    companion object {
        const val EXTRA_ADD_KATALOG_ID_066 = "extra_add_katalog_id_066"
    }

    private val viewModel_066: PesananViewModel_066 by viewModels {
        PesananViewModelFactory_066(applicationContext)
    }

    private lateinit var swipeRefreshAtk_066: SwipeRefreshLayout
    private lateinit var rvAtk_066: RecyclerView
    private lateinit var progressAtk_066: ProgressBar
    private lateinit var layoutAtkEmptyError_066: LinearLayout
    private lateinit var etCatatanAtk_066: EditText
    private lateinit var rgMetodeBayarAtk_066: RadioGroup
    private lateinit var layoutInfoTransferAtk_066: LinearLayout
    private lateinit var layoutInfoQrisAtk_066: LinearLayout
    private lateinit var tvBuktiBayarAtk_066: TextView
    private lateinit var btnPilihBuktiAtk_066: TextView
    private lateinit var tvAtkCartCount_066: TextView
    private lateinit var tvAtkCartTotal_066: TextView
    private lateinit var progressSubmitAtk_066: ProgressBar
    private lateinit var btnCheckoutAtk_066: Button

    private lateinit var adapter_066: AtkAdapter_066
    private var katalogAtkList_066: List<KatalogOpsi_066> = emptyList()
    private var cartItems_066: List<CartItemAtk_066> = emptyList()
    private var selectedImage_066: SelectedImageFile_066? = null
    private var pendingAddKatalogId_066 = -1

    private val pickImageLauncher_066 = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        FormatUtils_066.prepareImageFromUri_066(this, uri).onSuccess { img ->
            selectedImage_066?.file?.delete()
            selectedImage_066 = img
            tvBuktiBayarAtk_066.text = "Bukti: ${img.displayName}"
            btnPilihBuktiAtk_066.text = "Hapus"
        }.onFailure { err ->
            Toast.makeText(
                this,
                err.message ?: "Format gambar tidak didukung (JPG/PNG maks 5 MB).",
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

        setContentView(R.layout.activity_pesan_atk_066)
        pendingAddKatalogId_066 = intent.getIntExtra(EXTRA_ADD_KATALOG_ID_066, -1)

        initViews_066()
        setupListeners_066()
        observeViewModel_066()

        cartItems_066 = KeranjangAtkManager_066.getItems_066(this)
        renderCart_066()

        // Sinkronkan harga & stok terbaru produk ATK dari server
        viewModel_066.loadOpsiKatalog_066()
    }

    override fun onResume() {
        super.onResume()
        CustomerNavUtils_058.perbaruiStatusLogin_058(this)
        cartItems_066 = KeranjangAtkManager_066.getItems_066(this)
        renderCart_066()
    }

    private fun initViews_066() {
        swipeRefreshAtk_066 = findViewById(R.id.swipeRefreshAtk_066)
        rvAtk_066 = findViewById(R.id.rvAtk_066)
        progressAtk_066 = findViewById(R.id.progressAtk_066)
        layoutAtkEmptyError_066 = findViewById(R.id.layoutAtkEmptyError_066)
        etCatatanAtk_066 = findViewById(R.id.etCatatanAtk_066)
        rgMetodeBayarAtk_066 = findViewById(R.id.rgMetodeBayarAtk_066)
        layoutInfoTransferAtk_066 = findViewById(R.id.layoutInfoTransferAtk_066)
        layoutInfoQrisAtk_066 = findViewById(R.id.layoutInfoQrisAtk_066)
        tvBuktiBayarAtk_066 = findViewById(R.id.tvBuktiBayarAtk_066)
        btnPilihBuktiAtk_066 = findViewById(R.id.btnPilihBuktiAtk_066)
        tvAtkCartCount_066 = findViewById(R.id.tvAtkCartCount_066)
        tvAtkCartTotal_066 = findViewById(R.id.tvAtkCartTotal_066)
        progressSubmitAtk_066 = findViewById(R.id.progressSubmitAtk_066)
        btnCheckoutAtk_066 = findViewById(R.id.btnCheckoutAtk_066)

        adapter_066 = AtkAdapter_066(
            onQtyChanged_066 = { katalogId, newQty ->
                cartItems_066 = KeranjangAtkManager_066.ubahJumlah_066(this, katalogId, newQty)
                renderCart_066()
            },
            onRemoveItem_066 = { katalogId ->
                cartItems_066 = KeranjangAtkManager_066.hapusItem_066(this, katalogId)
                renderCart_066()
            }
        )
        rvAtk_066.layoutManager = LinearLayoutManager(this)
        rvAtk_066.adapter = adapter_066
    }

    private fun setupListeners_066() {
        findViewById<ImageButton>(R.id.btnBack_066).setOnClickListener { finish() }

        CustomerNavUtils_058.setup_058(this, CustomerNavUtils_058.Tab_058.PESAN_CETAK)

        findViewById<Button>(R.id.btnPilihProdukAtkEmpty_066).setOnClickListener {
            startActivity(Intent(this, HomePelangganActivity_058::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            })
            finish()
        }

        rgMetodeBayarAtk_066.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbAtkTransfer_066 -> {
                    layoutInfoTransferAtk_066.visibility = View.VISIBLE
                    layoutInfoQrisAtk_066.visibility = View.GONE
                    if (selectedImage_066 == null) {
                        tvBuktiBayarAtk_066.text = "Unggah bukti transfer BCA (opsional)"
                    }
                }
                R.id.rbAtkQris_066 -> {
                    layoutInfoTransferAtk_066.visibility = View.GONE
                    layoutInfoQrisAtk_066.visibility = View.VISIBLE
                    if (selectedImage_066 == null) {
                        tvBuktiBayarAtk_066.text = "Unggah bukti bayar QRIS (opsional)"
                    }
                }
                else -> {
                    layoutInfoTransferAtk_066.visibility = View.GONE
                    layoutInfoQrisAtk_066.visibility = View.GONE
                    if (selectedImage_066 == null) {
                        tvBuktiBayarAtk_066.text = "Bukti bayar: opsional"
                    }
                }
            }
        }

        findViewById<TextView>(R.id.btnSalinRekeningAtk_066).setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("No. Rekening BCA", "1234567890"))
            Toast.makeText(this, "No. Rekening BCA 1234-5678-90 disalin", Toast.LENGTH_SHORT).show()
        }

        swipeRefreshAtk_066.setOnRefreshListener {
            viewModel_066.loadOpsiKatalog_066()
        }

        btnPilihBuktiAtk_066.setOnClickListener {
            if (selectedImage_066 != null) {
                selectedImage_066?.file?.delete()
                selectedImage_066 = null
                tvBuktiBayarAtk_066.text = "Bukti bayar: opsional (bayar di toko / QRIS)"
                btnPilihBuktiAtk_066.text = "Lampirkan"
            } else {
                pickImageLauncher_066.launch("image/*")
            }
        }

        btnCheckoutAtk_066.setOnClickListener {
            submitAtkCheckout_066()
        }
    }

    private fun observeViewModel_066() {
        viewModel_066.opsiKatalogState_066.observe(this) { state ->
            when (state) {
                is UiState_058.Loading_058 -> {
                    if (!swipeRefreshAtk_066.isRefreshing && cartItems_066.isEmpty()) {
                        progressAtk_066.visibility = View.VISIBLE
                    }
                }
                is UiState_058.Success_058 -> {
                    progressAtk_066.visibility = View.GONE
                    swipeRefreshAtk_066.isRefreshing = false
                    katalogAtkList_066 = state.data.orEmpty()
                        .filter { it.kategori.equals("ATK", ignoreCase = true) }

                    // Jika dibuka dari Katalog Modul 2 dengan EXTRA_ADD_KATALOG_ID_066
                    if (pendingAddKatalogId_066 > 0) {
                        val target = katalogAtkList_066.firstOrNull { it.id == pendingAddKatalogId_066 }
                        if (target != null) {
                            KeranjangAtkManager_066.tambahItem_066(this, target, 1)
                            Toast.makeText(
                                this,
                                "${target.namaItem} ditambahkan ke keranjang",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        pendingAddKatalogId_066 = -1
                    }

                    cartItems_066 = KeranjangAtkManager_066.sinkronkanDariKatalog_066(
                        this,
                        katalogAtkList_066
                    )
                    renderCart_066()
                }
                is UiState_058.Error_058 -> {
                    progressAtk_066.visibility = View.GONE
                    swipeRefreshAtk_066.isRefreshing = false
                    if (!viewModel_066.isLoggedIn_066()) {
                        redirectToLogin_066()
                        return@observe
                    }
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel_066.createPesananState_066.observe(this) { state ->
            when (state) {
                is UiState_058.Loading_058 -> setCheckoutLoading_066(true)
                is UiState_058.Success_058 -> {
                    setCheckoutLoading_066(false)
                    selectedImage_066?.file?.delete()
                    selectedImage_066 = null
                    KeranjangAtkManager_066.kosongkan_066(this)
                    val kode = state.data?.kodePesanan ?: ""
                    Toast.makeText(
                        this,
                        "Pesanan ATK #$kode berhasil dibuat! Ambil pesanan Anda di toko.",
                        Toast.LENGTH_LONG
                    ).show()
                    startActivity(Intent(this, PesananSayaActivity_066::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    })
                    finish()
                }
                is UiState_058.Error_058 -> {
                    setCheckoutLoading_066(false)
                    if (!viewModel_066.isLoggedIn_066()) {
                        redirectToLogin_066()
                        return@observe
                    }
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun renderCart_066() {
        adapter_066.submitList_066(cartItems_066)

        if (cartItems_066.isEmpty()) {
            rvAtk_066.visibility = View.GONE
            layoutAtkEmptyError_066.visibility = View.VISIBLE
            tvAtkCartCount_066.text = "Keranjang kosong"
            tvAtkCartTotal_066.text = "Rp 0"
            btnCheckoutAtk_066.isEnabled = false
        } else {
            layoutAtkEmptyError_066.visibility = View.GONE
            rvAtk_066.visibility = View.VISIBLE

            val totalQty = cartItems_066.sumOf { it.jumlah }
            val totalHarga = cartItems_066.sumOf { it.harga * it.jumlah }
            tvAtkCartCount_066.text = "${cartItems_066.size} jenis • $totalQty barang"
            tvAtkCartTotal_066.text = FormatUtils_066.formatRupiah_066(totalHarga)
            btnCheckoutAtk_066.isEnabled = true
        }
    }

    private fun submitAtkCheckout_066() {
        if (cartItems_066.isEmpty()) {
            Toast.makeText(this, "Keranjang ATK masih kosong", Toast.LENGTH_SHORT).show()
            return
        }

        val items = cartItems_066.map {
            CreatePesananItemRequest_066(katalogId = it.katalogId, jumlah = it.jumlah)
        }

        val metodeBayar = when (rgMetodeBayarAtk_066.checkedRadioButtonId) {
            R.id.rbAtkTransfer_066 -> "Transfer Bank"
            R.id.rbAtkQris_066 -> "QRIS"
            else -> "Bayar di Toko"
        }

        val catatanTambahan = etCatatanAtk_066.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }

        viewModel_066.createPesanan_066(
            metodePembayaran = metodeBayar,
            catatan = catatanTambahan,
            items = items,
            imageFile = selectedImage_066?.file,
            imageMimeType = selectedImage_066?.mimeType
        )
    }

    private fun setCheckoutLoading_066(loading: Boolean) {
        progressSubmitAtk_066.visibility = if (loading) View.VISIBLE else View.GONE
        btnCheckoutAtk_066.isEnabled = !loading && cartItems_066.isNotEmpty()
        btnCheckoutAtk_066.text = if (loading) "Memproses..." else "Checkout ATK"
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
