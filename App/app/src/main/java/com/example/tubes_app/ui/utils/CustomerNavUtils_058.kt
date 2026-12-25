package com.example.tubes_app.ui.utils

import android.content.Intent
import android.content.res.ColorStateList
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import com.example.tubes_app.R
import com.example.tubes_app.data.local.SessionManager_058
import com.example.tubes_app.ui.auth.HomePelangganActivity_058
import com.example.tubes_app.ui.auth.LoginActivity_058
import com.example.tubes_app.ui.auth.ProfileActivity_058
import com.example.tubes_app.ui.pesanan.BuatPesananActivity_066
import com.example.tubes_app.ui.pesanan.PesananSayaActivity_066

/**
 * Navigasi bawah pelanggan 4 tab (Katalog, Pesan Cetak, Riwayat, Profil/Login)
 * yang identik di seluruh layar pelanggan. Tamu tetap dapat melihat katalog,
 * sedangkan aksi pemesanan/riwayat diarahkan ke LoginActivity_058.
 *
 * Slot Profil pada navbar menampilkan teks "Login" saat belum login dan
 * berubah menjadi inisial nama (seperti avatar di halaman Profil) saat sudah login.
 */
object CustomerNavUtils_058 {

    enum class Tab_058 {
        KATALOG,
        PESAN_CETAK,
        RIWAYAT,
        PROFIL
    }

