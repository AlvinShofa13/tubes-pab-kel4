package com.example.tubes_app.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.tubes_app.data.local.SessionManager_058

/**
 * Launcher/router: tamu dan pelanggan langsung diarahkan ke katalog,
 * sedangkan admin diarahkan ke dashboard admin.
 */
class LayananActivity_058 : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sessionManager_058 = SessionManager_058(applicationContext)
        val target_058 = if (
            sessionManager_058.isLoggedIn_058() &&
            sessionManager_058.getRole_058() == "admin"
        ) {
            HomeAdminActivity_058::class.java
        } else {
            HomePelangganActivity_058::class.java
        }
        startActivity(Intent(this, target_058))
        finish()
    }
}
