package com.abhinav.kvickly.feature.worker.domain.models

data class InitiateVerificationResult(
    val verificationId: String,
    val url: String,
    val validUpto: String,
)
