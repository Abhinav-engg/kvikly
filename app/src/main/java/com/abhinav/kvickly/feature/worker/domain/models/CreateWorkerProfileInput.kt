package com.abhinav.kvickly.feature.worker.domain.models

import java.time.LocalDate

data class CreateWorkerProfileInput(
    val name: String,
    val gender: WorkerGender,
    val dateOfBirth: LocalDate,
    val alternateMobileNumber: String? = null,
    val emailId: String? = null,
    val bio: String? = null,
    val address: String,
    val pincode: String,
    val state: String,
    val city: String,
)
