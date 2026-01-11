package com.example.komtrackmobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import com.example.komtrackmobile.data.ChangePasswordRequest
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.ui.components.AlertType
import com.example.komtrackmobile.ui.components.SweetAlert // Pastikan ini ter-import
import com.example.komtrackmobile.utils.TokenManager
import kotlinx.coroutines.launch

// VIEWMODEL KHUSUS PASSWORD
class ChangePasswordViewModel(application: android.app.Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application.applicationContext)
    var isLoading by mutableStateOf(false)

    fun changePassword(oldPass: String, newPass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            val token = tokenManager.getToken()
            if (token != null) {
                try {
                    val req = ChangePasswordRequest(oldPass, newPass)
                    // Request ke backend (sekarang return ResponseBody, aman!)
                    RetrofitClient.instance.changePassword("Bearer $token", req)
                    onSuccess()
                } catch (e: Exception) {
                    val msg = if (e.message?.contains("400") == true) "Password lama salah atau Password baru kurang dari 6 karakter." else "Gagal: ${e.message}"
                    onError(msg)
                }
            }
            isLoading = false
        }
    }
}

// UI SCREEN
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordScreen(onBack: () -> Unit) {
    val viewModel: ChangePasswordViewModel = viewModel()

    // State Form
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }

    // State Popup Cantik (Sweet Alert)
    var showAlert by remember { mutableStateOf(false) }
    var alertTitle by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf("") }
    var alertType by remember { mutableStateOf(AlertType.SUCCESS) }

    // --- KOMPONEN POPUP ---
    SweetAlert(
        show = showAlert,
        title = alertTitle,
        message = alertMessage,
        type = alertType,
        onDismiss = { showAlert = false },
        onConfirm = {
            showAlert = false
            // Kalau sukses, balik ke halaman sebelumnya saat tombol OK ditekan
            if (alertType == AlertType.SUCCESS) {
                onBack()
            }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ganti Password") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Ikon
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Text("Amankan Akunmu", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Pastikan password baru mudah diingat.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = oldPass, onValueChange = { oldPass = it },
                label = { Text("Password Lama") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = newPass, onValueChange = { newPass = it },
                label = { Text("Password Baru") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = confirmPass, onValueChange = { confirmPass = it },
                label = { Text("Konfirmasi Password Baru") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = newPass.isNotEmpty() && confirmPass.isNotEmpty() && newPass != confirmPass,
                supportingText = {
                    if (newPass.isNotEmpty() && confirmPass.isNotEmpty() && newPass != confirmPass) {
                        Text("Password tidak cocok!")
                    }
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    // Validasi Frontend Sederhana
                    if (newPass != confirmPass) {
                        alertTitle = "Ups!"
                        alertMessage = "Konfirmasi password tidak cocok."
                        alertType = AlertType.WARNING
                        showAlert = true
                    } else if (newPass.length < 6) {
                        alertTitle = "Terlalu Pendek"
                        alertMessage = "Password baru minimal 6 karakter ya."
                        alertType = AlertType.WARNING
                        showAlert = true
                    } else {
                        // Panggil ViewModel
                        viewModel.changePassword(
                            oldPass, newPass,
                            onSuccess = {
                                alertTitle = "Berhasil!"
                                alertMessage = "Password kamu berhasil diperbarui. Ingat baik-baik ya!"
                                alertType = AlertType.SUCCESS
                                showAlert = true
                            },
                            onError = { msg ->
                                alertTitle = "Gagal"
                                alertMessage = msg
                                alertType = AlertType.ERROR
                                showAlert = true
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !viewModel.isLoading,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Menyimpan...")
                } else {
                    Text("GANTI PASSWORD", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}