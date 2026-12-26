package com.example.tubes_app.ui.auth

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.tubes_app.R
import com.example.tubes_app.data.model.KatalogItem_058
import com.example.tubes_app.ui.katalog.DetailKatalogActivity_053
import com.example.tubes_app.ui.katalog.KatalogAdapter_058
import com.example.tubes_app.ui.katalog.KatalogViewModel_058
import com.example.tubes_app.ui.pesanan.BuatPesananActivity_066
import com.example.tubes_app.ui.pesanan.PesanAtkActivity_066
import com.example.tubes_app.ui.utils.CustomerNavUtils_058
import com.example.tubes_app.utils.KatalogViewModelFactory_058
import com.example.tubes_app.utils.UiState_058
import com.example.tubes_app.utils.ViewModelFactory_058
import android.content.Intent

class HomePelangganActivity_058 : AppCompatActivity() {

    private val authViewModel_058: AuthViewModel_058 by viewModels {
        ViewModelFactory_058(applicationContext)
    }

    private val katalogViewModel_058: KatalogViewModel_058 by viewModels {
        KatalogViewModelFactory_058(applicationContext)
    }

    private lateinit var etSearch_058: EditText
    private lateinit var swipeRefresh_058: SwipeRefreshLayout
    private lateinit var rvKatalog_058: RecyclerView
    private lateinit var progressKatalog_058: ProgressBar
    private lateinit var layoutEmptyError_058: LinearLayout
    private lateinit var tvEmptyTitle_058: TextView
    private lateinit var tvEmptyDesc_058: TextView
    private lateinit var tvJumlahKatalog_058: TextView
    private lateinit var btnRetry_058: Button
    private lateinit var adapter_058: KatalogAdapter_058
    private lateinit var chipMap_058: Map<String?, TextView>

    private var selectedKategori_058: String? = null
    private var currentKatalog_058: List<KatalogItem_058> = emptyList()
    private var isErrorState_058 = false
    private var isViewReady_058 = false

    private val searchHandler_058 = Handler(Looper.getMainLooper())
    private val searchRunnable_058 = Runnable {
        katalogViewModel_058.loadKatalog_058(
            search = etSearch_058.text?.toString()?.trim(),
            kategori = selectedKategori_058
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home_pelanggan_058)

        initViews_058()
        setupListeners_058()
        observeViewModel_058()
        isViewReady_058 = true
        katalogViewModel_058.loadKatalog_058()
    }

    override fun onResume() {
        super.onResume()
        if (isViewReady_058) {
            perbaruiSapaan_058()
            CustomerNavUtils_058.perbaruiStatusLogin_058(this)
            katalogViewModel_058.loadKatalog_058(
                search = etSearch_058.text?.toString()?.trim(),
                kategori = selectedKategori_058
            )
        }
    }

    private fun initViews_058() {
        etSearch_058 = findViewById(R.id.etSearchKatalog_058)
        swipeRefresh_058 = findViewById(R.id.swipeRefreshKatalog_058)
        rvKatalog_058 = findViewById(R.id.rvKatalog_058)
        progressKatalog_058 = findViewById(R.id.progressKatalog_058)
        layoutEmptyError_058 = findViewById(R.id.layoutKatalogEmptyError_058)
        tvEmptyTitle_058 = findViewById(R.id.tvKatalogEmptyTitle_058)
        tvEmptyDesc_058 = findViewById(R.id.tvKatalogEmptyDesc_058)
        tvJumlahKatalog_058 = findViewById(R.id.tvJumlahKatalog_058)
        btnRetry_058 = findViewById(R.id.btnKatalogRetry_058)

        perbaruiSapaan_058()

        chipMap_058 = mapOf(
            null to findViewById(R.id.chipSemuaKatalog_058),
            "ATK" to findViewById(R.id.chipAtkKatalog_058),
            "Printing" to findViewById(R.id.chipPrintingKatalog_058),
            "Penjilidan" to findViewById(R.id.chipPenjilidanKatalog_058)
        )

        adapter_058 = KatalogAdapter_058(
            onItemClick_058 = { item_058 ->
                bukaFormPesanan_058(item_058)
            },
            onDetailClick_053 = { item_053 ->
                bukaDetailKatalog_053(item_053)
            }
        )
        rvKatalog_058.layoutManager = GridLayoutManager(this, 2)
        rvKatalog_058.adapter = adapter_058
    }

    private fun perbaruiSapaan_058() {
        val tvWelcome_058 = findViewById<TextView>(R.id.tvWelcome_058)
        val nama_058 = if (authViewModel_058.isLoggedIn_058()) {
            authViewModel_058.getNama_058()?.trim().orEmpty()
        } else {
            ""
        }
        tvWelcome_058.text = if (nama_058.isBlank()) {
            "Halo, Selamat Datang!"
        } else {
            "Halo, $nama_058!"
        }
        perbaruiProfilTopBar_058(nama_058)
    }

