package com.example.komtrackmobile.data

data class RegisterRequest(
    val namaLengkap: String,
    val nim: String,
    val email: String,
    val password: String,
    val jabatan: String,
    val divisi: String
)