    fun setup_058(activity: AppCompatActivity, activeTab_058: Tab_058) {
        val navKatalog_058 = activity.findViewById<android.view.View>(R.id.navKatalog_058) ?: return
        val navProfil_058 = activity.findViewById<android.view.View>(R.id.navProfil_058)
        perbaruiStatusLogin_058(activity)

        val navPesanCetak_058 = activity.findViewById<android.view.View>(R.id.navPesanCetak_058)
        val navRiwayat_058 = activity.findViewById<android.view.View>(R.id.navRiwayat_058)

        val ivKatalog_058 = activity.findViewById<ImageView>(R.id.ivNavKatalog_058)
        val tvKatalog_058 = activity.findViewById<TextView>(R.id.tvNavKatalog_058)
        val ivPesanCetak_058 = activity.findViewById<ImageView>(R.id.ivNavPesanCetak_058)
        val tvPesanCetak_058 = activity.findViewById<TextView>(R.id.tvNavPesanCetak_058)
        val ivRiwayat_058 = activity.findViewById<ImageView>(R.id.ivNavRiwayat_058)
        val tvRiwayat_058 = activity.findViewById<TextView>(R.id.tvNavRiwayat_058)

        applyTabStyle_058(
            activity,
            activeTab_058 == Tab_058.KATALOG,
            ivKatalog_058,
            tvKatalog_058
        )
        applyTabStyle_058(
            activity,
            activeTab_058 == Tab_058.PESAN_CETAK,
            ivPesanCetak_058,
            tvPesanCetak_058
        )
        applyTabStyle_058(
            activity,
            activeTab_058 == Tab_058.RIWAYAT,
            ivRiwayat_058,
            tvRiwayat_058
        )
        applyProfilLabelStyle_058(activity, activeTab_058 == Tab_058.PROFIL)

        navKatalog_058.setOnClickListener {
            if (activity is HomePelangganActivity_058) {
                return@setOnClickListener
            }
            activity.startActivity(
                Intent(activity, HomePelangganActivity_058::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
            )
            activity.finish()
        }

        navPesanCetak_058?.setOnClickListener {
            if (activity is BuatPesananActivity_066) {
                return@setOnClickListener
            }
            if (!SessionManager_058(activity).isLoggedIn_058()) {
                bukaLogin_058(activity)
                return@setOnClickListener
            }
            activity.startActivity(
                Intent(activity, BuatPesananActivity_066::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                }
            )
        }

        navRiwayat_058?.setOnClickListener {
            if (activity is PesananSayaActivity_066) {
                return@setOnClickListener
            }
            if (!SessionManager_058(activity).isLoggedIn_058()) {
                bukaLogin_058(activity)
                return@setOnClickListener
            }
            activity.startActivity(
                Intent(activity, PesananSayaActivity_066::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                }
            )
        }

        navProfil_058?.setOnClickListener {
            if (activity is ProfileActivity_058) {
                return@setOnClickListener
            }
            if (SessionManager_058(activity).isLoggedIn_058()) {
                activity.startActivity(Intent(activity, ProfileActivity_058::class.java))
            } else {
                bukaLogin_058(activity)
            }
        }
    }

    fun bukaLogin_058(activity: AppCompatActivity) {
        activity.startActivity(Intent(activity, LoginActivity_058::class.java))
    }

    /**
     * Memperbarui tampilan item Profil pada navbar sesuai status login.
     * - Belum login: slot ikon menampilkan tulisan "Login".
     * - Sudah login: slot ikon menampilkan inisial nama dalam lingkaran solid primary.
     */
    fun perbaruiStatusLogin_058(activity: AppCompatActivity) {
        val tvIcon_058 = activity.findViewById<TextView>(R.id.tvNavProfilIcon_058) ?: return
        val navProfil_058 = activity.findViewById<android.view.View>(R.id.navProfil_058)
        val session_058 = SessionManager_058(activity)

        if (!session_058.isLoggedIn_058()) {
            // Tamu: menu Profil pada navigasi bawah tidak ditampilkan.
            navProfil_058?.visibility = android.view.View.GONE
            return
        }

        navProfil_058?.visibility = android.view.View.VISIBLE
        val nama_058 = session_058.getNama_058()?.takeIf { it.isNotBlank() } ?: "Pelanggan"
        val initials_058 = inisialNama_058(nama_058)
        val sizePx_058 = dp_058(activity, 28)
        tvIcon_058.text = initials_058
        tvIcon_058.textSize = 11f
        tvIcon_058.setTextColor(ContextCompat.getColor(activity, R.color.on_primary_058))
        tvIcon_058.setBackgroundResource(R.drawable.bg_avatar_circle_058)
        tvIcon_058.setPadding(0, 0, 0, 0)
        val params_058 = (tvIcon_058.layoutParams as? FrameLayout.LayoutParams)
            ?: FrameLayout.LayoutParams(sizePx_058, sizePx_058, Gravity.CENTER)
        params_058.width = sizePx_058
        params_058.height = sizePx_058
        params_058.gravity = Gravity.CENTER
        tvIcon_058.layoutParams = params_058

        applyProfilLabelStyle_058(activity, activity is ProfileActivity_058)
    }

    private fun applyProfilLabelStyle_058(activity: AppCompatActivity, active_058: Boolean) {
        val label_058 = activity.findViewById<TextView>(R.id.tvNavProfil_058) ?: return
        val color_058 = if (active_058 && SessionManager_058(activity).isLoggedIn_058()) {
            ContextCompat.getColor(activity, R.color.primary_058)
        } else {
            ContextCompat.getColor(activity, R.color.on_surface_variant_058)
        }
        label_058.setTextColor(color_058)
    }

    private fun inisialNama_058(nama_058: String): String {
        val parts_058 = nama_058.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (parts_058.isEmpty()) return "FR"
        val first_058 = parts_058.first().take(1)
        val second_058 = if (parts_058.size > 1) parts_058[1].take(1) else ""
        return (first_058 + second_058).uppercase()
    }

    private fun dp_058(activity: AppCompatActivity, value: Int): Int {
        return (value * activity.resources.displayMetrics.density).toInt()
    }

    private fun applyTabStyle_058(
        activity: AppCompatActivity,
        active_058: Boolean,
        icon_058: ImageView?,
        label_058: TextView?
    ) {
        val activeColor_058 = ContextCompat.getColor(activity, R.color.on_primary_058)
        val inactiveColor_058 = ContextCompat.getColor(activity, R.color.on_surface_variant_058)
        val labelActiveColor_058 = ContextCompat.getColor(activity, R.color.primary_058)
        val pill_058 = ContextCompat.getDrawable(activity, R.drawable.bg_nav_pill_058)

        if (icon_058 != null) {
            ImageViewCompat.setImageTintList(
                icon_058,
                ColorStateList.valueOf(if (active_058) activeColor_058 else inactiveColor_058)
            )
            icon_058.background = if (active_058) pill_058 else null
        }
        label_058?.setTextColor(if (active_058) labelActiveColor_058 else inactiveColor_058)
    }
}
