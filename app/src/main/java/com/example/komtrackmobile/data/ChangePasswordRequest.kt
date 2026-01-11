package com.example.komtrackmobile.data

import com.google.gson.annotations.SerializedName

data class ChangePasswordRequest(
    // Kita kunci biar namanya pasti "oldPassword" saat dikirim ke Backend
    @SerializedName("oldPassword")
    val oldPassword: String,

    // Kita kunci biar namanya pasti "newPassword"
    @SerializedName("newPassword")
    val newPassword: String
)