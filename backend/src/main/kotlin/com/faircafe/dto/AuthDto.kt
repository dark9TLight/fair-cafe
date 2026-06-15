package com.faircafe.dto

data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val userId: Long,
    val username: String,
    val fullName: String,
    val role: String
)
