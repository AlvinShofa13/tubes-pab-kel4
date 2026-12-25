package com.example.tubes_app.ui.auth

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.tubes_app.R
import com.example.tubes_app.data.model.User_058
import com.example.tubes_app.ui.pesanan.KelolaPesananAdminActivity_066
import com.example.tubes_app.ui.utils.CustomerNavUtils_058
import com.example.tubes_app.utils.UiState_058
import com.example.tubes_app.utils.ViewModelFactory_058
import com.example.tubes_app.utils.WhatsAppUtils_058
import com.google.android.material.materialswitch.MaterialSwitch

class ProfileActivity_058 : AppCompatActivity() {

    private val viewModel_058: AuthViewModel_058 by viewModels {
        ViewModelFactory_058(applicationContext)
    }

    private lateinit var tvAvatarInitials_058: TextView
    private lateinit var tvProfilNama_058: TextView
    private lateinit var tvProfilEmail_058: TextView
    private lateinit var tvProfilNoHp_058: TextView
    private lateinit var etNama_058: EditText
    private lateinit var etEmail_058: EditText
    private lateinit var etNoHp_058: EditText
    private lateinit var btnSimpan_058: Button
    private lateinit var btnBatalProfil_058: Button
    private lateinit var btnEditProfil_058: Button
    private lateinit var layoutAksiEditProfil_058: LinearLayout
    private lateinit var btnLogout_058: Button
    private lateinit var progressBar_058: ProgressBar
    private lateinit var switchNotifikasi_058: MaterialSwitch
    private lateinit var layoutFormPassword_058: LinearLayout
    private lateinit var btnEditPassword_058: Button
    private lateinit var btnSimpanPassword_058: Button
    private lateinit var btnBatalPassword_058: Button
    private lateinit var etPasswordLama_058: EditText
    private lateinit var etPasswordBaru_058: EditText
    private lateinit var etKonfirmasiPassword_058: EditText
    private lateinit var progressBarPassword_058: ProgressBar
    private lateinit var cardHubungiToko_058: LinearLayout
    private lateinit var cardPesananMasukProfil_058: LinearLayout
    private lateinit var tvNotifTitle_058: TextView
    private lateinit var tvNotifDesc_058: TextView
    private var isAdmin_058 = false
    private var isEditProfil_058 = false
    private var isLoadingProfil_058 = false
    private var currentUser_058: User_058? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!viewModel_058.isLoggedIn_058()) {
            redirectToLogin_058()
            return
        }
        setContentView(R.layout.activity_profile_058)
        // Pastikan keyboard tidak muncul otomatis saat halaman Profil dibuka.
        window.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN or
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )
        findViewById<View>(R.id.rootProfile_058)?.let {
            it.isFocusableInTouchMode = true
            it.requestFocus()
        }
        isAdmin_058 = viewModel_058.getRole_058() == "admin"

        tvAvatarInitials_058 = findViewById(R.id.tvAvatarInitials_058)
        tvProfilNama_058 = findViewById(R.id.tvProfilNama_058)
        tvProfilEmail_058 = findViewById(R.id.tvProfilEmail_058)
        tvProfilNoHp_058 = findViewById(R.id.tvProfilNoHp_058)
        etNama_058 = findViewById(R.id.etNama_058)
        etEmail_058 = findViewById(R.id.etEmail_058)
        etNoHp_058 = findViewById(R.id.etNoHp_058)
        btnSimpan_058 = findViewById(R.id.btnSimpan_058)
        btnBatalProfil_058 = findViewById(R.id.btnBatalProfil_058)
        btnEditProfil_058 = findViewById(R.id.btnEditProfil_058)
        layoutAksiEditProfil_058 = findViewById(R.id.layoutAksiEditProfil_058)
        btnLogout_058 = findViewById(R.id.btnLogout_058)
        progressBar_058 = findViewById(R.id.progressBar_058)
        switchNotifikasi_058 = findViewById(R.id.switchNotifikasi_058)
        layoutFormPassword_058 = findViewById(R.id.layoutFormPassword_058)
        btnEditPassword_058 = findViewById(R.id.btnEditPassword_058)
        btnSimpanPassword_058 = findViewById(R.id.btnSimpanPassword_058)
        btnBatalPassword_058 = findViewById(R.id.btnBatalPassword_058)
        etPasswordLama_058 = findViewById(R.id.etPasswordLama_058)
        etPasswordBaru_058 = findViewById(R.id.etPasswordBaru_058)
        etKonfirmasiPassword_058 = findViewById(R.id.etKonfirmasiPassword_058)
        progressBarPassword_058 = findViewById(R.id.progressBarPassword_058)
        cardHubungiToko_058 = findViewById(R.id.cardHubungiToko_058)
        cardPesananMasukProfil_058 = findViewById(R.id.cardPesananMasukProfil_058)
        tvNotifTitle_058 = findViewById(R.id.tvNotifTitle_058)
        tvNotifDesc_058 = findViewById(R.id.tvNotifDesc_058)

        findViewById<ImageButton>(R.id.btnBack_058).setOnClickListener { finish() }

        sesuaikanTampilanRole_058()
        setupPreferensiNotifikasi_058()
        setEditModeProfil_058(false)
        setModePassword_058(false)

        cardHubungiToko_058.setOnClickListener {
            WhatsAppUtils_058.bukaChatToko_058(this)
        }
        cardPesananMasukProfil_058.setOnClickListener {
            startActivity(Intent(this, KelolaPesananAdminActivity_066::class.java))
        }

        observeProfile_058()
        observeUpdate_058()
        observeUpdatePassword_058()
        observeLogout_058()

        btnEditProfil_058.setOnClickListener {
            setEditModeProfil_058(true)
        }

        btnBatalProfil_058.setOnClickListener {
            isiFormProfil_058(currentUser_058)
            setEditModeProfil_058(false)
        }

        btnSimpan_058.setOnClickListener {
            performUpdate_058()
        }

        btnEditPassword_058.setOnClickListener {
            setModePassword_058(true)
        }

        btnBatalPassword_058.setOnClickListener {
            setModePassword_058(false)
        }

        btnSimpanPassword_058.setOnClickListener {
            performUpdatePassword_058()
        }

        btnLogout_058.setOnClickListener {
            viewModel_058.logout_058()
        }

        viewModel_058.getProfile_058()
    }

    override fun onResume() {
        super.onResume()
        if (!isAdmin_058 && viewModel_058.isLoggedIn_058()) {
            CustomerNavUtils_058.perbaruiStatusLogin_058(this)
        }
    }

    private fun sesuaikanTampilanRole_058() {
        val bottomNav_058 = findViewById<View>(R.id.bottomNavCustomer_058)
        if (isAdmin_058) {
            bottomNav_058?.visibility = View.GONE
            tvNotifTitle_058.text = "Notifikasi Pesanan Masuk"
            tvNotifDesc_058.text = "Kabar saat ada pesanan baru masuk"
            cardHubungiToko_058.visibility = View.GONE
            cardPesananMasukProfil_058.visibility = View.VISIBLE
        } else {
            bottomNav_058?.visibility = View.VISIBLE
            CustomerNavUtils_058.setup_058(this, CustomerNavUtils_058.Tab_058.PROFIL)
            tvNotifTitle_058.text = "Notifikasi Status Pesanan"
            tvNotifDesc_058.text = "Kabar saat pesanan siap diambil"
            cardHubungiToko_058.visibility = View.VISIBLE
            cardPesananMasukProfil_058.visibility = View.GONE
        }
    }

    private fun setupPreferensiNotifikasi_058() {
        val prefs_058 = getSharedPreferences(PREF_PROFIL_058, Context.MODE_PRIVATE)
        val keyNotif_058 = if (isAdmin_058) KEY_NOTIF_ADMIN_058 else KEY_NOTIF_058
        val notifAktif_058 = prefs_058.getBoolean(keyNotif_058, true)
        switchNotifikasi_058.isChecked = notifAktif_058
        switchNotifikasi_058.setOnCheckedChangeListener { _, isChecked ->
            prefs_058.edit().putBoolean(keyNotif_058, isChecked).apply()
            val pesan_058 = if (isAdmin_058) {
                if (isChecked) {
                    "Notifikasi pesanan masuk diaktifkan"
                } else {
                    "Notifikasi pesanan masuk dimatikan"
                }
            } else {
                if (isChecked) {
                    "Notifikasi status pesanan diaktifkan"
                } else {
                    "Notifikasi status pesanan dimatikan"
                }
            }
            Toast.makeText(this, pesan_058, Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeProfile_058() {
        viewModel_058.profileState_058.observe(this) { state_058 ->
            when (state_058) {
                is UiState_058.Loading_058 -> setLoading_058(true)
                is UiState_058.Success_058 -> {
                    setLoading_058(false)
                    val user_058 = state_058.data ?: return@observe
                    currentUser_058 = user_058
                    tampilkanProfil_058(user_058)
                    isiFormProfil_058(user_058)
                    setEditModeProfil_058(false)
                }
                is UiState_058.Error_058 -> {
                    setLoading_058(false)
                    if (!viewModel_058.isLoggedIn_058()) {
                        redirectToLogin_058()
                        return@observe
                    }
                    Toast.makeText(this, state_058.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun tampilkanProfil_058(user_058: User_058) {
        tvProfilNama_058.text = user_058.nama
        tvProfilEmail_058.text = user_058.email
        tvProfilNoHp_058.text = user_058.no_hp
        tvAvatarInitials_058.text = inisialNama_058(user_058.nama)
    }

    private fun isiFormProfil_058(user_058: User_058?) {
        if (user_058 == null) return
        etNama_058.setText(user_058.nama)
        etEmail_058.setText(user_058.email)
        etNoHp_058.setText(user_058.no_hp)
    }

    private fun inisialNama_058(nama_058: String): String {
        val parts_058 = nama_058.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (parts_058.isEmpty()) return "FR"
        val first_058 = parts_058.first().take(1)
        val second_058 = if (parts_058.size > 1) parts_058[1].take(1) else ""
        return (first_058 + second_058).uppercase()
    }

    private fun observeUpdate_058() {
        viewModel_058.updateState_058.observe(this) { state_058 ->
            when (state_058) {
                is UiState_058.Loading_058 -> setLoading_058(true)
                is UiState_058.Success_058 -> {
                    setLoading_058(false)
                    state_058.data?.let { user_058 ->
                        currentUser_058 = user_058
                        tampilkanProfil_058(user_058)
                        isiFormProfil_058(user_058)
                    }
                    setEditModeProfil_058(false)
                    Toast.makeText(this, "Profil berhasil diperbarui", Toast.LENGTH_SHORT).show()
                }
                is UiState_058.Error_058 -> {
                    setLoading_058(false)
                    if (!viewModel_058.isLoggedIn_058()) {
                        redirectToLogin_058()
                        return@observe
                    }
                    Toast.makeText(this, state_058.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun observeUpdatePassword_058() {
        viewModel_058.updatePasswordState_058.observe(this) { state_058 ->
            when (state_058) {
                is UiState_058.Loading_058 -> setLoadingPassword_058(true)
                is UiState_058.Success_058 -> {
                    setLoadingPassword_058(false)
                    setModePassword_058(false)
                    Toast.makeText(this, "Password berhasil diperbarui", Toast.LENGTH_SHORT).show()
                }
                is UiState_058.Error_058 -> {
                    setLoadingPassword_058(false)
                    if (!viewModel_058.isLoggedIn_058()) {
                        redirectToLogin_058()
                        return@observe
                    }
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

    private fun setEditModeProfil_058(editing: Boolean) {
        isEditProfil_058 = editing
        btnEditProfil_058.visibility = if (editing) View.GONE else View.VISIBLE
        layoutAksiEditProfil_058.visibility = if (editing) View.VISIBLE else View.GONE
        perbaruiStatusFormProfil_058()
        if (!editing) {
            etNama_058.clearFocus()
            etEmail_058.clearFocus()
            etNoHp_058.clearFocus()
            sembunyikanKeyboard_058()
        }
    }

    private fun perbaruiStatusFormProfil_058() {
        val editable_058 = isEditProfil_058 && !isLoadingProfil_058
        etNama_058.isEnabled = editable_058
        etEmail_058.isEnabled = editable_058
        etNoHp_058.isEnabled = editable_058
        btnSimpan_058.isEnabled = editable_058
        btnBatalProfil_058.isEnabled = editable_058
        btnEditProfil_058.isEnabled = !isLoadingProfil_058
    }

    private fun setModePassword_058(editing: Boolean) {
        layoutFormPassword_058.visibility = if (editing) View.VISIBLE else View.GONE
        btnEditPassword_058.visibility = if (editing) View.GONE else View.VISIBLE
        if (editing) {
            etPasswordLama_058.isEnabled = true
            etPasswordBaru_058.isEnabled = true
            etKonfirmasiPassword_058.isEnabled = true
            btnSimpanPassword_058.isEnabled = true
            btnBatalPassword_058.isEnabled = true
        } else {
            etPasswordLama_058.setText("")
            etPasswordBaru_058.setText("")
            etKonfirmasiPassword_058.setText("")
            etPasswordLama_058.isEnabled = false
            etPasswordBaru_058.isEnabled = false
            etKonfirmasiPassword_058.isEnabled = false
            etPasswordLama_058.clearFocus()
            etPasswordBaru_058.clearFocus()
            etKonfirmasiPassword_058.clearFocus()
            progressBarPassword_058.visibility = View.GONE
            sembunyikanKeyboard_058()
        }
    }

    private fun performUpdate_058() {
        if (!isEditProfil_058) return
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

        if (noHp_058.length < 9 || noHp_058.any { !it.isDigit() && it != '+' && it != '-' && it != ' ' }) {
            Toast.makeText(this, "Nomor WhatsApp tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel_058.updateProfile_058(nama_058, email_058, noHp_058)
    }

    private fun performUpdatePassword_058() {
        val passwordLama_058 = etPasswordLama_058.text?.toString().orEmpty()
        val passwordBaru_058 = etPasswordBaru_058.text?.toString().orEmpty()
        val konfirmasi_058 = etKonfirmasiPassword_058.text?.toString().orEmpty()

        if (passwordLama_058.isEmpty() || passwordBaru_058.isEmpty() || konfirmasi_058.isEmpty()) {
            Toast.makeText(this, "Semua field password wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        if (passwordBaru_058.length < 8) {
            Toast.makeText(this, "Password baru minimal 8 karakter", Toast.LENGTH_SHORT).show()
            return
        }

        if (passwordBaru_058 == passwordLama_058) {
            Toast.makeText(this, "Password baru tidak boleh sama dengan password lama", Toast.LENGTH_SHORT).show()
            return
        }

        if (passwordBaru_058 != konfirmasi_058) {
            Toast.makeText(this, "Konfirmasi password tidak cocok", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel_058.updatePassword_058(passwordLama_058, passwordBaru_058)
    }

    private fun setLoadingPassword_058(isLoading: Boolean) {
        progressBarPassword_058.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnSimpanPassword_058.isEnabled = !isLoading
        btnBatalPassword_058.isEnabled = !isLoading
        etPasswordLama_058.isEnabled = !isLoading
        etPasswordBaru_058.isEnabled = !isLoading
        etKonfirmasiPassword_058.isEnabled = !isLoading
        btnEditPassword_058.isEnabled = !isLoading
    }

    private fun setLoading_058(isLoading: Boolean) {
        isLoadingProfil_058 = isLoading
        progressBar_058.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnLogout_058.isEnabled = !isLoading
        btnEditPassword_058.isEnabled = !isLoading
        perbaruiStatusFormProfil_058()
    }

    private fun sembunyikanKeyboard_058() {
        val imm_058 = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager ?: return
        val token_058 = currentFocus?.windowToken ?: window.decorView.windowToken
        imm_058.hideSoftInputFromWindow(token_058, 0)
        currentFocus?.clearFocus()
    }

    private fun redirectToLogin_058() {
        startActivity(Intent(this, LoginActivity_058::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    companion object {
        private const val PREF_PROFIL_058 = "fotocopy_profil_prefs_058"
        private const val KEY_NOTIF_058 = "notif_status_pesanan_058"
        private const val KEY_NOTIF_ADMIN_058 = "notif_pesanan_masuk_058"
    }
}
