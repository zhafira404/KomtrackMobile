package com.example.komtrackmobile.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.komtrackmobile.R
import com.example.komtrackmobile.data.Kegiatan
import com.example.komtrackmobile.data.Pengumuman

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    onItemClick: (Kegiatan) -> Unit,
    onProfileClick: () -> Unit,
    onAboutClick: () -> Unit,
    onAdminMonitorClick: () -> Unit,
    onAdminAnnounceClick: () -> Unit,
    onAdminAddActivityClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onAnnouncementClick: (Int) -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadData(onLogout) }

    // State untuk Search
    var searchQuery by remember { mutableStateOf("") }

    // Dialog Logout
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Logout") },
            text = { Text("Yakin ingin keluar?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = { showLogoutDialog = false; viewModel.logout(onLogout) }
                ) { Text("Keluar") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = {
            // --- HEADER BERANDA ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Klik Profil untuk ke halaman profil
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onProfileClick() }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logokomtrack),
                        contentDescription = "Logo",
                        modifier = Modifier.size(45.dp).clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        val roleText = if (viewModel.isAdmin) "Admin" else "Anggota"
                        Text("Halo $roleText,", style = MaterialTheme.typography.bodySmall)
                        Text(viewModel.namaUser, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }

                // Tombol Logout
                IconButton(onClick = { showLogoutDialog = true }) {
                    Icon(Icons.Default.ExitToApp, null, tint = MaterialTheme.colorScheme.error)
                }
            }
        },
        floatingActionButton = {
            if (viewModel.isAdmin) {
                ExtendedFloatingActionButton(
                    onClick = onAdminAddActivityClick,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("Kegiatan") }
                )
            }
        }
    ) { inner ->
        if (viewModel.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 80.dp),
                modifier = Modifier.padding(inner).fillMaxSize()
            ) {
                // Tombol Refresh Kecil
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(end = 16.dp), contentAlignment = Alignment.CenterEnd) {
                        TextButton(onClick = { viewModel.loadData(onLogout) }) { Text("Refresh") }
                    }
                }

                // --- [SEARCH BAR DITAMBAHKAN KEMBALI DI SINI] ---
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        placeholder = { Text("Cari kegiatan...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
                // ------------------------------------------------

                if (!viewModel.isAdmin) {
                    item { PoinCard(viewModel.totalPoin) }
                }

                // Menu Navigasi
                item {
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        MenuIcon(Icons.Default.Info, "Tentang", onClick = onAboutClick)
                        if (!viewModel.isAdmin) MenuIcon(Icons.Default.DateRange, "Riwayat", onClick = onHistoryClick)
                        if (viewModel.isAdmin) {
                            MenuIcon(Icons.Default.Notifications, "Buat Info", onClick = onAdminAnnounceClick)
                            MenuIcon(Icons.Default.List, "Monitoring", onClick = onAdminMonitorClick)
                        }
                    }
                }

                // List Pengumuman
                item { SectionHeader("Pengumuman Terbaru") }
                if (viewModel.pengumumanList.isEmpty()) {
                    item { Text("Belum ada info.", modifier = Modifier.padding(16.dp)) }
                } else {
                    item {
                        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(viewModel.pengumumanList) { p ->
                                PengumumanCard(p, viewModel.isAdmin, onClick = { onAnnouncementClick(p.id) }, onDeleteClick = {})
                            }
                        }
                    }
                }

                // List Kegiatan (Dengan Filter Search)
                item { SectionHeader("Kegiatan Mendatang") }

                // Logic Filter Kegiatan
                val filteredList = if (searchQuery.isEmpty()) {
                    viewModel.kegiatanList
                } else {
                    viewModel.kegiatanList.filter {
                        it.namaKegiatan.contains(searchQuery, ignoreCase = true)
                    }
                }

                if (filteredList.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text("Tidak ada kegiatan ditemukan.", color = Color.Gray)
                        }
                    }
                } else {
                    items(filteredList) { k ->
                        KegiatanItemPro(k, onClick = { onItemClick(k) })
                    }
                }
            }
        }
    }
}

// --- KOMPONEN UI ---

@Composable
fun PoinCard(totalPoin: Int) {
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp).height(120.dp), shape = RoundedCornerShape(16.dp)) {
        Box(modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xFF4A90E2), Color(0xFF0056B3))))) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Total Poin", color = Color.White)
                Text("$totalPoin", style = MaterialTheme.typography.displayLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
}

@Composable
fun MenuIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Card(shape = CircleShape, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer), modifier = Modifier.size(50.dp)) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(icon, null) }
        }
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun PengumumanCard(p: Pengumuman, isAdmin: Boolean, onClick: () -> Unit, onDeleteClick: () -> Unit) {
    Card(modifier = Modifier.width(260.dp).height(130.dp).clickable { onClick() }) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(p.judul, fontWeight = FontWeight.Bold)
            Text(p.tanggalPosting.take(10))
        }
    }
}

@Composable
fun KegiatanItemPro(k: Kegiatan, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clickable { onClick() }) {
        Row(modifier = Modifier.padding(16.dp)) {
            Text(k.namaKegiatan, modifier = Modifier.weight(1f))
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(4.dp)
            ) {
                Text("${k.poin} Poin", modifier = Modifier.padding(4.dp), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}