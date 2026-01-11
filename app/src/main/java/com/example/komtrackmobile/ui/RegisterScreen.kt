package com.example.komtrackmobile.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.komtrackmobile.R
import com.example.komtrackmobile.data.RegisterRequest
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.ui.components.AlertType
import com.example.komtrackmobile.ui.components.SweetAlert
import kotlinx.coroutines.launch
import retrofit2.HttpException
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBackToLogin: () -> Unit
) {
    val scope = rememberCoroutineScope()

    // State Form
    var nama by remember { mutableStateOf("") }
    var nim by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var jabatan by remember { mutableStateOf("") }
    var divisi by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }

    // State Popup
    var showAlert by remember { mutableStateOf(false) }
    var alertTitle by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf("") }
    var alertType by remember { mutableStateOf(AlertType.SUCCESS) }

    SweetAlert(
        show = showAlert, title = alertTitle, message = alertMessage, type = alertType,
        onDismiss = { showAlert = false },
        onConfirm = { showAlert = false; if (alertType == AlertType.SUCCESS) onRegisterSuccess() }
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Daftar Akun") },
                navigationIcon = { IconButton(onClick = onBackToLogin) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.logokomtrack),
                contentDescription = null,
                modifier = Modifier.size(80.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text("Gabung Komtrack", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    // INPUT FIELDS
                    OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Lengkap") }, leadingIcon = { Icon(Icons.Default.Person, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = nim, onValueChange = { nim = it }, label = { Text("NIM") }, leadingIcon = { Icon(Icons.Default.Badge, null) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, leadingIcon = { Icon(Icons.Default.Email, null) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = jabatan, onValueChange = { jabatan = it }, label = { Text("Jabatan") }, leadingIcon = { Icon(Icons.Default.Work, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = divisi, onValueChange = { divisi = it }, label = { Text("Divisi") }, leadingIcon = { Icon(Icons.Default.Group, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, leadingIcon = { Icon(Icons.Default.Lock, null) }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (nama.isEmpty() || nim.isEmpty() || email.isEmpty() || password.isEmpty() || jabatan.isEmpty() || divisi.isEmpty()) {
                                alertTitle = "Data Belum Lengkap"
                                alertMessage = "Mohon isi semua kolom."
                                alertType = AlertType.WARNING
                                showAlert = true
                            } else {
                                scope.launch {
                                    isLoading = true
                                    try {
                                        // [SOLUSI 1: AUTO TRIM]
                                        // Kita pakai .trim() di semua input agar spasi yang tidak sengaja terhapus otomatis
                                        val req = RegisterRequest(
                                            namaLengkap = nama.trim(),
                                            email = email.trim(),
                                            nim = nim.trim(),
                                            password = password.trim(),
                                            jabatan = jabatan.trim(),
                                            divisi = divisi.trim()
                                        )

                                        RetrofitClient.instance.registerUser(req)

                                        alertTitle = "Berhasil"
                                        alertMessage = "Akun berhasil dibuat. Silakan login."
                                        alertType = AlertType.SUCCESS
                                        showAlert = true

                                    } catch (e: HttpException) {
                                        // [SOLUSI 2: PARSING JSON LEBIH PINTAR]
                                        // Agar tidak muncul {"email": "..."} tapi langsung pesannya saja
                                        var errorBodyStr = ""
                                        try {
                                            errorBodyStr = e.response()?.errorBody()?.string() ?: ""
                                            val json = JSONObject(errorBodyStr)

                                            // Cek berbagai kemungkinan key error dari server
                                            if (json.has("email")) {
                                                alertMessage = json.getString("email") // Ambil pesan "Format email tidak valid"
                                            } else if (json.has("nim")) {
                                                alertMessage = json.getString("nim")
                                            } else if (json.has("message")) {
                                                alertMessage = json.getString("message")
                                            } else if (json.has("error")) {
                                                alertMessage = json.getString("error")
                                            } else {
                                                // Kalau formatnya lain, ambil value pertama yang ditemukan
                                                val keys = json.keys()
                                                if (keys.hasNext()) {
                                                    val key = keys.next()
                                                    alertMessage = json.getString(key)
                                                } else {
                                                    alertMessage = "Gagal mendaftar."
                                                }
                                            }
                                        } catch (ex: Exception) {
                                            // Fallback kalau bukan JSON
                                            alertMessage = if (errorBodyStr.isNotEmpty()) errorBodyStr else "Gagal mendaftar (Server Error)."
                                        }

                                        alertTitle = "Gagal Daftar"
                                        alertType = AlertType.ERROR
                                        showAlert = true

                                    } catch (e: Exception) {
                                        alertTitle = "Error Aplikasi"
                                        alertMessage = "Terjadi kesalahan: ${e.message}"
                                        alertType = AlertType.ERROR
                                        showAlert = true
                                    }
                                    isLoading = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) CircularProgressIndicator(color = Color.White) else Text("DAFTAR SEKARANG")
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}