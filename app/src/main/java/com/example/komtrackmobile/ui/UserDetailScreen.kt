package com.example.komtrackmobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.komtrackmobile.data.User
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.utils.TokenManager
import retrofit2.HttpException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailScreen(userId: Long, onBack: () -> Unit) {
    val context = LocalContext.current
    val tokenManager = TokenManager(context)
    var user by remember { mutableStateOf<User?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(userId) {
        val token = tokenManager.getToken()
        if (token != null) {
            try {
                // Pastikan ID bukan 0
                if (userId == 0L) {
                    errorMessage = "ID User Salah (0). Cek Data Class User."
                } else {
                    user = RetrofitClient.instance.getUserDetail("Bearer $token", userId)
                }
            } catch (e: HttpException) {
                // Menangani Error 403 (Forbidden)
                if (e.code() == 403) {
                    errorMessage = "Akses Ditolak (403). Anda bukan Admin."
                } else if (e.code() == 404) {
                    errorMessage = "Data User tidak ditemukan di server."
                } else {
                    errorMessage = "Error Server: ${e.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "Gagal memuat: ${e.message}"
            }
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Anggota") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { inner ->
        Box(modifier = Modifier.padding(inner).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (errorMessage != null) {
                // Tampilkan Pesan Error (Misal: 403)
                Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(errorMessage ?: "", color = Color.Red, style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onBack) { Text("Kembali") }
                }
            } else {
                user?.let { u ->
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(u.namaLengkap, style = MaterialTheme.typography.headlineMedium)
                        Text(u.email, color = Color.Gray)
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("NIM: ${u.nim}")
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                                Text("Jabatan: ${u.jabatan ?: "-"}")
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                                Text("Divisi: ${u.divisi ?: "-"}")
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                                Text("Total Poin: ${u.totalPoin}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}