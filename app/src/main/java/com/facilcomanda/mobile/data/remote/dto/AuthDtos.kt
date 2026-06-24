package com.facilcomanda.mobile.data.remote.dto

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class LoginResponseDto(
    val token: String,
    val user: UserAuthDto
)

data class UserAuthDto(
    val id: Long,
    val email: String,
    val firstName: String,
    val lastName: String,
    val roleName: String,
    val organizationId: Long
)
