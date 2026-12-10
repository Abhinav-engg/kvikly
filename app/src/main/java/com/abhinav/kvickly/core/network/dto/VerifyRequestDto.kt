package com.abhinav.kvickly.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class VerifyRequestDto(
    val phone: String,
    val code: String,
    val deviceId: String? = null,
    val role: String? = null,
)
