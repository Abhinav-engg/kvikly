package com.abhinav.kvickly.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class ProfilePictureResponseDto(
    val profilePictureUrl: String? = null,
)
