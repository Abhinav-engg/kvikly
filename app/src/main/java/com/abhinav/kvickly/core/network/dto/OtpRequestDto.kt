package com.abhinav.kvickly.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class OtpRequestDto(
    val phone: String,
)
