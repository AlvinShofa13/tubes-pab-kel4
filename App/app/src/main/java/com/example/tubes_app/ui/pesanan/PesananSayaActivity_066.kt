package com.example.tubes_app.ui.pesanan

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.tubes_app.R
import com.example.tubes_app.data.model.Pesanan_066
import com.example.tubes_app.ui.auth.LoginActivity_058
import com.example.tubes_app.ui.utils.CustomerNavUtils_058
import com.example.tubes_app.utils.PesananViewModelFactory_066
import com.example.tubes_app.utils.UiState_058
import com.example.tubes_app.utils.WhatsAppUtils_058

class PesananSayaActivity_066 : AppCompatActivity() {

    private val viewModel_066: PesananViewModel_066 by viewModels {
        PesananViewModelFactory_066(applicationContext)
    }

    private lateinit var tvTabAktif_066: TextView
    private lateinit var tvTabSelesai_066: TextView
    private lateinit var indicatorAktif_066: View
    private lateinit var indicatorSelesai_066: View
    private lateinit var swipeRefresh_066: SwipeRefreshLayout
    private lateinit var rvPesanan_066: RecyclerView
    private lateinit var progressLoading_066: ProgressBar
    private lateinit var layoutEmptyError_066: LinearLayout
    private lateinit var tvEmptyTitle_066: TextView
    private lateinit var tvEmptyDesc_066: TextView
    private lateinit var btnEmptyAction_066: Button

