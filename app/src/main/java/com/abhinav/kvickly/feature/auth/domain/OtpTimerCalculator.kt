package com.abhinav.kvickly.feature.auth.domain

import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.models.PendingOtp

object OtpTimerCalculator {
    fun remainingExpirySeconds(
        pendingOtp: PendingOtp,
        nowMillis: Long,
    ): Long = remainingSecondsUntil(pendingOtp.expiresAtMillis, nowMillis)

    fun remainingResendSeconds(
        pendingOtp: PendingOtp,
        nowMillis: Long,
    ): Long = remainingSecondsUntil(pendingOtp.resendAvailableAtMillis, nowMillis)

    fun remainingLockoutSeconds(
        pendingOtp: PendingOtp,
        nowMillis: Long,
    ): Long {
        val lockoutUntilMillis = pendingOtp.lockoutUntilMillis ?: return AuthConstants.ZERO_SECONDS
        return remainingSecondsUntil(lockoutUntilMillis, nowMillis)
    }

    fun isExpired(
        pendingOtp: PendingOtp,
        nowMillis: Long,
    ): Boolean =
        pendingOtp.expiresAtMillis <= AuthConstants.ZERO_MILLIS ||
            nowMillis >= pendingOtp.expiresAtMillis

    fun isLockedOut(
        pendingOtp: PendingOtp,
        nowMillis: Long,
    ): Boolean {
        val lockoutUntilMillis = pendingOtp.lockoutUntilMillis ?: return false
        return nowMillis < lockoutUntilMillis
    }

    fun canResend(
        pendingOtp: PendingOtp,
        nowMillis: Long,
    ): Boolean =
        !isLockedOut(pendingOtp, nowMillis) &&
            nowMillis >= pendingOtp.resendAvailableAtMillis
}
