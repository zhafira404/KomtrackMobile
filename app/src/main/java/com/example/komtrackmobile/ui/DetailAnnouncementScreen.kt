package com.example.komtrackmobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.komtrackmobile.data.Pengumuman
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.utils.TokenManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailAnnouncementScreen(id: Int, onBack: () -> Unit, onEditClick: () -> Unit) {
    val context = LocalContext.current
    val tokenManager = TokenManager(context)
    val scope = rememberCoroutineScope()

    var pengumuman by remember { mutableStateOf<Pengumuman?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isAdmin by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(id) {
        val token = tokenManager.getToken()
        if (token != null) {
            isAdmin = tokenManager.getRole() == "ROLE_ADMIN"
            try {
                // Pastikan endpoint ini benar di ApiService (pakai Int)
                pengumuman = RetrofitClient.instance.getAnnouncementDetail("Bearer $token", id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            isLoading = false
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Info") },
            text = { Text("Yakin hapus?") },
            confirmButton = {
                Button(colors = ButtonDefaults.buttonColors(containerColor = Color.Red), onClick = {
                    showDeleteDialog = false
                    scope.launch {
                        try {
                            RetrofitClient.instance.deleteAnnouncement("Bearer ${tokenManager.getToken()}", id)
                            onBack()
                        } catch (e: Exception) { }
                    }
                }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Info") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                actions = {
                    if (isAdmin && pengumuman != null) {
                        IconButton(onClick = onEditClick) { Icon(Icons.Default.Edit, "Edit") }
                        IconButton(onClick = { showDeleteDialog = true }) { Icon(Icons.Default.Delete, "Hapus", tint = Color.Red) }
                    }
                }
            )
        }
    ) { inner ->
        Box(modifier = Modifier.padding(inner).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                pengumuman?.let { p ->
                    Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                        Text(p.judul, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DateRange, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(p.tanggalPosting.take(10), color = Color.Gray)
                        }
                        Divider(modifier = Modifier.padding(vertical = 16.dp))
                        Text(p.isi, style = MaterialTheme.typography.bodyLarge)
                    }
                } ?: Text("Data tidak ditemukan.", modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}