package com.abhinav.kvickly.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class VerificationStatusResponseDto(
    val verificationId: String,
    val provider: String? = null,
    val status: String,
    val consentedScopes: String? = null,
    val maskedAadhaar: String? = null,
    val rejectionReason: String? = null,
    val validUpto: String? = null,
    val completedAt: String? = null,
    val createdAt: String? = null,
)
