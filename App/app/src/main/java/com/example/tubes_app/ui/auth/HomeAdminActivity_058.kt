package com.example.tubes_app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.tubes_app.R
import com.example.tubes_app.data.model.Pesanan_066
import com.example.tubes_app.ui.katalog.KelolaKatalogAdminActivity_058
import com.example.tubes_app.ui.pesanan.DetailPesananActivity_066
import com.example.tubes_app.ui.pesanan.KelolaPesananAdminActivity_066
import com.example.tubes_app.ui.pesanan.PesananViewModel_066
import com.example.tubes_app.utils.FormatUtils_066
import com.example.tubes_app.utils.PesananViewModelFactory_066
import com.example.tubes_app.utils.UiState_058
import com.example.tubes_app.utils.ViewModelFactory_058

class HomeAdminActivity_058 : AppCompatActivity() {

    private val viewModel_058: AuthViewModel_058 by viewModels {
        ViewModelFactory_058(applicationContext)
    }

    private val pesananViewModel_066: PesananViewModel_066 by viewModels {
        PesananViewModelFactory_066(applicationContext)
    }

    private lateinit var tvCountMenunggu_058: TextView
    private lateinit var tvCountDiproses_058: TextView
    private lateinit var tvCountSiap_058: TextView
    private lateinit var progressDashboard_058: ProgressBar
    private lateinit var tvDashboardError_058: TextView
    private lateinit var progressLogout_058: ProgressBar
    private lateinit var btnLogout_058: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!viewModel_058.isLoggedIn_058()) {
            redirectToLogin_058()
            return
        }

        setContentView(R.layout.activity_home_admin_058)

        tvCountMenunggu_058 = findViewById(R.id.tvCountMenungguDashboard_058)
        tvCountDiproses_058 = findViewById(R.id.tvCountDiprosesDashboard_058)
        tvCountSiap_058 = findViewById(R.id.tvCountSiapDashboard_058)
        progressDashboard_058 = findViewById(R.id.progressDashboard_058)
        tvDashboardError_058 = findViewById(R.id.tvDashboardError_058)
        progressLogout_058 = findViewById(R.id.progressLogoutAdmin_058)
        btnLogout_058 = findViewById(R.id.btnLogoutAdmin_058)

        findViewById<TextView>(R.id.tvWelcome_058).text =
            "Halo, ${viewModel_058.getNama_058() ?: "Admin"}"

        findViewById<View>(R.id.btnProfil_058).setOnClickListener {
            startActivity(Intent(this, ProfileActivity_058::class.java))
        }
        findViewById<LinearLayout>(R.id.cardKelolaKatalog_058).setOnClickListener {
            startActivity(Intent(this, KelolaKatalogAdminActivity_058::class.java))
        }
        findViewById<LinearLayout>(R.id.cardPesananMasuk_066).setOnClickListener {
            startActivity(Intent(this, KelolaPesananAdminActivity_066::class.java))
        }
        findViewById<TextView>(R.id.btnLihatSemuaPesanan_058).setOnClickListener {
            startActivity(Intent(this, KelolaPesananAdminActivity_066::class.java))
        }

        btnLogout_058.setOnClickListener {
            viewModel_058.logout_058()
        }

        observeDashboard_058()
        observeLogout_058()
    }

    override fun onResume() {
        super.onResume()
        if (viewModel_058.isLoggedIn_058()) {
            pesananViewModel_066.loadDaftarPesanan_066(null)
        }
    }

    private fun observeDashboard_058() {
        pesananViewModel_066.daftarPesananState_066.observe(this) { state_058 ->
            when (state_058) {
                is UiState_058.Loading_058 -> {
                    progressDashboard_058.visibility = View.VISIBLE
                    tvDashboardError_058.visibility = View.GONE
                }
                is UiState_058.Success_058 -> {
                    progressDashboard_058.visibility = View.GONE
                    val orders_058 = state_058.data.orEmpty()
                    tvCountMenunggu_058.text = orders_058.count { it.statusPesanan == "Menunggu" }.toString()
                    tvCountDiproses_058.text = orders_058.count { it.statusPesanan == "Diproses" }.toString()
                    tvCountSiap_058.text = orders_058.count { it.statusPesanan == "Siap Diambil" }.toString()
                    renderPesananTerbaru_058(orders_058)
                }
                is UiState_058.Error_058 -> {
                    progressDashboard_058.visibility = View.GONE
                    if (!pesananViewModel_066.isLoggedIn_066()) {
                        redirectToLogin_058()
                        return@observe
                    }
                    tvDashboardError_058.visibility = View.VISIBLE
                    tvDashboardError_058.text = "Gagal memuat ringkasan pesanan: ${state_058.message}"
                }
            }
        }
    }

    private fun renderPesananTerbaru_058(orders_058: List<Pesanan_066>) {
        val container_058 = findViewById<LinearLayout>(R.id.containerPesananTerbaru_058)
        val tvKosong_058 = findViewById<TextView>(R.id.tvPesananTerbaruKosong_058)
        container_058.removeAllViews()

        if (orders_058.isEmpty()) {
            container_058.visibility = View.GONE
            tvKosong_058.visibility = View.VISIBLE
            return
        }

        container_058.visibility = View.VISIBLE
        tvKosong_058.visibility = View.GONE
        val inflater_058 = LayoutInflater.from(this)

        orders_058.take(2).forEach { order_058 ->
            val itemView_058 = inflater_058.inflate(
                R.layout.item_pesanan_terbaru_058,
                container_058,
                false
            )
            itemView_058.findViewById<TextView>(R.id.tvKodePesananTerbaru_058).text =
                "#${order_058.kodePesanan}"

            val badge_058 = itemView_058.findViewById<TextView>(R.id.tvStatusPesananTerbaru_058)
            when (order_058.statusPesanan) {
                "Siap Diambil" -> {
                    badge_058.setBackgroundResource(R.drawable.bg_badge_success_066)
                    badge_058.setTextColor(
                        ContextCompat.getColor(this, R.color.on_success_058)
                    )
                    badge_058.text = "Siap Diambil"
                }
                "Diproses" -> {
                    badge_058.setBackgroundResource(R.drawable.bg_badge_warning_066)
                    badge_058.setTextColor(
                        ContextCompat.getColor(this, R.color.on_warning_066)
                    )
                    badge_058.text = "Sedang Diproses"
                }
                "Menunggu" -> {
                    badge_058.setBackgroundResource(R.drawable.bg_badge_neutral_066)
                    badge_058.setTextColor(
                        ContextCompat.getColor(this, R.color.on_surface_variant_058)
                    )
                    badge_058.text = "Menunggu Konfirmasi"
                }
                else -> {
                    badge_058.setBackgroundResource(R.drawable.bg_badge_neutral_066)
                    badge_058.setTextColor(
                        ContextCompat.getColor(this, R.color.on_surface_variant_058)
                    )
                    badge_058.text = order_058.statusPesanan
                }
            }

            itemView_058.findViewById<TextView>(R.id.tvNamaPelangganTerbaru_058).text =
                order_058.namaPelanggan?.takeIf { it.isNotBlank() } ?: "Pelanggan"
            itemView_058.findViewById<TextView>(R.id.tvRingkasanPesananTerbaru_058).text =
                order_058.ringkasanItem?.takeIf { it.isNotBlank() }
                    ?: order_058.catatan?.takeIf { it.isNotBlank() }
                    ?: "Pesanan Cetak / ATK"
            itemView_058.findViewById<TextView>(R.id.tvTotalPesananTerbaru_058).text =
                FormatUtils_066.formatRupiah_066(order_058.totalHarga)

            itemView_058.setOnClickListener {
                startActivity(Intent(this, DetailPesananActivity_066::class.java).apply {
                    putExtra(DetailPesananActivity_066.EXTRA_PESANAN_ID_066, order_058.id)
                })
            }
            container_058.addView(itemView_058)
        }
    }

    private fun observeLogout_058() {
        viewModel_058.logoutState_058.observe(this) { state_058 ->
            when (state_058) {
                is UiState_058.Loading_058 -> {
                    progressLogout_058.visibility = View.VISIBLE
                    btnLogout_058.isEnabled = false
                }
                is UiState_058.Success_058 -> {
                    progressLogout_058.visibility = View.GONE
                    btnLogout_058.isEnabled = true
                    Toast.makeText(this, "Berhasil logout", Toast.LENGTH_SHORT).show()
                    redirectToLogin_058()
                }
                is UiState_058.Error_058 -> {
                    progressLogout_058.visibility = View.GONE
                    btnLogout_058.isEnabled = true
                    Toast.makeText(this, state_058.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun redirectToLogin_058() {
        startActivity(Intent(this, LoginActivity_058::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
