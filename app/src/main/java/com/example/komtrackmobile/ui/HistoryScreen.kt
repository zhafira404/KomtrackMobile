package com.example.komtrackmobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.komtrackmobile.data.Absensi
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.utils.TokenManager
import kotlinx.coroutines.launch

// VIEWMODEL
class HistoryViewModel(application: android.app.Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application.applicationContext)
    var historyList by mutableStateOf<List<Absensi>>(emptyList())
    var isLoading by mutableStateOf(false)

    fun loadHistory() {
        viewModelScope.launch {
            isLoading = true
            val token = tokenManager.getToken()
            if (token != null) {
                try {
                    historyList = RetrofitClient.instance.getMyHistory("Bearer $token")
                } catch (e: Exception) {
                    // Handle error silent
                }
            }
            isLoading = false
        }
    }
}

// UI SCREEN
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(onBack: () -> Unit) {
    val viewModel: HistoryViewModel = viewModel()

    LaunchedEffect(Unit) { viewModel.loadHistory() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Absensi") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { inner ->
        if (viewModel.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (viewModel.historyList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Belum ada riwayat absensi.", color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.padding(inner).fillMaxSize()) {
                items(viewModel.historyList) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.DateRange, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(item.kegiatan.namaKegiatan, fontWeight = FontWeight.Bold)
                                Text("Waktu: ${item.waktuAbsensi.take(16).replace("T", " ")}", style = MaterialTheme.typography.bodySmall)
                                Text("Status: ${item.statusKehadiran}", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text("+${item.kegiatan.poin} Poin", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}