package com.example.tubes_app.data.model

data class LoginRequest_058(
    val email: String,
    val password: String
)

data class RegisterRequest_058(
    val nama: String,
    val email: String,
    val password: String,
    val no_hp: String
)

data class UpdateProfileRequest_058(
    val nama: String,
    val email: String,
    val no_hp: String
)

data class UpdatePasswordRequest_058(
    val password_lama: String,
    val password_baru: String
)
