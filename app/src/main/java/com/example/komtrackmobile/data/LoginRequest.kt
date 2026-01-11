package com.example.komtrackmobile.data

data class LoginRequest(
    val loginIdentifier: String, // Bisa email atau NIM
    val password: String
)