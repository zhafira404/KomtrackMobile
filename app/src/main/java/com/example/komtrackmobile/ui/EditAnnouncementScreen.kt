package com.example.komtrackmobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.komtrackmobile.data.AnnouncementRequest
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.utils.TokenManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditAnnouncementScreen(id: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val tokenManager = TokenManager(context)
    val scope = rememberCoroutineScope()

    var judul by remember { mutableStateOf("") }
    var isi by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    // Load Data Awal
    LaunchedEffect(id) {
        val token = tokenManager.getToken()
        if (token != null) {
            try {
                val data = RetrofitClient.instance.getAnnouncementDetail("Bearer $token", id)
                judul = data.judul
                isi = data.isi
            } catch (e: Exception) {
                // Handle error
            }
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Pengumuman") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                }
            )
        }
    ) { inner ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize()) { CircularProgressIndicator(modifier = Modifier.align(androidx.compose.ui.Alignment.Center)) }
        } else {
            Column(modifier = Modifier.padding(inner).padding(16.dp)) {
                OutlinedTextField(
                    value = judul,
                    onValueChange = { judul = it },
                    label = { Text("Judul") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = isi,
                    onValueChange = { isi = it },
                    label = { Text("Isi Pengumuman") },
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    maxLines = 10
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        scope.launch {
                            isSaving = true
                            try {
                                val req = AnnouncementRequest(judul, isi)
                                RetrofitClient.instance.updateAnnouncement("Bearer ${tokenManager.getToken()}", id, req)
                                onBack() // Kembali setelah sukses
                            } catch (e: Exception) {
                                // Handle error
                            }
                            isSaving = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSaving
                ) {
                    Text(if (isSaving) "Menyimpan..." else "SIMPAN PERUBAHAN")
                }
            }
        }
    }
}