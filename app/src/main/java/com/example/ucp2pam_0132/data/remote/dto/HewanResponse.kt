package com.example.ucp2pam_0132.data.remote.dto

data class HewanResponse(
    val success: Boolean,
    val message: String,
    val data: HewanDto
)

data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<HewanDto>
)

data class DeleteHewanResponse(
    val success: Boolean,
    val message: String
)
