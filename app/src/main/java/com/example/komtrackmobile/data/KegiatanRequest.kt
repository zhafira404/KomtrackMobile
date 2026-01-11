package com.example.komtrackmobile.data

import com.google.gson.annotations.SerializedName

data class KegiatanRequest(
    @SerializedName("namaKegiatan")
    val namaKegiatan: String,

    @SerializedName("deskripsi")
    val deskripsi: String,

    @SerializedName("lokasi")
    val lokasi: String,

    @SerializedName("poin")
    val poin: Int,

    @SerializedName("tanggalKegiatan")
    val tanggalKegiatan: String,

    @SerializedName("kodeValidasi")
    val kodeValidasi: String
)