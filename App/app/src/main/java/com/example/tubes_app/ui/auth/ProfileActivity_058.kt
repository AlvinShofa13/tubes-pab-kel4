package com.example.tubes_app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.tubes_app.R
import com.example.tubes_app.utils.UiState_058
import com.example.tubes_app.utils.ViewModelFactory_058
import com.google.android.material.textfield.TextInputEditText

class ProfileActivity_058 : AppCompatActivity() {

    private val viewModel_058: AuthViewModel_058 by viewModels {
        ViewModelFactory_058(applicationContext)
    }

    private lateinit var tvRoleBadge_058: TextView
    private lateinit var etNama_058: TextInputEditText
    private lateinit var etEmail_058: TextInputEditText
    private lateinit var etNoHp_058: TextInputEditText
    private lateinit var btnSimpan_058: Button
    private lateinit var btnLogout_058: Button
    private lateinit var progressBar_058: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_058)

        tvRoleBadge_058 = findViewById(R.id.tvRoleBadge_058)
        etNama_058 = findViewById(R.id.etNama_058)
        etEmail_058 = findViewById(R.id.etEmail_058)
        etNoHp_058 = findViewById(R.id.etNoHp_058)
        btnSimpan_058 = findViewById(R.id.btnSimpan_058)
        btnLogout_058 = findViewById(R.id.btnLogout_058)
        progressBar_058 = findViewById(R.id.progressBar_058)

        observeProfile_058()
        observeUpdate_058()
        observeLogout_058()

        btnSimpan_058.setOnClickListener {
            performUpdate_058()
        }

        btnLogout_058.setOnClickListener {
            viewModel_058.logout_058()
        }

        viewModel_058.getProfile_058()
    }

    private fun observeProfile_058() {
        viewModel_058.profileState_058.observe(this) { state_058 ->
            when (state_058) {
                is UiState_058.Loading_058 -> setLoading_058(true)
                is UiState_058.Success_058 -> {
                    setLoading_058(false)
                    val user_058 = state_058.data ?: return@observe
                    tvRoleBadge_058.text =
                        if (user_058.role == "admin") "Role: Admin Toko" else "Role: Pelanggan"
                    etNama_058.setText(user_058.nama)
                    etEmail_058.setText(user_058.email)
                    etNoHp_058.setText(user_058.no_hp)
                }
                is UiState_058.Error_058 -> {
                    setLoading_058(false)
                    Toast.makeText(this, state_058.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun observeUpdate_058() {
        viewModel_058.updateState_058.observe(this) { state_058 ->
            when (state_058) {
                is UiState_058.Loading_058 -> setLoading_058(true)
                is UiState_058.Success_058 -> {
                    setLoading_058(false)
                    Toast.makeText(this, "Profil berhasil diperbarui", Toast.LENGTH_SHORT).show()
                }
                is UiState_058.Error_058 -> {
                    setLoading_058(false)
                    Toast.makeText(this, state_058.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun observeLogout_058() {
        viewModel_058.logoutState_058.observe(this) { state_058 ->
            when (state_058) {
                is UiState_058.Loading_058 -> setLoading_058(true)
                is UiState_058.Success_058 -> {
                    setLoading_058(false)
                    val intent_058 = Intent(this, LoginActivity_058::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent_058)
                    finish()
                }
                is UiState_058.Error_058 -> {
                    setLoading_058(false)
                    Toast.makeText(this, state_058.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun performUpdate_058() {
        val nama_058 = etNama_058.text?.toString()?.trim().orEmpty()
        val email_058 = etEmail_058.text?.toString()?.trim().orEmpty()
        val noHp_058 = etNoHp_058.text?.toString()?.trim().orEmpty()

        if (nama_058.isEmpty() || email_058.isEmpty() || noHp_058.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        if (!email_058.contains("@") || !email_058.contains(".")) {
            Toast.makeText(this, "Format email tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel_058.updateProfile_058(nama_058, email_058, noHp_058)
    }

    private fun setLoading_058(isLoading: Boolean) {
        progressBar_058.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnSimpan_058.isEnabled = !isLoading
        btnLogout_058.isEnabled = !isLoading
    }
}
