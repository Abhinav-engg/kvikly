package com.abhinav.kvickly.feature.auth.domain.usecase

import com.abhinav.kvickly.core.network.ServerClock
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.AuthRepository
import com.abhinav.kvickly.feature.auth.domain.OtpTimerCalculator
import com.abhinav.kvickly.feature.auth.domain.models.AccountBlockReason
import com.abhinav.kvickly.feature.auth.domain.models.AuthError
import com.abhinav.kvickly.feature.auth.domain.models.AuthResult
import com.abhinav.kvickly.feature.auth.domain.models.RestoredSession
import com.abhinav.kvickly.feature.auth.domain.models.RoleMismatch
import com.abhinav.kvickly.feature.auth.domain.models.Session
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import com.abhinav.kvickly.feature.auth.domain.models.VerifiedSession
import javax.inject.Inject

class VerifyOtpUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val serverClock: ServerClock,
) {
    private val otpRegex = Regex(AuthConstants.OTP_REGEX_PATTERN)
    private var lastTransportFailurePhone: String? = null

    suspend operator fun invoke(
        code: String,
        selectedRole: UserRole? = null,
        isRetry: Boolean = false,
    ): AuthResult<VerifiedSession> {
        val trimmedCode = code.trim()
        if (!otpRegex.matches(trimmedCode)) {
            return AuthResult.Failure(AuthError.InvalidOtpFormat)
        }
        val pendingOtp = authRepository.getPendingOtp()
            ?: return if (isRetry) {
                recoverSession(selectedRole, AuthError.OtpExpired())
            } else {
                AuthResult.Failure(AuthError.OtpExpired())
            }
        val nowMillis = serverClock.nowMillis()
        if (OtpTimerCalculator.isLockedOut(pendingOtp, nowMillis)) {
            return AuthResult.Failure(
                AuthError.LockedOut(OtpTimerCalculator.remainingLockoutSeconds(pendingOtp, nowMillis)),
            )
        }
        val canAttemptRecovery = isRetry || lastTransportFailurePhone == pendingOtp.phone
        val effectiveRole = selectedRole ?: pendingOtp.role
        if (OtpTimerCalculator.isExpired(pendingOtp, nowMillis) ||
            pendingOtp.attemptsLeft <= AuthConstants.ZERO_ATTEMPTS
        ) {
            return if (canAttemptRecovery) {
                recoverSession(effectiveRole, AuthError.OtpExpired())
            } else {
                AuthResult.Failure(AuthError.OtpExpired())
            }
        }
        val deviceId = authRepository.getDeviceId()
        return when (val result = authRepository.verifyOtp(pendingOtp.phone, trimmedCode, deviceId, effectiveRole)) {
            is AuthResult.Success -> {
                lastTransportFailurePhone = null
                AuthResult.Success(buildVerifiedSession(result.data, effectiveRole))
            }
            is AuthResult.Failure -> handleFailure(result.error, pendingOtp.phone, effectiveRole, canAttemptRecovery)
        }
    }

    private suspend fun handleFailure(
        error: AuthError,
        phone: String,
        expectedRole: UserRole?,
        canAttemptRecovery: Boolean,
    ): AuthResult<VerifiedSession> {
        if (error is AuthError.Network) {
            lastTransportFailurePhone = phone
            return AuthResult.Failure(error)
        }
        if (error is AuthError.OtpExpired && canAttemptRecovery) {
            return recoverSession(expectedRole, error)
        }
        lastTransportFailurePhone = null
        return AuthResult.Failure(error)
    }

    private suspend fun recoverSession(
        expectedRole: UserRole?,
        fallbackError: AuthError,
    ): AuthResult<VerifiedSession> {
        lastTransportFailurePhone = null
        return when (val restored = authRepository.restoreSession()) {
            is RestoredSession.Authenticated -> {
                authRepository.clearPendingOtp()
                authRepository.clearLoginSkipped()
                AuthResult.Success(buildVerifiedSession(restored.session, expectedRole))
            }
            is RestoredSession.Blocked -> {
                authRepository.clearPendingOtp()
                val blockedUser = restored.user
                if (restored.reason == AccountBlockReason.PENDING_VERIFICATION && blockedUser != null) {
                    authRepository.clearLoginSkipped()
                    val session = Session(
                        user = blockedUser,
                        refreshExpiresAtMillis = AuthConstants.ZERO_MILLIS,
                        sessionExpiresAtMillis = AuthConstants.ZERO_MILLIS,
                    )
                    AuthResult.Success(buildVerifiedSession(session, expectedRole))
                } else {
                    AuthResult.Failure(AuthError.AccountSuspended())
                }
            }
            RestoredSession.Expired, RestoredSession.None -> AuthResult.Failure(fallbackError)
        }
    }

    private fun buildVerifiedSession(
        session: Session,
        expectedRole: UserRole?,
    ): VerifiedSession {
        val mismatch = expectedRole
            ?.takeIf { it != session.user.role }
            ?.let { RoleMismatch(expectedRole = it, actualRole = session.user.role) }
        return VerifiedSession(session = session, roleMismatch = mismatch)
    }
}
