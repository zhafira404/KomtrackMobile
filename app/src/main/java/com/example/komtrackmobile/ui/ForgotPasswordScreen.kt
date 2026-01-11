package com.example.komtrackmobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.komtrackmobile.data.ForgotPasswordRequest
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.ui.components.AlertType
import com.example.komtrackmobile.ui.components.SweetAlert
import kotlinx.coroutines.launch
import retrofit2.HttpException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    onNavigateToConfirm: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }

    var showAlert by remember { mutableStateOf(false) }
    var alertTitle by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf("") }
    var alertType by remember { mutableStateOf(AlertType.SUCCESS) }

    SweetAlert(
        show = showAlert, title = alertTitle, message = alertMessage, type = alertType,
        onDismiss = { showAlert = false },
        onConfirm = { showAlert = false; if (alertType == AlertType.SUCCESS) onNavigateToConfirm(email) }
    )

    Scaffold(
        containerColor = Color.Transparent, // Transparan
        topBar = {
            TopAppBar(
                title = { Text("Lupa Password") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { inner ->
        Column(modifier = Modifier.padding(inner).padding(16.dp)) {

            // Kartu Penjelasan
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Masukkan email akunmu. Kami akan mengirimkan Kode OTP (Token) untuk mereset password.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        leadingIcon = { Icon(Icons.Default.Email, null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (email.isEmpty()) {
                                alertTitle = "Email Kosong"; alertMessage = "Isi email dulu."; alertType = AlertType.WARNING; showAlert = true
                            } else {
                                scope.launch {
                                    isSending = true
                                    try {
                                        RetrofitClient.instance.forgotPassword(ForgotPasswordRequest(email))
                                        alertTitle = "Kode Terkirim!"; alertMessage = "Cek Console Log Backend."; alertType = AlertType.SUCCESS; showAlert = true
                                    } catch (e: Exception) {
                                        alertTitle = "Gagal"; alertMessage = "Email tidak ditemukan / Error."; alertType = AlertType.ERROR; showAlert = true
                                    }
                                    isSending = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        enabled = !isSending
                    ) {
                        if(isSending) CircularProgressIndicator(color = Color.White) else Text("KIRIM KODE OTP")
                    }
                }
            }
        }
    }
}