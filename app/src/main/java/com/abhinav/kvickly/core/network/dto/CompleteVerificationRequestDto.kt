package com.abhinav.kvickly.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class CompleteVerificationRequestDto(
    val success: Boolean,
    val scope: String? = null,
    val errCode: String? = null,
    val errMessage: String? = null,
)
