package com.abhinav.kvickly.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class MeResponseDto(
    val phone: String,
    val name: String? = null,
    val role: String,
    val status: String,
)
