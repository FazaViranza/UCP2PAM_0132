package com.example.ucp2pam_0132.data.remote.dto

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String?,
    val harga: Long,
    val status: String
)