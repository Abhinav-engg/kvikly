package com.abhinav.kvickly.core.session

data class PendingVerificationSession(
    val verificationId: String,
    val validUpto: String? = null,
)
