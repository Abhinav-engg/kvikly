package com.abhinav.kvickly.feature.worker.domain.models

data class UpdateWorkerProfileInput(
    val alternateMobileNumber: String? = null,
    val emailId: String? = null,
    val bio: String? = null,
    val serviceArea: String? = null,
)
