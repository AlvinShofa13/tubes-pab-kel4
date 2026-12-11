package com.example.tubes_app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.tubes_app.R
import com.example.tubes_app.data.local.SessionManager_058
import com.example.tubes_app.data.model.LoginRequest_058
import com.example.tubes_app.data.network.ApiClient_058
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class LoginActivity_058 : AppCompatActivity() {

    private lateinit var sessionManager_058: SessionManager_058
    private lateinit var etEmail_058: TextInputEditText
    private lateinit var etPassword_058: TextInputEditText
    private lateinit var btnLogin_058: Button
    private lateinit var progressBar_058: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager_058 = SessionManager_058(this)

        if (sessionManager_058.isLoggedIn_058()) {
            navigateByRole_058(sessionManager_058.getRole_058())
            return
        }

        setContentView(R.layout.activity_login_058)

        etEmail_058 = findViewById(R.id.etEmail_058)
        etPassword_058 = findViewById(R.id.etPassword_058)
        btnLogin_058 = findViewById(R.id.btnLogin_058)
        progressBar_058 = findViewById(R.id.progressBar_058)
        val tvToRegister_058 = findViewById<TextView>(R.id.tvToRegister_058)

        btnLogin_058.setOnClickListener {
            val email_058 = etEmail_058.text?.toString()?.trim().orEmpty()
            val password_058 = etPassword_058.text?.toString()?.trim().orEmpty()

            if (email_058.isEmpty() || password_058.isEmpty()) {
                Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            performLogin_058(email_058, password_058)
        }

        tvToRegister_058.setOnClickListener {
            startActivity(Intent(this, RegisterActivity_058::class.java))
        }
    }

    private fun performLogin_058(email: String, password: String) {
        setLoading_058(true)
        lifecycleScope.launch {
            try {
                val response_058 = ApiClient_058.getService_058(this@LoginActivity_058)
                    .login_058(LoginRequest_058(email, password))

                if (response_058.isSuccessful && response_058.body()?.status == true) {
                    val authData_058 = response_058.body()?.data
                    if (authData_058 != null) {
                        sessionManager_058.saveSession_058(
                            token = authData_058.token,
                            userId = authData_058.user.id,
                            nama = authData_058.user.nama,
                            role = authData_058.user.role
                        )
                        Toast.makeText(this@LoginActivity_058, "Login berhasil", Toast.LENGTH_SHORT).show()
                        navigateByRole_058(authData_058.user.role)
                    } else {
                        Toast.makeText(this@LoginActivity_058, "Data login kosong", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val msg = response_058.body()?.message ?: "Email atau password salah"
                    Toast.makeText(this@LoginActivity_058, msg, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@LoginActivity_058,
                    "Gagal terhubung ke server: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                setLoading_058(false)
            }
        }
    }

    private fun navigateByRole_058(role: String?) {
        val target_058 = if (role == "admin") {
            HomeAdminActivity_058::class.java
        } else {
            HomePelangganActivity_058::class.java
        }
        val intent_058 = Intent(this, target_058).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent_058)
        finish()
    }

    private fun setLoading_058(isLoading: Boolean) {
        progressBar_058.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnLogin_058.isEnabled = !isLoading
    }
}
