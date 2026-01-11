package com.example.komtrackmobile.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.komtrackmobile.data.Kegiatan
import com.example.komtrackmobile.data.Pengumuman
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.utils.TokenManager
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application.applicationContext)

    var namaUser by mutableStateOf("User")
    var totalPoin by mutableStateOf(0)
    var kegiatanList by mutableStateOf<List<Kegiatan>>(emptyList())
    var pengumumanList by mutableStateOf<List<Pengumuman>>(emptyList())

    var isAdmin by mutableStateOf(false)
    var isLoading by mutableStateOf(false)

    fun loadData(onLogout: () -> Unit) {
        val role = tokenManager.getRole()
        isAdmin = role?.contains("ADMIN", ignoreCase = true) == true ||
                role?.contains("PANITIA", ignoreCase = true) == true

        viewModelScope.launch {
            isLoading = true
            val token = tokenManager.getToken()
            if (token != null) {
                try {
                    val profile = RetrofitClient.instance.getProfile("Bearer $token")
                    namaUser = profile.namaLengkap.split(" ")[0]

                    if (!isAdmin) {
                        try {
                            val poinData = RetrofitClient.instance.getMyPoints("Bearer $token")
                            totalPoin = poinData.totalPoin
                        } catch (e: Exception) {
                            totalPoin = 0
                        }
                    }

                    kegiatanList = RetrofitClient.instance.getAllKegiatan("Bearer $token")
                    pengumumanList = RetrofitClient.instance.getAllPengumuman("Bearer $token")

                } catch (e: Exception) {
                    if (e.message?.contains("401") == true) {
                        tokenManager.clearToken()
                        onLogout()
                    }
                }
            }
            isLoading = false
        }
    }

    fun logout(onLogout: () -> Unit) {
        viewModelScope.launch {
            val token = tokenManager.getToken()
            if (token != null) {
                try {
                    RetrofitClient.instance.logout("Bearer $token")
                } catch (e: Exception) {
                    // Ignore error logout backend, tetap lanjut logout lokal
                }
            }
            tokenManager.clearToken()
            onLogout()
        }
    }

    fun deletePengumuman(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val token = tokenManager.getToken()
            if (token != null) {
                try {
                    RetrofitClient.instance.deleteAnnouncement("Bearer $token", id)
                    // Refresh data pengumuman setelah hapus
                    pengumumanList = RetrofitClient.instance.getAllPengumuman("Bearer $token")
                    onSuccess()
                } catch (e: Exception) {
                    // Handle error silent
                }
            }
        }
    }
}