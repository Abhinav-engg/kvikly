package com.abhinav.kvickly.feature.auth.domain.usecase

import com.abhinav.kvickly.core.network.ServerClock
import com.abhinav.kvickly.feature.auth.domain.AuthRepository
import com.abhinav.kvickly.feature.auth.domain.OtpTimerCalculator
import com.abhinav.kvickly.feature.auth.domain.models.AccountBlockReason
import com.abhinav.kvickly.feature.auth.domain.models.RestoredSession
import com.abhinav.kvickly.feature.auth.domain.models.StartDestination
import com.abhinav.kvickly.feature.auth.domain.models.User
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import com.abhinav.kvickly.feature.worker.domain.models.WorkerRouteDestination
import com.abhinav.kvickly.feature.worker.domain.usecase.ResolveWorkerDestinationUseCase
import javax.inject.Inject

class ResolveStartDestinationUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val resolveWorkerDestinationUseCase: ResolveWorkerDestinationUseCase,
    private val serverClock: ServerClock,
) {
    suspend operator fun invoke(): StartDestination {
        val sessionResult = authRepository.restoreSession()
        when (sessionResult) {
            is RestoredSession.Authenticated -> {
                val user = sessionResult.session.user
                return if (user.role == UserRole.WORKER) {
                    resolveWorkerStart(user)
                } else {
                    StartDestination.Authenticated(user)
                }
            }
            is RestoredSession.Blocked -> {
                val user = sessionResult.user
                return if (sessionResult.reason == AccountBlockReason.PENDING_VERIFICATION &&
                    user != null &&
                    user.role == UserRole.WORKER
                ) {
                    resolveWorkerStart(user)
                } else {
                    StartDestination.Blocked(sessionResult.reason, user)
                }
            }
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

    private suspend fun resolveWorkerStart(user: User): StartDestination =
        when (resolveWorkerDestinationUseCase(user)) {
            WorkerRouteDestination.ONBOARDING -> StartDestination.WorkerOnboarding(user)
            WorkerRouteDestination.VERIFICATION_STATUS -> StartDestination.WorkerVerificationStatus(user)
            WorkerRouteDestination.HOME -> StartDestination.Authenticated(user)
        }
}
