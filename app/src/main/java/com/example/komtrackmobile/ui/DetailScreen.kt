package com.example.komtrackmobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.komtrackmobile.ui.components.AlertType
import com.example.komtrackmobile.ui.components.SweetAlert

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    kegiatanId: Int,
    namaPlaceholder: String,
    onBack: () -> Unit,
    onEditClick: () -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    // Memuat data saat layar dibuka
    LaunchedEffect(kegiatanId) {
        if (kegiatanId != 0) {
            viewModel.loadDetail(kegiatanId)
        }
    }

    val kegiatan = viewModel.kegiatanDetail
    val errorMessage = viewModel.errorMessage

    // --- DIALOG STATE ---
    var showAbsenDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var inputKode by remember { mutableStateOf("") }

    // Popup SweetAlert
    var showAlert by remember { mutableStateOf(false) }
    var alertTitle by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf("") }
    var alertType by remember { mutableStateOf(AlertType.SUCCESS) }

    SweetAlert(
        show = showAlert,
        title = alertTitle,
        message = alertMessage,
        type = alertType,
        onDismiss = { showAlert = false },
        onConfirm = {
            showAlert = false
            // [PENTING]: Jika tipe SUCCESS dan pesannya tentang hapus, kembali ke halaman sebelumnya
            if (alertType == AlertType.SUCCESS && alertMessage.contains("dihapus")) {
                onBack()
            }
        }
    )

    // 1. DIALOG INPUT TOKEN ABSEN
    if (showAbsenDialog) {
        AlertDialog(
            onDismissRequest = { showAbsenDialog = false },
            title = { Text("Absensi Kegiatan") },
            text = {
                Column {
                    Text("Masukkan Token Kegiatan:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputKode,
                        onValueChange = { inputKode = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Contoh: KOMNET2024") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showAbsenDialog = false
                    val kodeAsli = kegiatan?.kodeValidasi ?: ""
                    // Validasi Token
                    if (!inputKode.equals(kodeAsli, ignoreCase = true)) {
                        alertTitle = "Gagal"
                        alertMessage = "Token salah! Silakan tanya panitia."
                        alertType = AlertType.ERROR
                        showAlert = true
                    } else {
                        viewModel.doAbsensi(kegiatanId, inputKode, kodeAsli, kegiatan?.poin ?: 0) {
                            alertTitle = "Sukses"
                            alertMessage = "Absensi berhasil dicatat!"
                            alertType = AlertType.SUCCESS
                            showAlert = true
                        }
                    }
                }) { Text("Kirim") }
            },
            dismissButton = { TextButton(onClick = { showAbsenDialog = false }) { Text("Batal") } }
        )
    }

    // 2. DIALOG HAPUS (DIPERBAIKI)
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Kegiatan?") },
            text = { Text("Data tidak bisa dikembalikan. Yakin hapus?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    enabled = !viewModel.isProcessing,
                    onClick = {
                        // [FIX]: Memanggil deleteKegiatan dengan callback lengkap
                        viewModel.deleteKegiatan(
                            kegiatanId = kegiatanId,
                            onSuccess = {
                                showDeleteDialog = false
                                alertTitle = "Terhapus"
                                alertMessage = "Kegiatan telah dihapus."
                                alertType = AlertType.SUCCESS
                                showAlert = true
                            },
                            onError = { errorMsg ->
                                showDeleteDialog = false
                                alertTitle = "Gagal"
                                alertMessage = errorMsg
                                alertType = AlertType.ERROR
                                showAlert = true
                            }
                        )
                    }
                ) {
                    if (viewModel.isProcessing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Text("Hapus")
                    }
                }
            },
            dismissButton = {
                if (!viewModel.isProcessing) {
                    TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Kegiatan") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                actions = {
                    if (viewModel.isAdmin && kegiatan != null) {
                        IconButton(onClick = onEditClick) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            )
        }
    ) { inner ->
        // LOGIC LOADING & ERROR
        if (kegiatan == null) {
            Box(modifier = Modifier.fillMaxSize().padding(inner), contentAlignment = Alignment.Center) {
                if (errorMessage != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Warning, null, tint = Color.Red)
                        Text("Error: $errorMessage", color = Color.Red)
                        Button(onClick = { viewModel.loadDetail(kegiatanId) }) { Text("Coba Lagi") }
                    }
                } else {
                    CircularProgressIndicator()
                }
            }
        } else {
            // --- TAMPILAN DATA ---
            Column(
                modifier = Modifier
                    .padding(inner)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // KARTU HEADER
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(kegiatan.namaKegiatan, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Lokasi
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(kegiatan.lokasi, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // DESKRIPSI & POIN
                Text("Deskripsi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(kegiatan.deskripsi, style = MaterialTheme.typography.bodyMedium)

                Spacer(modifier = Modifier.height(16.dp))

                // Highlight Poin
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Star, null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Poin Partisipasi: ${kegiatan.poin} Poin",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))

                // --- BAGIAN KHUSUS ADMIN / USER ---
                if (viewModel.isAdmin) {
                    // TAMPILAN ADMIN
                    Text("Panel Admin", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Rekap Kehadiran (${viewModel.rekapList.size})", fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Loop Rekap
                    viewModel.rekapList.forEach { absen ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Person, null, modifier = Modifier.size(20.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(absen.user?.namaLengkap ?: "User", fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    absen.waktuAbsensi.take(16).replace("T", " "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Tombol Hapus
                    Button(
                        onClick = { showDeleteDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Delete, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("HAPUS KEGIATAN")
                    }

                } else {
                    // TAMPILAN USER BIASA
                    Spacer(modifier = Modifier.weight(1f))
                    // Tombol Absen
                    Button(
                        onClick = {
                            inputKode = ""
                            showAbsenDialog = true
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("ABSEN SEKARANG")
                    }
                }
            }
        }
    }
}