package com.example.tubes_app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.tubes_app.R
import com.example.tubes_app.ui.pesanan.BuatPesananActivity_066
import com.example.tubes_app.ui.pesanan.PesanAtkActivity_066
import com.example.tubes_app.ui.pesanan.PesananSayaActivity_066
import com.example.tubes_app.utils.ViewModelFactory_058

class HomePelangganActivity_058 : AppCompatActivity() {

    private val viewModel_058: AuthViewModel_058 by viewModels {
        ViewModelFactory_058(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!viewModel_058.isLoggedIn_058()) {
            startActivity(Intent(this, LoginActivity_058::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            finish()
            return
        }

        setContentView(R.layout.activity_home_pelanggan_058)
        findViewById<TextView>(R.id.tvWelcome_058).text =
            "Halo, ${viewModel_058.getNama_058() ?: "Pelanggan"}!"
        findViewById<Button>(R.id.btnProfil_058).setOnClickListener {
            startActivity(Intent(this, ProfileActivity_058::class.java))
        }
        findViewById<LinearLayout>(R.id.navPesanCetakHome_066).setOnClickListener {
            startActivity(Intent(this, BuatPesananActivity_066::class.java))
        }
        findViewById<LinearLayout>(R.id.navPesanAtkHome_066).setOnClickListener {
            startActivity(Intent(this, PesanAtkActivity_066::class.java))
        }
        findViewById<LinearLayout>(R.id.navRiwayatHome_066).setOnClickListener {
            startActivity(Intent(this, PesananSayaActivity_066::class.java))
        }
    }
}
