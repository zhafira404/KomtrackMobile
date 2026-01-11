package com.example.komtrackmobile.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.komtrackmobile.data.UserLeaderboardDTO
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.utils.TokenManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// PERHATIKAN: Ubah (Int) -> Unit menjadi (Long) -> Unit
fun AdminDashboardScreen(onBack: () -> Unit, onUserClick: (Long) -> Unit) {
    val context = LocalContext.current
    val tokenManager = TokenManager(context)
    val scope = rememberCoroutineScope()

    var userList by remember { mutableStateOf<List<UserLeaderboardDTO>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Search State (Saya kembalikan fitur Search yang tadi sudah kita buat biar gak hilang)
    var searchQuery by remember { mutableStateOf("") }
    var searchJob: Job? = null

    fun loadUsers(query: String) {
        searchJob?.cancel()
        searchJob = scope.launch {
            if (query.isNotEmpty()) delay(500)
            val token = tokenManager.getToken()
            if (token != null) {
                isLoading = true
                try {
                    val users = if (query.isEmpty()) {
                        RetrofitClient.instance.getAllUsers("Bearer $token")
                    } else {
                        RetrofitClient.instance.searchUsers("Bearer $token", query)
                    }

                    userList = users
                        .filter { !it.jabatan.contains("Admin", ignoreCase = true) } // Filter Admin
                        .sortedByDescending { it.totalPoin }
                } catch (e: Exception) { }
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { loadUsers("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Monitoring Keaktifan") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }) }
    ) { inner ->
        Column(modifier = Modifier.padding(inner).padding(16.dp)) {
            // SEARCH BAR (Jangan lupa fitur ini!)
            androidx.compose.material3.OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    loadUsers(it)
                },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                placeholder = { Text("Cari anggota...") },
                singleLine = true
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else {
                if (userList.isNotEmpty()) {
                    // Tampilkan MVP kalau tidak sedang search
                    if (searchQuery.isEmpty()) {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("👑 The Real MVP", fontWeight = FontWeight.Bold)
                                Text(userList[0].namaLengkap, style = MaterialTheme.typography.headlineSmall)
                                Text("${userList[0].totalPoin} Poin", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }

                    Text("Leaderboard Anggota", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(userList) { index, user ->
                            // user.id sekarang Long, dan onUserClick sekarang terima Long. COCOK! ✅
                            UserItem(index + 1, user, onClick = { onUserClick(user.id) })
                        }
                    }
                } else {
                    Text("Data tidak ditemukan.", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun UserItem(rank: Int, user: UserLeaderboardDTO, onClick: () -> Unit) {
    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("#$rank", fontWeight = FontWeight.Bold, color = Color.Gray, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(user.namaLengkap, fontWeight = FontWeight.Bold)
                Text("${user.divisi}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
            Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(20.dp))
            Text("${user.totalPoin}", fontWeight = FontWeight.Bold)
        }
    }
}