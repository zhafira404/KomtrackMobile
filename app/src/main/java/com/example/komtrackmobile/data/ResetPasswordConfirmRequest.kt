package com.example.komtrackmobile.data

import com.google.gson.annotations.SerializedName

data class ResetPasswordConfirmRequest(
    @SerializedName("email") val email: String,
    @SerializedName("token") val token: String,
    @SerializedName("newPassword") val newPassword: String
)