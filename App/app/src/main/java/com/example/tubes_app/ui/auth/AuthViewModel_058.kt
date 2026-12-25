package com.example.tubes_app.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tubes_app.data.model.AuthResponse_058
import com.example.tubes_app.data.model.User_058
import com.example.tubes_app.data.repository.AuthRepository_058
import com.example.tubes_app.utils.UiState_058
import kotlinx.coroutines.launch

class AuthViewModel_058(
    private val repository_058: AuthRepository_058
) : ViewModel() {

    private val _loginState_058 = MutableLiveData<UiState_058<AuthResponse_058>>()
    val loginState_058: LiveData<UiState_058<AuthResponse_058>> = _loginState_058

    private val _registerState_058 = MutableLiveData<UiState_058<User_058>>()
    val registerState_058: LiveData<UiState_058<User_058>> = _registerState_058

    private val _profileState_058 = MutableLiveData<UiState_058<User_058>>()
    val profileState_058: LiveData<UiState_058<User_058>> = _profileState_058

    private val _updateState_058 = MutableLiveData<UiState_058<User_058>>()
    val updateState_058: LiveData<UiState_058<User_058>> = _updateState_058

    private val _logoutState_058 = MutableLiveData<UiState_058<Unit>>()
    val logoutState_058: LiveData<UiState_058<Unit>> = _logoutState_058

    private val _updatePasswordState_058 = MutableLiveData<UiState_058<Unit>>()
    val updatePasswordState_058: LiveData<UiState_058<Unit>> = _updatePasswordState_058

    fun login_058(email: String, password: String) {
        _loginState_058.value = UiState_058.Loading_058
        viewModelScope.launch {
            _loginState_058.value = repository_058.login_058(email, password)
        }
    }

    fun register_058(nama: String, email: String, password: String, noHp: String) {
        _registerState_058.value = UiState_058.Loading_058
        viewModelScope.launch {
            _registerState_058.value = repository_058.register_058(nama, email, password, noHp)
        }
    }

    fun getProfile_058() {
        _profileState_058.value = UiState_058.Loading_058
        viewModelScope.launch {
            _profileState_058.value = repository_058.getProfile_058()
        }
    }

    fun updateProfile_058(nama: String, email: String, noHp: String) {
        _updateState_058.value = UiState_058.Loading_058
        viewModelScope.launch {
            _updateState_058.value = repository_058.updateProfile_058(nama, email, noHp)
        }
    }

    fun updatePassword_058(passwordLama: String, passwordBaru: String) {
        _updatePasswordState_058.value = UiState_058.Loading_058
        viewModelScope.launch {
            _updatePasswordState_058.value = repository_058.updatePassword_058(passwordLama, passwordBaru)
        }
    }

    fun logout_058() {
        _logoutState_058.value = UiState_058.Loading_058
        viewModelScope.launch {
            _logoutState_058.value = repository_058.logout_058()
        }
    }

    fun isLoggedIn_058(): Boolean = repository_058.isLoggedIn_058()

    fun getRole_058(): String? = repository_058.getRole_058()

    fun getNama_058(): String? = repository_058.getNama_058()
}
