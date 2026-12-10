package com.abhinav.kvickly.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponseDto(
    val accessToken: String,
    val tokenType: String,
    val expiresIn: Long,
    val serverTime: String,
    val refreshExpiresAt: String,
    val sessionExpiresAt: String,
    val user: UserDto,
)
