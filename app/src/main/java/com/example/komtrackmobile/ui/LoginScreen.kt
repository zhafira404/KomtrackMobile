package com.example.komtrackmobile.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.komtrackmobile.R
import com.example.komtrackmobile.ui.components.AlertType
import com.example.komtrackmobile.ui.components.SweetAlert

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    onForgotClick: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    // STATE POPUP
    var showAlert by remember { mutableStateOf(false) }
    var alertTitle by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf("") }
    var alertType by remember { mutableStateOf(AlertType.SUCCESS) }

    SweetAlert(
        show = showAlert, title = alertTitle, message = alertMessage, type = alertType,
        onDismiss = { showAlert = false },
        onConfirm = { showAlert = false; if (alertType == AlertType.SUCCESS) onLoginSuccess() }
    )

    // Layout Utama (Tanpa Background Sendiri, biar Background Animasi MainActivity terlihat)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()), // Bisa discroll kalau layar kecil
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // --- LOGO & JUDUL ---
        Image(
            painter = painterResource(id = R.drawable.logokomtrack),
            contentDescription = "Logo",
            modifier = Modifier.size(120.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "KOMTRACK",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary // Warna Ungu Tema
        )
        Text(
            text = "Monitor Keaktifan Komnet",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary // Warna Lavender
        )

        Spacer(modifier = Modifier.height(32.dp))

        // --- FORM INPUT (KARTU GLASSMORPHISM) ---
        Card(
            // Warna putih semi-transparan biar elegan & animasi belakang kelihatan dikit
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), // Flat biar modern
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {

                // Input Email
                OutlinedTextField(
                    value = viewModel.emailOrNim,
                    onValueChange = { viewModel.emailOrNim = it },
                    label = { Text("Email atau NIM") },
                    leadingIcon = { Icon(Icons.Default.Email, null, tint = MaterialTheme.colorScheme.primary) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    // Menggunakan warna default tema (Ungu)
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Input Password
                OutlinedTextField(
                    value = viewModel.password,
                    onValueChange = { viewModel.password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, null, tint = MaterialTheme.colorScheme.primary) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Tombol Lupa Password
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    TextButton(onClick = onForgotClick) {
                        Text("Lupa Password?", color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tombol Masuk
                Button(
                    onClick = {
                        viewModel.login { success, message ->
                            alertTitle = if (success) "Berhasil" else "Gagal"
                            alertMessage = message
                            alertType = if (success) AlertType.SUCCESS else AlertType.ERROR
                            showAlert = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    // Warna tombol mengikuti tema (Ungu)
                    enabled = !viewModel.isLoading
                ) {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("MASUK", fontSize = MaterialTheme.typography.titleMedium.fontSize, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Link Daftar
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Belum punya akun? ", color = MaterialTheme.colorScheme.onSurface)
            TextButton(onClick = onRegisterClick) {
                Text("Daftar Sekarang", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(32.dp)) // Spacer bawah biar gak mentok
    }
}