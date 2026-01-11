package com.example.komtrackmobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.komtrackmobile.data.EditProfileRequest
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.utils.TokenManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val tokenManager = TokenManager(context)
    val scope = rememberCoroutineScope()

    // State Form
    var nama by remember { mutableStateOf("") }
    var jabatan by remember { mutableStateOf("") }
    var divisi by remember { mutableStateOf("") }

    // State Loading
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    // --- LOAD DATA AWAL ---
    LaunchedEffect(Unit) {
        val token = tokenManager.getToken()
        if (token != null) {
            try {
                // Ambil data user sekarang agar form terisi
                val user = RetrofitClient.instance.getProfile("Bearer $token")

                // Isi ke TextField
                nama = user.namaLengkap
                jabatan = user.jabatan ?: ""
                divisi = user.divisi ?: ""

            } catch (e: Exception) {
                // Error silent
            }
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profil") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { inner ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize()) { CircularProgressIndicator(modifier = Modifier.align(androidx.compose.ui.Alignment.Center)) }
        } else {
            Column(modifier = Modifier.padding(inner).padding(16.dp)) {
                // Input Fields
                OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Lengkap") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = jabatan, onValueChange = { jabatan = it }, label = { Text("Jabatan") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = divisi, onValueChange = { divisi = it }, label = { Text("Divisi") }, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(24.dp))

                // Tombol Simpan
                Button(
                    onClick = {
                        scope.launch {
                            isSaving = true
                            try {
                                val req = EditProfileRequest(nama, jabatan, divisi)
                                RetrofitClient.instance.updateProfile("Bearer ${tokenManager.getToken()}", req)
                                onBack() // Kembali setelah sukses
                            } catch (e: Exception) {
                                // Handle error jika perlu
                            }
                            isSaving = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSaving
                ) {
                    Text(if (isSaving) "Menyimpan..." else "SIMPAN")
                }
            }
        }
    }
}