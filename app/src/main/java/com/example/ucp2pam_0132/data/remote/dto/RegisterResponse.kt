package com.example.ucp2pam_0132.data.remote.dto

data class RegisterResponse(
    val message: String,
    val data: RegisterDataDto
)

data class RegisterDataDto(
    val id: String,
    val username: String,
    val email: String,
    val createdAt: String,
    val updatedAt: String
)