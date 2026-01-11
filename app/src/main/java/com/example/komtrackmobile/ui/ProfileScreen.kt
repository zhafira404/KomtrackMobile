package com.example.komtrackmobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit, // Callback ke LoginScreen
    isDarkTheme: Boolean,
    onThemeChanged: (Boolean) -> Unit,
    onEditProfileClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadProfile() }

    // --- STATE POPUP ---
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    // 1. POPUP LOGOUT
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Yakin ingin keluar?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout(onLogout) // Panggil fungsi logout
                    }
                ) { Text("Keluar") }
            },
            dismissButton = { TextButton(onClick = { showLogoutDialog = false }) { Text("Batal") } }
        )
    }

    // 2. POPUP HAPUS AKUN (Yang kamu minta)
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Akun Permanen") },
            text = { Text("PERINGATAN: Akun yang dihapus tidak bisa dikembalikan. Yakin?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    onClick = {
                        showDeleteDialog = false
                        // Panggil Logic Hapus di ViewModel
                        viewModel.deleteAccount(onSuccess = onLogout)
                    }
                ) { Text("Ya, Hapus") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil Saya") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = onEditProfileClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Profil")
                    }
                }
            )
        }
    ) { inner ->
        if (viewModel.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            Column(modifier = Modifier.padding(inner).fillMaxSize().verticalScroll(rememberScrollState())) {
                // Header Profil
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                            Text(viewModel.user?.namaLengkap?.take(1) ?: "?", style = MaterialTheme.typography.displayMedium)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(viewModel.user?.namaLengkap ?: "User", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(viewModel.user?.email ?: "", color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        SuggestionChip(onClick = {}, label = { Text("${viewModel.user?.totalPoin ?: 0} Poin") })
                    }
                }
                Divider()

                // Menu
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Pengaturan", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))

                    ProfileMenuItem(Icons.Default.Lock, "Ganti Password", onClick = onChangePasswordClick)

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tema Gelap", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = isDarkTheme, onCheckedChange = onThemeChanged)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Zona Bahaya", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)

                    // Tombol Logout -> Trigger Popup
                    ProfileMenuItem(Icons.Default.ExitToApp, "Logout", Color.Red) {
                        showLogoutDialog = true
                    }

                    // Tombol Hapus Akun -> Trigger Popup
                    ProfileMenuItem(Icons.Default.Delete, "Hapus Akun", Color.Red) {
                        showDeleteDialog = true
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileMenuItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, color: Color = MaterialTheme.colorScheme.onSurface, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = color)
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, color = color)
    }
}