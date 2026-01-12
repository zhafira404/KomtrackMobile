package com.example.komtrackmobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.komtrackmobile.data.* // Mengambil EditProfileRequest & ChangePasswordRequest dari sini
import com.example.komtrackmobile.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// State untuk UI (Loading, Sukses, Error)
sealed class EditProfileUiState {
    object Idle : EditProfileUiState()
    object Loading : EditProfileUiState()
    object Success : EditProfileUiState()
    data class Error(val message: String) : EditProfileUiState()
}

class EditProfileViewModel : ViewModel() {

    // State UI utama
    private val _uiState = MutableStateFlow<EditProfileUiState>(EditProfileUiState.Idle)
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    // State untuk menampung data user saat ini (untuk pre-fill form)
    private val _userProfile = MutableStateFlow<User?>(null)
    val userProfile: StateFlow<User?> = _userProfile.asStateFlow()

    private val apiService = RetrofitClient.instance

    // --- 1. LOAD PROFIL  ---
    fun loadCurrentProfile(token: String) {
        viewModelScope.launch {
            try {
                // Mengambil data user saat ini
                val user = apiService.getProfile("Bearer $token")
                _userProfile.value = user
            } catch (e: Exception) {
                // Jika gagal load, biarkan kosong atau handle error silent
                _uiState.value = EditProfileUiState.Error("Gagal memuat data profil")
            }
        }
    }

    // --- 2. UPDATE PROFILE  ---
    fun updateProfile(token: String, namaLengkap: String, jabatan: String, divisi: String) {
        viewModelScope.launch {
            _uiState.value = EditProfileUiState.Loading
            try {

                val request = EditProfileRequest(
                    namaLengkap = namaLengkap,
                    jabatan = jabatan,
                    divisi = divisi
                )

                // Kirim ke API
                apiService.updateProfile("Bearer $token", request)

                // Jika sukses
                _uiState.value = EditProfileUiState.Success
            } catch (e: Exception) {
                _uiState.value = EditProfileUiState.Error("Gagal update profil: ${e.message}")
            }
        }
    }

    // --- 3. GANTI PASSWORD  ---
    fun changePassword(token: String, oldPass: String, newPass: String, confirmPass: String) {

        if (newPass != confirmPass) {
            _uiState.value = EditProfileUiState.Error("Konfirmasi password tidak cocok")
            return
        }

        viewModelScope.launch {
            _uiState.value = EditProfileUiState.Loading
            try {

                val request = ChangePasswordRequest(
                    oldPassword = oldPass,
                    newPassword = newPass
                )

                // Kirim ke API
                apiService.changePassword("Bearer $token", request)

                // Jika sukses
                _uiState.value = EditProfileUiState.Success
            } catch (e: Exception) {
                _uiState.value = EditProfileUiState.Error("Gagal ganti password: ${e.message}")
            }
        }
    }


    fun resetState() {
        _uiState.value = EditProfileUiState.Idle
    }
}