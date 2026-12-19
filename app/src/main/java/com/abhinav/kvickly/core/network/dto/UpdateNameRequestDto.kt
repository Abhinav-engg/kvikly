package com.abhinav.kvickly.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class UpdateNameRequestDto(
    val name: String,
)
