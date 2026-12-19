package com.abhinav.kvickly.feature.auth.domain.models

sealed interface StartDestination {
    data class Authenticated(val user: User) : StartDestination

    data class WorkerOnboarding(val user: User) : StartDestination

    data class WorkerVerificationStatus(val user: User) : StartDestination

    data class Blocked(
        val reason: AccountBlockReason,
        val user: User? = null,
    ) : StartDestination

    data class OtpVerification(val pendingOtp: PendingOtp) : StartDestination

    data object Guest : StartDestination

    data class PhoneEntry(
        val prefilledPhone: String? = null,
        val prefilledCountryCode: String? = null,
        val prefilledRole: UserRole? = null,
        val showOtpExpiredNotice: Boolean = false,
        val showSessionExpiredNotice: Boolean = false,
    ) : StartDestination
}
