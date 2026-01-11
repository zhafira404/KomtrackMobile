package com.example.komtrackmobile.data

import com.google.gson.annotations.SerializedName

data class PoinResponse(
    @SerializedName("namaLengkap")
    val namaLengkap: String? = null,

    @SerializedName("nim")
    val nim: String? = null,

    @SerializedName("totalPoin")
    val totalPoin: Int = 0,

    // Tambahan untuk role, jika backend mengirimnya di sini
    @SerializedName("role")
    val role: String? = "ROLE_ANGGOTA"
)