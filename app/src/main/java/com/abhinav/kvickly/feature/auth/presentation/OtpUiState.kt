package com.abhinav.kvickly.feature.auth.presentation

import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.models.UserRole

enum class OtpVisualState {
    Default,
    Loading,
    Success,
    Error,
}

data class OtpUiState(
    val phoneNumber: String = "",
    val countryCode: String = AuthConstants.DEFAULT_COUNTRY_CODE,
    val role: UserRole? = null,
    val otpCode: String = "",
    val visualState: OtpVisualState = OtpVisualState.Default,
    val remainingExpirySeconds: Long = AuthConstants.ZERO_SECONDS,
    val remainingResendSeconds: Long = AuthConstants.ZERO_SECONDS,
    val remainingLockoutSeconds: Long = AuthConstants.ZERO_SECONDS,
    val attemptsLeft: Int = AuthConstants.OTP_MAX_ATTEMPTS,
    val isOtpExpired: Boolean = false,
    val isLockedOut: Boolean = false,
    val isAttemptsExhausted: Boolean = false,
    val canResend: Boolean = false,
    val isVerifying: Boolean = false,
    val isResending: Boolean = false,
    val isOffline: Boolean = false,
    val isVerified: Boolean = false,
    val errorMessage: UiText? = null,
    val infoMessage: UiText? = null,
) {
    val isInputEnabled: Boolean
        get() = !isVerifying &&
            !isResending &&
            !isVerified &&
            !isLockedOut &&
            !isAttemptsExhausted &&
            !isOtpExpired

    val canVerify: Boolean
        get() = isInputEnabled && otpCode.length == AuthConstants.OTP_LENGTH
}
