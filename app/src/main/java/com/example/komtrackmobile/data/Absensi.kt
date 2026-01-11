package com.example.komtrackmobile.data

data class Absensi(
    val id: Int,
    val statusKehadiran: String,
    val waktuAbsensi: String, // Format ISO dari backend
    val kegiatan: Kegiatan,   // Detail kegiatannya
    val user: User? = null    // Data user (penting buat Admin liat siapa yg absen)
)