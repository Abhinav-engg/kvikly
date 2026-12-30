package com.abhinav.kvickly.feature.worker.domain.models

data class VerificationAttempt(
    val verificationId: String,
    val provider: String?,
    val status: VerificationAttemptStatus,
    val consentedScopes: String?,
    val maskedAadhaar: String?,
    val rejectionReason: String?,
    val validUpto: String?,
    val completedAt: String?,
    val createdAt: String?,
)
