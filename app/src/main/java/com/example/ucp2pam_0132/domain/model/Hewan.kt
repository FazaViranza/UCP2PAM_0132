package com.example.ucp2pam_0132.domain.model

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggalLahir: String?,
    val harga: Long,
    val status: String
)