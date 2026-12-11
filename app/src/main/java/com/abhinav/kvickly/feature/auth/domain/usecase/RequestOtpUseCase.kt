package com.abhinav.kvickly.feature.auth.domain.usecase

import com.abhinav.kvickly.core.network.ServerClock
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.AuthRepository
import com.abhinav.kvickly.feature.auth.domain.OtpTimerCalculator
import com.abhinav.kvickly.feature.auth.domain.PhoneNormalizer
import com.abhinav.kvickly.feature.auth.domain.models.AuthError
import com.abhinav.kvickly.feature.auth.domain.models.AuthResult
import com.abhinav.kvickly.feature.auth.domain.models.PendingOtp
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import javax.inject.Inject

class RequestOtpUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val serverClock: ServerClock,
) {
    suspend operator fun invoke(
        rawPhone: String,
        countryCode: String = AuthConstants.DEFAULT_COUNTRY_CODE,
        role: UserRole? = null,
    ): AuthResult<PendingOtp> {
        val normalizedPhone = PhoneNormalizer.normalize(rawPhone)
            ?: return AuthResult.Failure(AuthError.InvalidPhone)
        val existing = authRepository.getPendingOtp()
        val nowMillis = serverClock.nowMillis()
        if (existing != null &&
            PhoneNormalizer.normalize(existing.phone) == normalizedPhone &&
            existing.countryCode == countryCode &&
            existing.attemptsLeft > AuthConstants.ZERO_ATTEMPTS &&
            !OtpTimerCalculator.isExpired(existing, nowMillis)
        ) {
            authRepository.markOtpPending()
            return AuthResult.Success(existing)
        }
        if (existing != null) {
            authRepository.clearPendingOtp()
        }
        return authRepository.requestOtp(
            phone = normalizedPhone,
            countryCode = countryCode,
            role = role,
        )
    }
}
