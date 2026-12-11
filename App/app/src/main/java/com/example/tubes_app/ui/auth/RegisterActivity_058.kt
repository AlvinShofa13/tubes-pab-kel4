package com.example.tubes_app.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.tubes_app.R
import com.example.tubes_app.data.model.RegisterRequest_058
import com.example.tubes_app.data.network.ApiClient_058
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class RegisterActivity_058 : AppCompatActivity() {

    private lateinit var etNama_058: TextInputEditText
    private lateinit var etEmail_058: TextInputEditText
    private lateinit var etNoHp_058: TextInputEditText
    private lateinit var etPassword_058: TextInputEditText
    private lateinit var btnRegister_058: Button
    private lateinit var progressBar_058: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register_058)

        etNama_058 = findViewById(R.id.etNama_058)
        etEmail_058 = findViewById(R.id.etEmail_058)
        etNoHp_058 = findViewById(R.id.etNoHp_058)
        etPassword_058 = findViewById(R.id.etPassword_058)
        btnRegister_058 = findViewById(R.id.btnRegister_058)
        progressBar_058 = findViewById(R.id.progressBar_058)
        val tvToLogin_058 = findViewById<TextView>(R.id.tvToLogin_058)

        btnRegister_058.setOnClickListener {
            val nama_058 = etNama_058.text?.toString()?.trim().orEmpty()
            val email_058 = etEmail_058.text?.toString()?.trim().orEmpty()
            val noHp_058 = etNoHp_058.text?.toString()?.trim().orEmpty()
            val password_058 = etPassword_058.text?.toString()?.trim().orEmpty()

            if (nama_058.isEmpty() || email_058.isEmpty() || noHp_058.isEmpty() || password_058.isEmpty()) {
                Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            performRegister_058(nama_058, email_058, password_058, noHp_058)
        }

        tvToLogin_058.setOnClickListener {
            finish()
        }
    }

    private fun performRegister_058(nama: String, email: String, password: String, noHp: String) {
        setLoading_058(true)
        lifecycleScope.launch {
            try {
                val response_058 = ApiClient_058.getService_058(this@RegisterActivity_058)
                    .register_058(RegisterRequest_058(nama, email, password, noHp))

                if (response_058.isSuccessful && response_058.body()?.status == true) {
                    Toast.makeText(
                        this@RegisterActivity_058,
                        "Registrasi berhasil, silakan login",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    val msg = response_058.body()?.message ?: "Registrasi gagal"
                    Toast.makeText(this@RegisterActivity_058, msg, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@RegisterActivity_058,
                    "Gagal terhubung ke server: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                setLoading_058(false)
            }
        }
    }

    private fun setLoading_058(isLoading: Boolean) {
        progressBar_058.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnRegister_058.isEnabled = !isLoading
    }
}
