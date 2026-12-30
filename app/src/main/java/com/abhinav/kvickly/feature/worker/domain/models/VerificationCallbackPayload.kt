package com.abhinav.kvickly.feature.worker.domain.models

data class VerificationCallbackPayload(
    val success: Boolean,
    val scope: String? = null,
    val errCode: String? = null,
    val errMessage: String? = null,
)
