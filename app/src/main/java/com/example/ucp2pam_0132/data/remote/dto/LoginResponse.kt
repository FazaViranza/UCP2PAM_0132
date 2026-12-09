package com.example.ucp2pam_0132.data.remote.dto

data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserDto
)

data class UserDto(
    val id: String,
    val username: String
)