package com.abhinav.kvickly.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class InitiateVerificationResponseDto(
    val verificationId: String,
    val url: String,
    val validUpto: String,
)
