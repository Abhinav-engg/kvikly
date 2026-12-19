package com.abhinav.kvickly.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class WorkerProfileResponseDto(
    val name: String? = null,
    val gender: String,
    val dateOfBirth: String,
    val profilePictureUrl: String? = null,
    val alternateMobileNumber: String? = null,
    val emailId: String? = null,
    val bio: String? = null,
    val address: String? = null,
    val pincode: String? = null,
    val state: String? = null,
    val city: String? = null,
    val serviceArea: String? = null,
    val verificationStatus: String? = null,
)
