package com.abhinav.kvickly.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class UpdateWorkerProfileRequestDto(
    val alternateMobileNumber: String? = null,
    val emailId: String? = null,
    val bio: String? = null,
    val serviceArea: String? = null,
)
