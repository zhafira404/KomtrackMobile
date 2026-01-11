package com.example.komtrackmobile.ui

import android.app.Application
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.komtrackmobile.data.User
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.utils.TokenManager
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application)

    // State User
    var user by mutableStateOf<User?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    // Load Data
    fun loadProfile() {
        viewModelScope.launch {
            isLoading = true
            val token = tokenManager.getToken()
            if (token != null) {
                try {
                    user = RetrofitClient.instance.getProfile("Bearer $token")
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            isLoading = false
        }
    }

    // Logic Logout
    fun logout(onSuccess: () -> Unit) {
        tokenManager.clearToken()
        onSuccess()
    }

    // --- LOGIC HAPUS AKUN YANG DIPERBAIKI ---
    fun deleteAccount(onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            val token = tokenManager.getToken()

            if (token != null) {
                try {
                    // 1. Panggil API Delete
                    val response = RetrofitClient.instance.deleteAccount("Bearer $token")

                    // 2. Cek apakah sukses (Kode 200-299)
                    if (response.isSuccessful) {
                        Toast.makeText(getApplication(), "Akun berhasil dihapus.", Toast.LENGTH_LONG).show()

                        // 3. Hapus Token di HP & Pindah ke Login
                        tokenManager.clearToken()
                        onSuccess()
                    } else {
                        // Jika gagal dari server
                        Toast.makeText(getApplication(), "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(getApplication(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            isLoading = false
        }
    }
}