package com.abhinav.kvickly.feature.auth.domain.models

data class PendingOtp(
    val phone: String,
    val countryCode: String,
    val role: UserRole? = null,
    val expiresAtMillis: Long,
    val resendAvailableAtMillis: Long,
    val lockoutUntilMillis: Long? = null,
    val attemptsLeft: Int,
)
