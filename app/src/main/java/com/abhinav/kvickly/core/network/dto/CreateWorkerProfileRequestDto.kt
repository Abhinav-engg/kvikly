package com.abhinav.kvickly.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateWorkerProfileRequestDto(
    val name: String,
    val gender: String,
    val dateOfBirth: String,
    val alternateMobileNumber: String? = null,
    val emailId: String? = null,
    val bio: String? = null,
    val address: String,
    val pincode: String,
    val state: String,
    val city: String,
)
