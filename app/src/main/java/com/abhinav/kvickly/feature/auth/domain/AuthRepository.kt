package com.abhinav.kvickly.feature.auth.domain

import com.abhinav.kvickly.feature.auth.domain.models.AuthResult
import com.abhinav.kvickly.feature.auth.domain.models.PendingOtp
import com.abhinav.kvickly.feature.auth.domain.models.RestoredSession
import com.abhinav.kvickly.feature.auth.domain.models.Session
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observePendingOtp(): Flow<PendingOtp?>

    suspend fun getPendingOtp(): PendingOtp?

    suspend fun clearPendingOtp()

    suspend fun requestOtp(
        phone: String,
        countryCode: String,
        role: UserRole?,
    ): AuthResult<PendingOtp>

    suspend fun resendOtp(
        phone: String,
        countryCode: String,
        role: UserRole?,
    ): AuthResult<PendingOtp>

    suspend fun verifyOtp(
        phone: String,
        code: String,
        deviceId: String,
        role: UserRole?,
    ): AuthResult<Session>

    suspend fun getDeviceId(): String

    suspend fun restoreSession(): RestoredSession

    suspend fun refreshSession(): AuthResult<Session>

    fun markOtpPending()

    fun enterGuestMode()

    suspend fun markLoginSkipped()

    suspend fun clearLoginSkipped()

    suspend fun isLoginSkipped(): Boolean

    suspend fun logoutRemote()

    suspend fun logoutAllRemote(): AuthResult<Unit>

    suspend fun clearLocalAuthState()
}
