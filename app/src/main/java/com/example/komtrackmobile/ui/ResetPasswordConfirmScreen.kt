package com.example.komtrackmobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.komtrackmobile.data.ResetPasswordConfirmRequest
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.ui.components.AlertType
import com.example.komtrackmobile.ui.components.SweetAlert
import kotlinx.coroutines.launch
import retrofit2.HttpException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResetPasswordConfirmScreen(email: String, onBackToLogin: () -> Unit) {
    val scope = rememberCoroutineScope()
    var token by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    var showAlert by remember { mutableStateOf(false) }
    var alertTitle by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf("") }
    var alertType by remember { mutableStateOf(AlertType.SUCCESS) }

    SweetAlert(
        show = showAlert, title = alertTitle, message = alertMessage, type = alertType,
        onDismiss = { showAlert = false },
        onConfirm = { showAlert = false; if (alertType == AlertType.SUCCESS) onBackToLogin() }
    )

    Scaffold(
        containerColor = Color.Transparent, // Transparan
        topBar = { TopAppBar(title = { Text("Atur Ulang Password") }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {

            Text("Email: $email", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Langkah Terakhir", fontWeight = FontWeight.Bold)
                    Text("Masukkan OTP dari Console dan password baru.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = token, onValueChange = { token = it },
                        label = { Text("Kode OTP (6 Digit)") },
                        placeholder = { Text("Contoh: 123456") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = newPassword, onValueChange = { newPassword = it },
                        label = { Text("Password Baru") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (token.isEmpty() || newPassword.isEmpty()) {
                                alertTitle = "Data Kurang"; alertMessage = "Isi OTP dan Password."; alertType = AlertType.WARNING; showAlert = true
                            } else {
                                scope.launch {
                                    loading = true
                                    try {
                                        val req = ResetPasswordConfirmRequest(email, token, newPassword)
                                        RetrofitClient.instance.resetPasswordConfirm(req)
                                        alertTitle = "Berhasil!"; alertMessage = "Password diubah."; alertType = AlertType.SUCCESS; showAlert = true
                                    } catch (e: Exception) {
                                        alertTitle = "Gagal"; alertMessage = "OTP Salah / Error."; alertType = AlertType.ERROR; showAlert = true
                                    }
                                    loading = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !loading
                    ) {
                        if (loading) CircularProgressIndicator(color = Color.White) else Text("UBAH PASSWORD")
                    }
                }
            }
        }
    }
}