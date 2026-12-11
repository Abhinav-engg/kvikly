package com.abhinav.kvickly.feature.auth.domain.usecase

import com.abhinav.kvickly.core.network.ServerClock
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.AuthRepository
import com.abhinav.kvickly.feature.auth.domain.OtpTimerCalculator
import com.abhinav.kvickly.feature.auth.domain.models.AuthError
import com.abhinav.kvickly.feature.auth.domain.models.AuthResult
import com.abhinav.kvickly.feature.auth.domain.models.PendingOtp
import javax.inject.Inject

class ResendOtpUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val serverClock: ServerClock,
) {
    suspend operator fun invoke(): AuthResult<PendingOtp> {
        val pendingOtp = authRepository.getPendingOtp()
            ?: return AuthResult.Failure(AuthError.OtpExpired())
        val nowMillis = serverClock.nowMillis()
        if (OtpTimerCalculator.isLockedOut(pendingOtp, nowMillis)) {
            return AuthResult.Failure(
                AuthError.LockedOut(OtpTimerCalculator.remainingLockoutSeconds(pendingOtp, nowMillis)),
            )
        }
        if (!OtpTimerCalculator.canResend(pendingOtp, nowMillis)) {
            return AuthResult.Failure(
                AuthError.ResendCooldown(OtpTimerCalculator.remainingResendSeconds(pendingOtp, nowMillis)),
            )
        }
        return authRepository.resendOtp(
            phone = pendingOtp.phone,
            countryCode = pendingOtp.countryCode,
            role = pendingOtp.role,
        )
    }
}
