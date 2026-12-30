package com.abhinav.kvickly.feature.worker.domain.models

enum class VerificationAttemptStatus {
    INITIATED,
    AUTHENTICATED,
    VERIFIED,
    REJECTED,
    MANUAL_REVIEW,
    EXPIRED,
    FAILED,
}