    private lateinit var adapter_066: PesananAdapter_066
    private var allOrders_066: List<Pesanan_066> = emptyList()
    private var isTabAktif_066 = true
    private var isErrorState_066 = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!viewModel_066.isLoggedIn_066()) {
            startActivity(Intent(this, LoginActivity_058::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            finish()
            return
        }

        setContentView(R.layout.activity_pesanan_saya_066)

        initViews_066()
        setupListeners_066()
        observeViewModel_066()
    }

    override fun onResume() {
        super.onResume()
        CustomerNavUtils_058.perbaruiStatusLogin_058(this)
        viewModel_066.loadDaftarPesanan_066()
    }

    private fun initViews_066() {
        tvTabAktif_066 = findViewById(R.id.tvTabAktif_066)
        tvTabSelesai_066 = findViewById(R.id.tvTabSelesai_066)
        indicatorAktif_066 = findViewById(R.id.indicatorAktif_066)
        indicatorSelesai_066 = findViewById(R.id.indicatorSelesai_066)
        swipeRefresh_066 = findViewById(R.id.swipeRefresh_066)
        rvPesanan_066 = findViewById(R.id.rvPesananSaya_066)
        progressLoading_066 = findViewById(R.id.progressLoading_066)
        layoutEmptyError_066 = findViewById(R.id.layoutEmptyError_066)
        tvEmptyTitle_066 = findViewById(R.id.tvEmptyErrorTitle_066)
        tvEmptyDesc_066 = findViewById(R.id.tvEmptyErrorDesc_066)
        btnEmptyAction_066 = findViewById(R.id.btnEmptyAction_066)

        adapter_066 = PesananAdapter_066(
            isAdminMode_066 = false,
            onWhatsAppClick_066 = { pesanan ->
                WhatsAppUtils_058.bukaChatToko_058(this, pesanan.kodePesanan)
            }
        ) { pesanan ->
            startActivity(Intent(this, DetailPesananActivity_066::class.java).apply {
                putExtra(DetailPesananActivity_066.EXTRA_PESANAN_ID_066, pesanan.id)
            })
        }
        rvPesanan_066.layoutManager = LinearLayoutManager(this)
        rvPesanan_066.adapter = adapter_066
    }

    private fun setupListeners_066() {
        CustomerNavUtils_058.setup_058(this, CustomerNavUtils_058.Tab_058.RIWAYAT)

        findViewById<LinearLayout>(R.id.tabAktif_066).setOnClickListener {
            switchTab_066(aktif = true)
        }
        findViewById<LinearLayout>(R.id.tabSelesai_066).setOnClickListener {
            switchTab_066(aktif = false)
        }

        swipeRefresh_066.setOnRefreshListener {
            viewModel_066.loadDaftarPesanan_066()
        }

        btnEmptyAction_066.setOnClickListener {
            if (isErrorState_066) {
                viewModel_066.loadDaftarPesanan_066()
            } else {
                startActivity(Intent(this, BuatPesananActivity_066::class.java))
            }
        }

    }

    private fun observeViewModel_066() {
        viewModel_066.daftarPesananState_066.observe(this) { state ->
            when (state) {
                is UiState_058.Loading_058 -> {
                    if (!swipeRefresh_066.isRefreshing) {
                        progressLoading_066.visibility = View.VISIBLE
                    }
                    layoutEmptyError_066.visibility = View.GONE
                }
                is UiState_058.Success_058 -> {
                    progressLoading_066.visibility = View.GONE
                    swipeRefresh_066.isRefreshing = false
                    isErrorState_066 = false
                    allOrders_066 = state.data.orEmpty()
                    renderCurrentTab_066()
                }
                is UiState_058.Error_058 -> {
                    progressLoading_066.visibility = View.GONE
                    swipeRefresh_066.isRefreshing = false
                    if (!viewModel_066.isLoggedIn_066()) {
                        Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                        redirectToLogin_066()
                        return@observe
                    }
                    isErrorState_066 = true
                    rvPesanan_066.visibility = View.GONE
                    layoutEmptyError_066.visibility = View.VISIBLE
                    tvEmptyTitle_066.text = "Gagal Memuat Pesanan"
                    tvEmptyDesc_066.text = state.message
                    btnEmptyAction_066.text = "Coba Lagi"
                }
            }
        }
    }

    private fun switchTab_066(aktif: Boolean) {
        isTabAktif_066 = aktif
        val primaryColor = ContextCompat.getColor(this, R.color.primary_058)
        val mutedColor = ContextCompat.getColor(this, R.color.on_surface_variant_058)
        val transparent = ContextCompat.getColor(this, android.R.color.transparent)

        if (aktif) {
            tvTabAktif_066.setTextColor(primaryColor)
            indicatorAktif_066.setBackgroundColor(primaryColor)
            tvTabSelesai_066.setTextColor(mutedColor)
            indicatorSelesai_066.setBackgroundColor(transparent)
        } else {
            tvTabSelesai_066.setTextColor(primaryColor)
            indicatorSelesai_066.setBackgroundColor(primaryColor)
            tvTabAktif_066.setTextColor(mutedColor)
            indicatorAktif_066.setBackgroundColor(transparent)
        }

        if (!isErrorState_066) {
            renderCurrentTab_066()
        }
    }

    private fun renderCurrentTab_066() {
        val filtered = if (isTabAktif_066) {
            allOrders_066.filter { it.statusPesanan != "Selesai" }
        } else {
            allOrders_066.filter { it.statusPesanan == "Selesai" }
        }

        if (filtered.isEmpty()) {
            rvPesanan_066.visibility = View.GONE
            layoutEmptyError_066.visibility = View.VISIBLE
            tvEmptyTitle_066.text = if (isTabAktif_066) "Belum Ada Pesanan Aktif" else "Belum Ada Pesanan Selesai"
            tvEmptyDesc_066.text = if (isTabAktif_066) {
                "Buat pesanan cetak, jilid, atau ATK dan pantau kesiapan pengambilan di toko."
            } else {
                "Riwayat pesanan yang sudah selesai diambil akan tampil di sini."
            }
            btnEmptyAction_066.text = "Buat Pesanan Baru"
        } else {
            layoutEmptyError_066.visibility = View.GONE
            rvPesanan_066.visibility = View.VISIBLE
            adapter_066.submitList_066(filtered)
        }
    }

    private fun redirectToLogin_066() {
        startActivity(Intent(this, LoginActivity_058::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
