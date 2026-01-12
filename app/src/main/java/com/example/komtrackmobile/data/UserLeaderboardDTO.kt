package com.example.komtrackmobile.data

import com.google.gson.annotations.SerializedName

data class UserLeaderboardDTO(
    val id: Long,
    val namaLengkap: String,
    val email: String,
    val nim: String,
    val jabatan: String,
    val divisi: String,

    @SerializedName("totalPoin")
    val totalPoin: Int
)