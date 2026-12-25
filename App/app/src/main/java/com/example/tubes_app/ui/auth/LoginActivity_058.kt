package com.example.tubes_app.ui.auth

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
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
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.tubes_app.R
import com.example.tubes_app.utils.UiState_058
import com.example.tubes_app.utils.ViewModelFactory_058

class LoginActivity_058 : AppCompatActivity() {

    private val viewModel_058: AuthViewModel_058 by viewModels {
        ViewModelFactory_058(applicationContext)
    }

    private lateinit var etEmail_058: EditText
    private lateinit var etPassword_058: EditText
    private lateinit var btnTogglePassword_058: ImageButton
    private lateinit var btnLogin_058: Button
    private lateinit var progressBar_058: ProgressBar
    private var isPasswordVisible_058 = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (viewModel_058.isLoggedIn_058()) {
            navigateByRole_058(viewModel_058.getRole_058())
            return
        }

        setContentView(R.layout.activity_login_058)

        if (Build.VERSION.SDK_INT >= 37) {
            val localNetPerm = "android.permission.ACCESS_LOCAL_NETWORK"
            if (ContextCompat.checkSelfPermission(this, localNetPerm) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(localNetPerm), 1066)
            }
        }

        etEmail_058 = findViewById(R.id.etEmail_058)
        etPassword_058 = findViewById(R.id.etPassword_058)
        btnTogglePassword_058 = findViewById(R.id.btnTogglePassword_058)
        btnLogin_058 = findViewById(R.id.btnLogin_058)
        progressBar_058 = findViewById(R.id.progressBar_058)
        val tvToRegister_058 = findViewById<TextView>(R.id.tvToRegister_058)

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

        observeLogin_058()

        btnLogin_058.setOnClickListener {
            val email_058 = etEmail_058.text?.toString()?.trim().orEmpty()
            val password_058 = etPassword_058.text?.toString()?.trim().orEmpty()

            if (email_058.isEmpty() || password_058.isEmpty()) {
                Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel_058.login_058(email_058, password_058)
        }

        tvToRegister_058.setOnClickListener {
            startActivity(Intent(this, RegisterActivity_058::class.java))
        }
    }

    private fun observeLogin_058() {
        viewModel_058.loginState_058.observe(this) { state_058 ->
            when (state_058) {
                is UiState_058.Loading_058 -> setLoading_058(true)
                is UiState_058.Success_058 -> {
                    setLoading_058(false)
                    Toast.makeText(this, "Login berhasil", Toast.LENGTH_SHORT).show()
                    navigateByRole_058(state_058.data?.user?.role)
                }
                is UiState_058.Error_058 -> {
                    setLoading_058(false)
                    Toast.makeText(this, state_058.message, Toast.LENGTH_SHORT).show()
                }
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
