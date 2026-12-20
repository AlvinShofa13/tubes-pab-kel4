package com.example.tubes_app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.tubes_app.R
import com.example.tubes_app.data.local.SessionManager_058

class LayananActivity_058 : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_layanan_058)

        val sessionManager_058 = SessionManager_058(applicationContext)

        findViewById<Button>(R.id.btnLoginLayanan_058).setOnClickListener {
            if (sessionManager_058.isLoggedIn_058()) {
                val target = if (sessionManager_058.getRole_058() == "admin") {
                    HomeAdminActivity_058::class.java
                } else {
                    HomePelangganActivity_058::class.java
                }
                startActivity(Intent(this, target))
            } else {
                startActivity(Intent(this, LoginActivity_058::class.java))
            }
        }
    }
}
