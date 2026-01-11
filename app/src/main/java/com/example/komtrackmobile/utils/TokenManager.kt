package com.example.komtrackmobile.utils

import android.content.Context
import android.content.SharedPreferences

class TokenManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    // SIMPAN TOKEN
    fun saveToken(token: String) {
        val editor = prefs.edit()
        editor.putString("jwt_token", token)
        editor.apply()
    }

    // AMBIL TOKEN
    fun getToken(): String? {
        return prefs.getString("jwt_token", null)
    }

    // SIMPAN ROLE (ADMIN / ANGGOTA)
    fun saveRole(role: String) {
        val editor = prefs.edit()
        editor.putString("user_role", role)
        editor.apply()
    }

    // AMBIL ROLE
    fun getRole(): String? {
        return prefs.getString("user_role", null)
    }

    // HAPUS SEMUA (LOGOUT)
    fun clearToken() {
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
    }
}