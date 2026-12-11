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
import com.example.tubes_app.data.model.UpdateProfileRequest_058
import com.example.tubes_app.data.network.ApiClient_058
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import retrofit2.Response

class ProfileActivity_058 : AppCompatActivity() {

    private lateinit var sessionManager_058: SessionManager_058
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

        sessionManager_058 = SessionManager_058(this)
        tvRoleBadge_058 = findViewById(R.id.tvRoleBadge_058)
        etNama_058 = findViewById(R.id.etNama_058)
        etEmail_058 = findViewById(R.id.etEmail_058)
        etNoHp_058 = findViewById(R.id.etNoHp_058)
        btnSimpan_058 = findViewById(R.id.btnSimpan_058)
        btnLogout_058 = findViewById(R.id.btnLogout_058)
        progressBar_058 = findViewById(R.id.progressBar_058)

        loadProfile_058()

        btnSimpan_058.setOnClickListener {
            performUpdate_058()
        }

        btnLogout_058.setOnClickListener {
            performLogout_058()
        }
    }

    private fun loadProfile_058() {
        setLoading_058(true)
        lifecycleScope.launch {
            try {
                val response_058 = ApiClient_058.getService_058(this@ProfileActivity_058)
                    .getProfile_058()

                if (response_058.isSuccessful && response_058.body()?.status == true) {
                    val user_058 = response_058.body()?.data
                    if (user_058 != null) {
                        tvRoleBadge_058.text =
                            if (user_058.role == "admin") "Role: Admin Toko" else "Role: Pelanggan"
                        etNama_058.setText(user_058.nama)
                        etEmail_058.setText(user_058.email)
                        etNoHp_058.setText(user_058.no_hp)
                    }
                } else {
                    Toast.makeText(
                        this@ProfileActivity_058,
                        errorMessage_058(response_058),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@ProfileActivity_058,
                    "Gagal terhubung ke server: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                setLoading_058(false)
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

        setLoading_058(true)
        lifecycleScope.launch {
            try {
                val response_058 = ApiClient_058.getService_058(this@ProfileActivity_058)
                    .updateProfile_058(
                        UpdateProfileRequest_058(
                            nama = nama_058,
                            email = email_058,
                            no_hp = noHp_058
                        )
                    )

                if (response_058.isSuccessful && response_058.body()?.status == true) {
                    val user_058 = response_058.body()?.data
                    sessionManager_058.updateNama_058(user_058?.nama ?: nama_058)
                    Toast.makeText(
                        this@ProfileActivity_058,
                        "Profil berhasil diperbarui",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this@ProfileActivity_058,
                        errorMessage_058(response_058),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@ProfileActivity_058,
                    "Gagal terhubung ke server: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                setLoading_058(false)
            }
        }
    }

    private fun performLogout_058() {
        setLoading_058(true)
        lifecycleScope.launch {
            try {
                ApiClient_058.getService_058(this@ProfileActivity_058).logout_058()
            } catch (_: Exception) {
                // Tetap bersihkan sesi lokal meskipun server tidak terjangkau
            } finally {
                sessionManager_058.clearSession_058()
                setLoading_058(false)
                val intent_058 = Intent(this@ProfileActivity_058, LoginActivity_058::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent_058)
                finish()
            }
        }
    }

    private fun errorMessage_058(response_058: Response<*>): String {
        val raw_058 = response_058.errorBody()?.string()
        val message_058 = raw_058?.let {
            runCatching { org.json.JSONObject(it).optString("message") }.getOrNull()
        }
        return if (!message_058.isNullOrBlank()) message_058 else "Terjadi kesalahan (${response_058.code()})"
    }

    private fun setLoading_058(isLoading: Boolean) {
        progressBar_058.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnSimpan_058.isEnabled = !isLoading
        btnLogout_058.isEnabled = !isLoading
    }
}