    private fun perbaruiProfilTopBar_058(nama_058: String) {
        val tvProfil_058 = findViewById<TextView>(R.id.tvProfilTopBar_058)
        if (!authViewModel_058.isLoggedIn_058()) {
            tvProfil_058.text = "Login"
            tvProfil_058.contentDescription = "Login"
            tvProfil_058.textSize = 13f
            tvProfil_058.setBackgroundResource(R.drawable.bg_nav_pill_058)
            val padH_058 = (14 * resources.displayMetrics.density).toInt()
            tvProfil_058.setPadding(padH_058, 0, padH_058, 0)
            val params_058 = tvProfil_058.layoutParams
            params_058.width = android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            params_058.height = (40 * resources.displayMetrics.density).toInt()
            tvProfil_058.layoutParams = params_058
            return
        }
        val initials_058 = inisialNama_058(nama_058.ifBlank { "Pelanggan" })
        val sizePx_058 = (40 * resources.displayMetrics.density).toInt()
        tvProfil_058.text = initials_058
        tvProfil_058.contentDescription = "Profil"
        tvProfil_058.textSize = 14f
        tvProfil_058.setBackgroundResource(R.drawable.bg_avatar_circle_058)
        tvProfil_058.setPadding(0, 0, 0, 0)
        val params_058 = tvProfil_058.layoutParams
        params_058.width = sizePx_058
        params_058.height = sizePx_058
        tvProfil_058.layoutParams = params_058
    }

    private fun inisialNama_058(nama_058: String): String {
        val parts_058 = nama_058.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (parts_058.isEmpty()) return "FR"
        val first_058 = parts_058.first().take(1)
        val second_058 = if (parts_058.size > 1) parts_058[1].take(1) else ""
        return (first_058 + second_058).uppercase()
    }

    private fun setupListeners_058() {
        findViewById<TextView>(R.id.tvProfilTopBar_058).setOnClickListener {
            if (authViewModel_058.isLoggedIn_058()) {
                startActivity(Intent(this, ProfileActivity_058::class.java))
            } else {
                CustomerNavUtils_058.bukaLogin_058(this)
            }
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
            katalogViewModel_058.loadKatalog_058(
                search = etSearch_058.text?.toString()?.trim(),
                kategori = selectedKategori_058
            )
        }

        btnRetry_058.setOnClickListener {
            katalogViewModel_058.loadKatalog_058(
                search = etSearch_058.text?.toString()?.trim(),
                kategori = selectedKategori_058
            )
        }

        CustomerNavUtils_058.setup_058(this, CustomerNavUtils_058.Tab_058.KATALOG)
    }

    private fun observeViewModel_058() {
        katalogViewModel_058.daftarKatalogState_058.observe(this) { state_058 ->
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
                    currentKatalog_058 = state_058.data.orEmpty()
                    renderKatalog_058()
                }
                is UiState_058.Error_058 -> {
                    progressKatalog_058.visibility = View.GONE
                    swipeRefresh_058.isRefreshing = false
                    isErrorState_058 = true
                    rvKatalog_058.visibility = View.GONE
                    layoutEmptyError_058.visibility = View.VISIBLE
                    tvEmptyTitle_058.text = "Gagal Memuat Katalog"
                    tvEmptyDesc_058.text = state_058.message
                    btnRetry_058.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun renderKatalog_058() {
        tvJumlahKatalog_058.text = "${currentKatalog_058.size} item"
        if (currentKatalog_058.isEmpty()) {
            rvKatalog_058.visibility = View.GONE
            layoutEmptyError_058.visibility = View.VISIBLE
            tvEmptyTitle_058.text = if (etSearch_058.text.isNullOrBlank()) {
                "Belum Ada Layanan"
            } else {
                "Layanan Tidak Ditemukan"
            }
            tvEmptyDesc_058.text = if (etSearch_058.text.isNullOrBlank()) {
                "Katalog layanan Fotocopy Rangkuti akan tampil di sini."
            } else {
                "Coba kata kunci lain atau ubah filter kategori."
            }
            btnRetry_058.visibility = View.GONE
        } else {
            layoutEmptyError_058.visibility = View.GONE
            rvKatalog_058.visibility = View.VISIBLE
            adapter_058.submitList_058(currentKatalog_058)
        }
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

        katalogViewModel_058.loadKatalog_058(
            search = etSearch_058.text?.toString()?.trim(),
            kategori = selectedKategori_058
        )
    }

    private fun bukaDetailKatalog_053(item_053: KatalogItem_058) {
        startActivity(Intent(this, DetailKatalogActivity_053::class.java).apply {
            putExtra(DetailKatalogActivity_053.EXTRA_ID_KATALOG_053, item_053.id)
        })
    }

    private fun bukaFormPesanan_058(item_058: KatalogItem_058) {
        if (!authViewModel_058.isLoggedIn_058()) {
            CustomerNavUtils_058.bukaLogin_058(this)
            return
        }
        if (item_058.kategori.equals("ATK", ignoreCase = true)) {
            startActivity(Intent(this, PesanAtkActivity_066::class.java).apply {
                putExtra(PesanAtkActivity_066.EXTRA_ADD_KATALOG_ID_066, item_058.id)
            })
        } else {
            startActivity(Intent(this, BuatPesananActivity_066::class.java).apply {
                putExtra(BuatPesananActivity_066.EXTRA_KATALOG_ID_066, item_058.id)
            })
        }
    }

    override fun onDestroy() {
        searchHandler_058.removeCallbacks(searchRunnable_058)
        super.onDestroy()
    }
}
