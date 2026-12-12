package com.abhinav.kvickly.feature.auth.domain.usecase

import com.abhinav.kvickly.core.network.ServerClock
import com.abhinav.kvickly.feature.auth.domain.AuthRepository
import com.abhinav.kvickly.feature.auth.domain.OtpTimerCalculator
import com.abhinav.kvickly.feature.auth.domain.models.RestoredSession
import com.abhinav.kvickly.feature.auth.domain.models.StartDestination
import javax.inject.Inject

class ResolveStartDestinationUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val serverClock: ServerClock,
) {
    suspend operator fun invoke(): StartDestination {
        val sessionResult = authRepository.restoreSession()
        when (sessionResult) {
            is RestoredSession.Authenticated -> return StartDestination.Authenticated(sessionResult.session.user)
            is RestoredSession.Blocked -> return StartDestination.Blocked(sessionResult.reason, sessionResult.user)
            RestoredSession.Expired, RestoredSession.None -> Unit
        }
        val sessionExpired = sessionResult is RestoredSession.Expired
        val pendingOtp = authRepository.getPendingOtp()
        if (pendingOtp != null && !OtpTimerCalculator.isExpired(pendingOtp, serverClock.nowMillis())) {
            authRepository.markOtpPending()
            return StartDestination.OtpVerification(pendingOtp)
        }
        if (authRepository.isLoginSkipped()) {
            if (pendingOtp != null) {
                authRepository.clearPendingOtp()
            }
            authRepository.enterGuestMode()
            return StartDestination.Guest
        }
        if (pendingOtp != null) {
            authRepository.clearPendingOtp()
            authRepository.enterGuestMode()
            return StartDestination.PhoneEntry(
                prefilledPhone = pendingOtp.phone,
                prefilledCountryCode = pendingOtp.countryCode,
                prefilledRole = pendingOtp.role,
                showOtpExpiredNotice = true,
                showSessionExpiredNotice = sessionExpired,
            )
        }
        authRepository.enterGuestMode()
        return StartDestination.PhoneEntry(showSessionExpiredNotice = sessionExpired)
    }
}
