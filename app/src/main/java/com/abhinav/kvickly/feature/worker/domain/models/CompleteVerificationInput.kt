package com.abhinav.kvickly.feature.worker.domain.models

data class CompleteVerificationInput(
    val verificationId: String,
    val success: Boolean,
    val scope: String? = null,
    val errCode: String? = null,
    val errMessage: String? = null,
)
