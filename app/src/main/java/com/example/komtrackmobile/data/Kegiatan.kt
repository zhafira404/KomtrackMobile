package com.example.komtrackmobile.data

import com.google.gson.annotations.SerializedName

data class Kegiatan(
    val id: Int,
    val namaKegiatan: String,
    val deskripsi: String,
    val tanggalKegiatan: String,
    val lokasi: String,
    val poin: Int,

    // TAMBAHAN: Kode Unik Absen (nullable biar aman kalau data lama gak punya)
    @SerializedName("kodeValidasi")
    val kodeValidasi: String? = "KOMNET$id" // Default kalau null
)