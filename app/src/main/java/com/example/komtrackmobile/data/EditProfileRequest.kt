package com.example.komtrackmobile.data

import com.google.gson.annotations.SerializedName

data class EditProfileRequest(
    @SerializedName("namaLengkap")
    val namaLengkap: String,

    @SerializedName("jabatan")
    val jabatan: String,

    @SerializedName("divisi")
    val divisi: String
)