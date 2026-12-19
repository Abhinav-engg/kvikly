package com.abhinav.kvickly.feature.worker.domain.models

import java.time.LocalDate

data class WorkerProfile(
    val name: String,
    val gender: WorkerGender,
    val dateOfBirth: LocalDate,
    val profilePictureUrl: String?,
    val alternateMobileNumber: String?,
    val emailId: String?,
    val bio: String?,
    val address: String,
    val pincode: String,
    val state: String,
    val city: String,
    val serviceArea: String?,
    val verificationStatus: WorkerVerificationStatus,
)
