package com.example.tubes_app.ui.pesanan

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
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
import com.example.tubes_app.utils.PesananViewModelFactory_066
import com.example.tubes_app.utils.UiState_058

class KelolaPesananAdminActivity_066 : AppCompatActivity() {

    private val viewModel_066: PesananViewModel_066 by viewModels {
        PesananViewModelFactory_066(applicationContext)
    }

    private lateinit var etSearch_066: EditText
    private lateinit var tvCountMenunggu_066: TextView
    private lateinit var tvCountDiproses_066: TextView
    private lateinit var tvCountSiap_066: TextView
    private lateinit var swipeRefresh_066: SwipeRefreshLayout
    private lateinit var rvPesanan_066: RecyclerView
    private lateinit var progressAdmin_066: ProgressBar
    private lateinit var layoutEmptyError_066: LinearLayout
    private lateinit var tvEmptyTitle_066: TextView
    private lateinit var tvEmptyDesc_066: TextView
    private lateinit var btnRetry_066: Button

    private lateinit var chipMap_066: Map<String?, TextView>
    private lateinit var adapter_066: PesananAdapter_066
    private var allOrders_066: List<Pesanan_066> = emptyList()
    private var selectedStatusFilter_066: String? = null
    private var searchQuery_066: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!viewModel_066.isLoggedIn_066()) {
            startActivity(Intent(this, LoginActivity_058::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            finish()
            return
        }

        if (viewModel_066.getRole_066() != "admin") {
            Toast.makeText(this, "Halaman khusus Admin Fotocopy Rangkuti", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContentView(R.layout.activity_kelola_pesanan_admin_066)

        initViews_066()
        setupListeners_066()
        observeViewModel_066()
    }

    override fun onResume() {
        super.onResume()
        viewModel_066.loadDaftarPesanan_066(null)
    }

    private fun initViews_066() {
        etSearch_066 = findViewById(R.id.etSearchAdminPesanan_066)
        tvCountMenunggu_066 = findViewById(R.id.tvCountMenunggu_066)
        tvCountDiproses_066 = findViewById(R.id.tvCountDiproses_066)
        tvCountSiap_066 = findViewById(R.id.tvCountSiap_066)
        swipeRefresh_066 = findViewById(R.id.swipeRefreshAdmin_066)
        rvPesanan_066 = findViewById(R.id.rvPesananAdmin_066)
        progressAdmin_066 = findViewById(R.id.progressAdmin_066)
        layoutEmptyError_066 = findViewById(R.id.layoutAdminEmptyError_066)
        tvEmptyTitle_066 = findViewById(R.id.tvAdminEmptyTitle_066)
        tvEmptyDesc_066 = findViewById(R.id.tvAdminEmptyDesc_066)
        btnRetry_066 = findViewById(R.id.btnAdminRetry_066)

        chipMap_066 = mapOf(
            null to findViewById(R.id.chipSemua_066),
            "Menunggu" to findViewById(R.id.chipMenunggu_066),
            "Diproses" to findViewById(R.id.chipDiproses_066),
            "Siap Diambil" to findViewById(R.id.chipSiap_066),
            "Selesai" to findViewById(R.id.chipSelesai_066)
        )

        adapter_066 = PesananAdapter_066(isAdminMode_066 = true) { pesanan ->
            startActivity(Intent(this, DetailPesananActivity_066::class.java).apply {
                putExtra(DetailPesananActivity_066.EXTRA_PESANAN_ID_066, pesanan.id)
            })
        }
        rvPesanan_066.layoutManager = LinearLayoutManager(this)
        rvPesanan_066.adapter = adapter_066
    }

    private fun setupListeners_066() {
        findViewById<ImageButton>(R.id.btnBack_066).setOnClickListener { finish() }

        etSearch_066.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                searchQuery_066 = s?.toString().orEmpty().trim()
                renderFilteredList_066()
            }
        })

        swipeRefresh_066.setOnRefreshListener {
            viewModel_066.loadDaftarPesanan_066(null)
        }

        btnRetry_066.setOnClickListener {
            viewModel_066.loadDaftarPesanan_066(null)
        }

        chipMap_066.forEach { (statusValue, chipView) ->
            chipView.setOnClickListener {
                selectFilter_066(statusValue)
            }
        }
    }

    private fun observeViewModel_066() {
        viewModel_066.daftarPesananState_066.observe(this) { state ->
            when (state) {
                is UiState_058.Loading_058 -> {
                    if (!swipeRefresh_066.isRefreshing) {
                        progressAdmin_066.visibility = View.VISIBLE
                    }
                    layoutEmptyError_066.visibility = View.GONE
                }
                is UiState_058.Success_058 -> {
                    progressAdmin_066.visibility = View.GONE
                    swipeRefresh_066.isRefreshing = false
                    allOrders_066 = state.data.orEmpty()
                    updateSummaryCounters_066()
                    renderFilteredList_066()
                }
                is UiState_058.Error_058 -> {
                    progressAdmin_066.visibility = View.GONE
                    swipeRefresh_066.isRefreshing = false
                    if (!viewModel_066.isLoggedIn_066()) {
                        Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                        redirectToLogin_066()
                        return@observe
                    }
                    rvPesanan_066.visibility = View.GONE
                    layoutEmptyError_066.visibility = View.VISIBLE
                    tvEmptyTitle_066.text = "Gagal Memuat Pesanan"
                    tvEmptyDesc_066.text = state.message
                    btnRetry_066.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun updateSummaryCounters_066() {
        tvCountMenunggu_066.text = allOrders_066.count { it.statusPesanan == "Menunggu" }.toString()
        tvCountDiproses_066.text = allOrders_066.count { it.statusPesanan == "Diproses" }.toString()
        tvCountSiap_066.text = allOrders_066.count { it.statusPesanan == "Siap Diambil" }.toString()
    }

    private fun selectFilter_066(status: String?) {
        selectedStatusFilter_066 = status
        val activeText = ContextCompat.getColor(this, R.color.on_primary_058)
        val inactiveText = ContextCompat.getColor(this, R.color.on_surface_variant_058)

        chipMap_066.forEach { (chipStatus, view) ->
            if (chipStatus == status) {
                view.setBackgroundResource(R.drawable.bg_chip_active_066)
                view.setTextColor(activeText)
            } else {
                view.setBackgroundResource(R.drawable.bg_chip_inactive_066)
                view.setTextColor(inactiveText)
            }
        }
        renderFilteredList_066()
    }

    private fun renderFilteredList_066() {
        var filtered = if (selectedStatusFilter_066 == null) {
            allOrders_066
        } else {
            allOrders_066.filter { it.statusPesanan == selectedStatusFilter_066 }
        }

        val query_066 = searchQuery_066.lowercase()
        if (query_066.isNotEmpty()) {
            filtered = filtered.filter { order ->
                order.kodePesanan.lowercase().contains(query_066) ||
                    (order.namaPelanggan ?: "").lowercase().contains(query_066)
            }
        }

        if (filtered.isEmpty()) {
            rvPesanan_066.visibility = View.GONE
            layoutEmptyError_066.visibility = View.VISIBLE
            tvEmptyTitle_066.text = "Belum Ada Pesanan"
            tvEmptyDesc_066.text = when {
                searchQuery_066.isNotEmpty() ->
                    "Tidak ada pesanan yang cocok dengan \"$searchQuery_066\"."
                selectedStatusFilter_066 == null ->
                    "Belum ada pesanan masuk dari pelanggan."
                else ->
                    "Tidak ada pesanan dengan status \"${selectedStatusFilter_066}\"."
            }
            btnRetry_066.visibility = View.GONE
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
