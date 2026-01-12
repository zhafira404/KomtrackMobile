package com.example.komtrackmobile.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.komtrackmobile.data.LoginRequest
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.utils.TokenManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext
    private val tokenManager = TokenManager(context)

    var emailOrNim by mutableStateOf("")
    var password by mutableStateOf("")
    var isLoading by mutableStateOf(false)

    fun login(onResult: (Boolean, String) -> Unit) {
        if (emailOrNim.isEmpty() || password.isEmpty()) {
            onResult(false, "Harap isi Email/NIM dan Password dulu ya!")
            return
        }

        viewModelScope.launch {
            isLoading = true

            delay(1000)

            try {
                val request = LoginRequest(loginIdentifier = emailOrNim, password = password)
                val response = RetrofitClient.instance.login(request)

                tokenManager.saveToken(response.token)


                try {
                    val profile = RetrofitClient.instance.getProfile("Bearer ${response.token}")


                    tokenManager.saveRole(profile.role ?: "ROLE_ANGGOTA")

                } catch (e: Exception) {
                    tokenManager.saveRole("ROLE_ANGGOTA")
                }


                onResult(true, "Selamat Datang kembali, ${response.namaLengkap}!")

            } catch (e: Exception) {

                onResult(false, "Login Gagal. Cek kembali Email dan Password kamu.")
            } finally {
                isLoading = false
            }
        }
    }
}