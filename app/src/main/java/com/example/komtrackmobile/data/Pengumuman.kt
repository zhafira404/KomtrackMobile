package com.example.komtrackmobile.data

import com.google.gson.annotations.SerializedName

data class Pengumuman(
    // KITA TANGKAP SEMUA KEMUNGKINAN NAMA ID PENGUMUMAN
    @SerializedName("id", alternate = ["id_pengumuman", "announcement_id", "announcementId"])
    val id: Int,

    @SerializedName("judul", alternate = ["title", "subject"])
    val judul: String,

    @SerializedName("isi", alternate = ["content", "body", "deskripsi"])
    val isi: String,

    @SerializedName("tanggalPosting", alternate = ["created_at", "createdAt", "date"])
    val tanggalPosting: String
)