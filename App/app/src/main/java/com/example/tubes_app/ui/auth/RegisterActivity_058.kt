package com.example.tubes_app.ui.auth

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.tubes_app.R
import com.example.tubes_app.utils.UiState_058
import com.example.tubes_app.utils.ViewModelFactory_058

class RegisterActivity_058 : AppCompatActivity() {

    private val viewModel_058: AuthViewModel_058 by viewModels {
        ViewModelFactory_058(applicationContext)
    }

    private lateinit var etNama_058: EditText
    private lateinit var etEmail_058: EditText
    private lateinit var etNoHp_058: EditText
    private lateinit var etPassword_058: EditText
    private lateinit var btnTogglePassword_058: ImageButton
    private lateinit var btnRegister_058: Button
    private lateinit var progressBar_058: ProgressBar
    private var isPasswordVisible_058 = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register_058)

        etNama_058 = findViewById(R.id.etNama_058)
        etEmail_058 = findViewById(R.id.etEmail_058)
        etNoHp_058 = findViewById(R.id.etNoHp_058)
        etPassword_058 = findViewById(R.id.etPassword_058)
        btnTogglePassword_058 = findViewById(R.id.btnTogglePasswordRegister_058)
        btnRegister_058 = findViewById(R.id.btnRegister_058)
        progressBar_058 = findViewById(R.id.progressBar_058)
        val tvToLogin_058 = findViewById<TextView>(R.id.tvToLogin_058)

        btnTogglePassword_058.setOnClickListener {
            isPasswordVisible_058 = !isPasswordVisible_058
            etPassword_058.inputType = if (isPasswordVisible_058) {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            } else {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            etPassword_058.setSelection(etPassword_058.text?.length ?: 0)
            btnTogglePassword_058.setImageResource(
                if (isPasswordVisible_058) R.drawable.ic_visibility_off_058
                else R.drawable.ic_visibility_058
            )
        }

        observeRegister_058()

        btnRegister_058.setOnClickListener {
            val nama_058 = etNama_058.text?.toString()?.trim().orEmpty()
            val email_058 = etEmail_058.text?.toString()?.trim().orEmpty()
            val noHp_058 = etNoHp_058.text?.toString()?.trim().orEmpty()
            val password_058 = etPassword_058.text?.toString()?.trim().orEmpty()

            if (nama_058.isEmpty() || email_058.isEmpty() || noHp_058.isEmpty() || password_058.isEmpty()) {
                Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!email_058.contains("@") || !email_058.contains(".")) {
                Toast.makeText(this, "Format email tidak valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password_058.length < 8) {
                Toast.makeText(this, "Password minimal 8 karakter", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel_058.register_058(nama_058, email_058, password_058, noHp_058)
        }

        tvToLogin_058.setOnClickListener {
            finish()
        }
    }

    private fun observeRegister_058() {
        viewModel_058.registerState_058.observe(this) { state_058 ->
            when (state_058) {
                is UiState_058.Loading_058 -> setLoading_058(true)
                is UiState_058.Success_058 -> {
                    setLoading_058(false)
                    Toast.makeText(
                        this,
                        "Registrasi berhasil, silakan login",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
                is UiState_058.Error_058 -> {
                    setLoading_058(false)
                    Toast.makeText(this, state_058.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setLoading_058(isLoading: Boolean) {
        progressBar_058.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnRegister_058.isEnabled = !isLoading
    }
}
