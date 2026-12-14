package com.example.tubes_app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.tubes_app.R

class LayananActivity_058 : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_layanan_058)

        findViewById<Button>(R.id.btnLoginLayanan_058).setOnClickListener {
            startActivity(Intent(this, LoginActivity_058::class.java))
        }
    }
}
