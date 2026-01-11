package com.example.komtrackmobile.data

import com.google.gson.annotations.SerializedName

data class User(
    // KITA TANGKAP SEMUA KEMUNGKINAN NAMA ID
    @SerializedName("id", alternate = ["user_id", "userId", "id_user"])
    val id: Long,

    @SerializedName("namaLengkap", alternate = ["nama", "name", "full_name"])
    val namaLengkap: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("nim")
    val nim: String,

    @SerializedName("jabatan")
    val jabatan: String? = null,

    @SerializedName("divisi")
    val divisi: String? = null,

    @SerializedName("role")
    val role: String? = null,

    @SerializedName("totalPoin", alternate = ["points", "poin", "total_point"])
    val totalPoin: Int
)