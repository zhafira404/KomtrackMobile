package com.example.komtrackmobile.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.komtrackmobile.data.KegiatanRequest
import com.example.komtrackmobile.network.RetrofitClient
import com.example.komtrackmobile.ui.components.AlertType
import com.example.komtrackmobile.ui.components.SweetAlert
import com.example.komtrackmobile.utils.TokenManager
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditActivityScreen(kegiatanId: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val tokenManager = TokenManager(context)
    val scope = rememberCoroutineScope()

    var nama by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var lokasi by remember { mutableStateOf("") }
    var poinStr by remember { mutableStateOf("") }
    var kodeToken by remember { mutableStateOf("") }
    var tanggalDisplay by remember { mutableStateOf("") }
    var tanggalBackend by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(true) }
    var isSending by remember { mutableStateOf(false) }

    var showAlert by remember { mutableStateOf(false) }
    var alertTitle by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf("") }
    var alertType by remember { mutableStateOf(AlertType.SUCCESS) }

    SweetAlert(show = showAlert, title = alertTitle, message = alertMessage, type = alertType, onDismiss = { showAlert = false }, onConfirm = { showAlert = false; if (alertType == AlertType.SUCCESS) onBack() })

    LaunchedEffect(Unit) {
        val token = tokenManager.getToken()
        if (token != null) {
            try {
                val data = RetrofitClient.instance.getKegiatanDetail("Bearer $token", kegiatanId)
                nama = data.namaKegiatan
                deskripsi = data.deskripsi
                lokasi = data.lokasi
                poinStr = data.poin.toString()
                kodeToken = data.kodeValidasi ?: ""
                tanggalBackend = data.tanggalKegiatan

                val parts = data.tanggalKegiatan.split("T")
                if (parts.isNotEmpty()) tanggalDisplay = parts[0] + " (Jam " + (if(parts.size > 1) parts[1].take(5) else "??") + ")"

            } catch (e: Exception) {}
        }
        isLoading = false
    }

    val calendar = Calendar.getInstance()
    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute ->
            val jamStr = String.format(Locale.getDefault(), "%02d:%02d:00", hour, minute)
            val datePart = tanggalBackend.substringBefore("T")
            tanggalBackend = "${datePart}T$jamStr"
            tanggalDisplay = "$datePart $hour:$minute"
        },
        calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true
    )
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            val tglStr = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day)
            tanggalBackend = "${tglStr}T00:00:00"
            timePickerDialog.show()
        },
        calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Edit Kegiatan") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }) }
    ) { inner ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) { CircularProgressIndicator() }
        } else {
            Column(modifier = Modifier.padding(inner).padding(16.dp).verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = nama, onValueChange = {nama=it}, label={Text("Nama Kegiatan")}, modifier=Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = deskripsi, onValueChange = {deskripsi=it}, label={Text("Deskripsi")}, modifier=Modifier.fillMaxWidth(), minLines=3)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = lokasi, onValueChange = {lokasi=it}, label={Text("Lokasi")}, modifier=Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = kodeToken, onValueChange = {kodeToken=it.uppercase()}, label={Text("Kode Token")}, modifier=Modifier.fillMaxWidth(), leadingIcon={Icon(Icons.Default.Lock, null)})
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = poinStr, onValueChange = {poinStr=it}, label={Text("Poin")}, modifier=Modifier.fillMaxWidth(), keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number))
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = tanggalDisplay, onValueChange = {}, label = { Text("Tanggal & Jam") },
                    modifier = Modifier.fillMaxWidth().clickable { datePickerDialog.show() },
                    enabled = false, readOnly = true,
                    trailingIcon = { IconButton(onClick = { datePickerDialog.show() }) { Icon(Icons.Default.DateRange, null) } }
                )

                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = {
                    scope.launch {
                        isSending = true
                        val token = tokenManager.getToken()
                        if (token != null) {
                            try {
                                val req = KegiatanRequest(
                                    namaKegiatan = nama,
                                    deskripsi = deskripsi,
                                    lokasi = lokasi,
                                    poin = poinStr.toIntOrNull() ?: 0,
                                    tanggalKegiatan = tanggalBackend,
                                    kodeValidasi = kodeToken
                                )
                                RetrofitClient.instance.updateKegiatan("Bearer $token", kegiatanId, req)
                                alertTitle = "Berhasil"
                                alertMessage = "Data kegiatan diperbarui."
                                alertType = AlertType.SUCCESS
                                showAlert = true
                            } catch (e: Exception) {
                                alertTitle = "Gagal"
                                alertMessage = e.message ?: "Error"
                                alertType = AlertType.ERROR
                                showAlert = true
                            }
                        }
                        isSending = false
                    }
                }, modifier = Modifier.fillMaxWidth(), enabled = !isSending) {
                    Text(if(isSending) "Menyimpan..." else "UPDATE KEGIATAN")
                }
            }
        }
    }
}