package com.example.komtrackmobile.ui

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.komtrackmobile.data.Absensi
import com.example.komtrackmobile.data.Kegiatan
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.utils.TokenManager
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.EOFException

class DetailViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application)
    private val apiService = RetrofitClient.instance

    // --- State UI ---
    var kegiatanDetail by mutableStateOf<Kegiatan?>(null)
        private set
    var rekapList by mutableStateOf<List<Absensi>>(emptyList())
        private set

    // Status Admin
    var isAdmin by mutableStateOf(false)
        private set

    var isProcessing by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    // --- FUNGSI LOAD DATA ---
    fun loadDetail(kegiatanId: Int) {
        viewModelScope.launch {
            errorMessage = null
            val token = tokenManager.getToken()

            if (token != null) {
                try {
                    // 1. CEK ROLE DARI PROFIL
                    try {
                        val userProfile = apiService.getProfile("Bearer $token")
                        val roleDatabase = userProfile.role ?: ""

                        isAdmin = roleDatabase.equals("ROLE_ADMIN", ignoreCase = true) ||
                                roleDatabase.equals("ADMIN", ignoreCase = true)

                        Log.d("DetailViewModel", "Cek Role: $roleDatabase -> IsAdmin? $isAdmin")

                    } catch (e: Exception) {
                        Log.e("DetailViewModel", "Gagal Cek Profil/Role: ${e.message}")
                        val roleToken = tokenManager.getRole() ?: ""
                        isAdmin = roleToken.equals("ROLE_ADMIN", ignoreCase = true) ||
                                roleToken.equals("admin", ignoreCase = true)
                    }

                    // 2. AMBIL DETAIL KEGIATAN
                    kegiatanDetail = apiService.getKegiatanDetail("Bearer $token", kegiatanId)

                    // 3. JIKA ADMIN, AMBIL REKAP
                    if (isAdmin) {
                        try {
                            rekapList = apiService.getRekapAbsensi("Bearer $token", kegiatanId)
                        } catch (e: Exception) {
                            Log.e("DetailViewModel", "Gagal load rekap: ${e.message}")
                        }
                    }

                } catch (e: Exception) {
                    errorMessage = "Gagal memuat data: ${e.message}"
                    Log.e("DetailViewModel", "Error API: ${e.message}")
                }
            } else {
                errorMessage = "Token kadaluarsa. Silakan login ulang."
            }
        }
    }

    // --- FUNGSI ABSENSI (USER) ---
    fun doAbsensi(kegiatanId: Int, inputKode: String, kodeAsli: String, poin: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isProcessing = true
            val token = tokenManager.getToken()
            if (token != null) {
                try {
                    apiService.doAbsensi("Bearer $token", kegiatanId)
                    onSuccess()
                } catch (e: Exception) {
                    Log.e("DetailViewModel", "Gagal Absen: ${e.message}")
                }
            }
            isProcessing = false
        }
    }

    // --- [FUNGSI HAPUS YANG DIPERBAIKI] ---
    fun deleteKegiatan(kegiatanId: Int, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            isProcessing = true
            val token = tokenManager.getToken()
            if (token != null) {
                try {
                    apiService.deleteKegiatan("Bearer $token", kegiatanId)
                    // Jika lolos tanpa error, berarti sukses
                    onSuccess()

                } catch (e: EOFException) {
                    // ERROR 1: Body Kosong -> Anggap Sukses
                    Log.d("DetailViewModel", "Hapus Sukses (EOF)")
                    onSuccess()

                } catch (e: HttpException) {
                    // ERROR 2: Error HTTP (404, 500, dll) -> Ini beneran error
                    val errorBody = e.response()?.errorBody()?.string()
                    onError("Gagal menghapus: $errorBody")

                } catch (e: Exception) {
                    // ERROR 3: JSON Malformed (Masalah Kamu!)
                    val msg = e.message ?: ""

                    // Cek apakah pesan errornya berisi kata kunci "malformed" atau "JsonReader"
                    if (msg.contains("malformed", ignoreCase = true) ||
                        msg.contains("JsonReader", ignoreCase = true) ||
                        msg.contains("End of input", ignoreCase = true)) {

                        // INI KUNCINYA: Kita anggap SUKSES karena data sebenarnya sudah terhapus di server
                        Log.d("DetailViewModel", "Hapus Sukses (Ignored JSON Error): $msg")
                        onSuccess()
                    } else {
                        // Error lain yang tidak diketahui -> Tampilkan ke user
                        Log.e("DetailViewModel", "Gagal Hapus: $msg")
                        onError("Terjadi kesalahan: $msg")
                    }
                }
            }
            isProcessing = false
        }
    }
}