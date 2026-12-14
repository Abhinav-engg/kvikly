package com.abhinav.kvickly.feature.auth.data

import com.abhinav.kvickly.core.network.ApiErrorParser
import com.abhinav.kvickly.core.network.ApiResult
import com.abhinav.kvickly.core.network.AppError
import com.abhinav.kvickly.core.network.AuthApi
import com.abhinav.kvickly.core.network.ConnectivityObserver
import com.abhinav.kvickly.core.network.RefreshAuthApi
import com.abhinav.kvickly.core.network.RefreshOutcome
import com.abhinav.kvickly.core.network.ServerClock
import com.abhinav.kvickly.core.network.dto.OtpRequestDto
import com.abhinav.kvickly.core.network.dto.VerifyRequestDto
import com.abhinav.kvickly.core.network.safeApiCall
import com.abhinav.kvickly.core.session.AuthGate
import com.abhinav.kvickly.core.session.AuthState
import com.abhinav.kvickly.core.session.BlockedReason
import com.abhinav.kvickly.core.session.SessionManager
import com.abhinav.kvickly.core.session.SessionRestoreResult
import com.abhinav.kvickly.core.session.SessionStore
import com.abhinav.kvickly.core.storage.DeviceIdProvider
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.AuthRepository
import com.abhinav.kvickly.feature.auth.domain.models.AuthError
import com.abhinav.kvickly.feature.auth.domain.models.AuthResult
import com.abhinav.kvickly.feature.auth.domain.models.PendingOtp
import com.abhinav.kvickly.feature.auth.domain.models.RestoredSession
import com.abhinav.kvickly.feature.auth.domain.models.Session
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

@Singleton
class AuthRepositoryImpl internal constructor(
    private val authApi: AuthApi,
    private val logoutAuthApi: AuthApi,
    private val apiErrorParser: ApiErrorParser,
    private val serverClock: ServerClock,
    private val pendingOtpStore: PendingOtpStore,
    private val sessionManager: SessionManager,
    private val sessionStore: SessionStore,
    private val authGate: AuthGate,
    private val deviceIdProvider: DeviceIdProvider,
    private val isCurrentlyOnline: () -> Boolean,
) : AuthRepository {
    @Inject
    constructor(
        authApi: AuthApi,
        @RefreshAuthApi logoutAuthApi: AuthApi,
        apiErrorParser: ApiErrorParser,
        serverClock: ServerClock,
        pendingOtpStore: PendingOtpStore,
        sessionManager: SessionManager,
        sessionStore: SessionStore,
        authGate: AuthGate,
        deviceIdProvider: DeviceIdProvider,
        connectivityObserver: ConnectivityObserver,
    ) : this(
        authApi = authApi,
        logoutAuthApi = logoutAuthApi,
        apiErrorParser = apiErrorParser,
        serverClock = serverClock,
        pendingOtpStore = pendingOtpStore,
        sessionManager = sessionManager,
        sessionStore = sessionStore,
        authGate = authGate,
        deviceIdProvider = deviceIdProvider,
        isCurrentlyOnline = connectivityObserver::isCurrentlyOnline,
    )
    override fun observePendingOtp(): Flow<PendingOtp?> = pendingOtpStore.pendingOtpFlow

    override suspend fun getPendingOtp(): PendingOtp? = pendingOtpStore.getPendingOtp()

    override suspend fun clearPendingOtp() {
        pendingOtpStore.clear()
    }

    override suspend fun requestOtp(
        phone: String,
        countryCode: String,
        role: UserRole?,
    ): AuthResult<PendingOtp> = sendOtp(phone = phone, countryCode = countryCode, role = role)

    override suspend fun resendOtp(
        phone: String,
        countryCode: String,
        role: UserRole?,
    ): AuthResult<PendingOtp> = sendOtp(phone = phone, countryCode = countryCode, role = role)

    override suspend fun verifyOtp(
        phone: String,
        code: String,
        deviceId: String,
        role: UserRole?,
    ): AuthResult<Session> =
        when (
            val result = safeApiCall(apiErrorParser) {
                authApi.verifyOtp(
                    VerifyRequestDto(
                        phone = phone,
                        code = code,
                        deviceId = deviceId,
                        role = role.toDtoValue(),
                    ),
                )
            }
        ) {
            is ApiResult.Success -> {
                val session = result.data.toDomainSession(serverClock)
                    ?: return AuthResult.Failure(AuthError.Unknown())
                withContext(NonCancellable) {
                    when (val authState = sessionManager.saveSession(result.data)) {
                        is AuthState.Guest -> AuthResult.Failure(AuthError.Unknown())
                        is AuthState.Blocked -> {
                            pendingOtpStore.clear()
                            sessionStore.setLoginSkipped(false)
                            if (authState.reason == BlockedReason.SUSPENDED) {
                                AuthResult.Failure(AuthError.AccountSuspended())
                            } else {
                                AuthResult.Success(session)
                            }
                        }
                        is AuthState.Authenticated, AuthState.Loading, AuthState.OtpPending -> {
                            pendingOtpStore.clear()
                            sessionStore.setLoginSkipped(false)
                            AuthResult.Success(session)
                        }
                    }
                }
            }
            is ApiResult.ApiError -> AuthResult.Failure(handleOtpApiError(result))
            is ApiResult.NetworkError -> AuthResult.Failure(AuthError.Network(isTimeout = result.isTimeout))
        }

    override suspend fun getDeviceId(): String = deviceIdProvider.getDeviceId()

    override suspend fun restoreSession(): RestoredSession =
        when (val restored = sessionManager.restoreSession()) {
            is SessionRestoreResult.Authenticated -> {
                val session = sessionStore.getSession()?.toDomainSession() ?: Session(
                    user = restored.user.toDomainUser(),
                    refreshExpiresAtMillis = AuthConstants.ZERO_MILLIS,
                    sessionExpiresAtMillis = AuthConstants.ZERO_MILLIS,
                )
                RestoredSession.Authenticated(session)
            }
            is SessionRestoreResult.Blocked -> RestoredSession.Blocked(
                reason = restored.reason.toDomainBlockReason(),
                user = restored.user?.toDomainUser(),
            )
            is SessionRestoreResult.Expired -> RestoredSession.Expired
            SessionRestoreResult.NoSession -> RestoredSession.None
        }

    override suspend fun refreshSession(): AuthResult<Session> =
        when (val outcome = sessionManager.refreshSession(force = true)) {
            is RefreshOutcome.Refreshed -> {
                val session = outcome.auth.toDomainSession(serverClock)
                    ?: return AuthResult.Failure(AuthError.Unknown())
                AuthResult.Success(session)
            }
            RefreshOutcome.TokenStillValid -> {
                val session = sessionStore.getSession()?.toDomainSession()
                    ?: return AuthResult.Failure(AuthError.SessionExpired())
                AuthResult.Success(session)
            }
            RefreshOutcome.MissingRefreshToken -> AuthResult.Failure(AuthError.SessionExpired())
            is RefreshOutcome.Rejected -> AuthResult.Failure(outcome.error.toAuthError())
            is RefreshOutcome.TransientFailure -> AuthResult.Failure(outcome.result.toAuthError())
        }

    override fun markOtpPending() {
        sessionManager.markOtpPending()
    }

    override fun enterGuestMode() {
        sessionManager.enterGuestMode()
    }

    override suspend fun markLoginSkipped() {
        sessionStore.setLoginSkipped(true)
    }

    override suspend fun clearLoginSkipped() {
        sessionStore.setLoginSkipped(false)
    }

    override suspend fun isLoginSkipped(): Boolean = sessionStore.isLoginSkipped()

    override suspend fun logoutRemote() {
        if (!isCurrentlyOnline()) return
        safeApiCall(apiErrorParser) { logoutAuthApi.logout() }
    }

    override suspend fun logoutAllRemote(): AuthResult<Unit> =
        when (val result = safeApiCall(apiErrorParser) { authApi.logoutAll() }) {
            is ApiResult.Success -> AuthResult.Success(Unit)
            is ApiResult.NetworkError -> AuthResult.Failure(AuthError.Network(isTimeout = result.isTimeout))
            is ApiResult.ApiError -> AuthResult.Failure(result.error.toAuthError())
        }

    override suspend fun clearLocalAuthState() {
        sessionManager.logout()
        sessionStore.setLoginSkipped(false)
        pendingOtpStore.clear()
        authGate.clear()
    }

    private suspend fun sendOtp(
        phone: String,
        countryCode: String,
        role: UserRole?,
    ): AuthResult<PendingOtp> =
        when (val result = safeApiCall(apiErrorParser) { authApi.requestOtp(OtpRequestDto(phone = phone)) }) {
            is ApiResult.Success -> {
                val nowMillis = serverClock.nowMillis()
                val pendingOtp = PendingOtp(
                    phone = phone,
                    countryCode = countryCode,
                    role = role,
                    expiresAtMillis = nowMillis + AuthConstants.OTP_TTL_SECONDS * AuthConstants.MILLIS_PER_SECOND,
                    resendAvailableAtMillis = nowMillis + AuthConstants.OTP_COOLDOWN_SECONDS * AuthConstants.MILLIS_PER_SECOND,
                    lockoutUntilMillis = null,
                    attemptsLeft = AuthConstants.OTP_MAX_ATTEMPTS,
                )
                pendingOtpStore.savePendingOtp(pendingOtp)
                sessionManager.markOtpPending()
                AuthResult.Success(pendingOtp)
            }
            is ApiResult.ApiError -> AuthResult.Failure(handleOtpApiError(result))
            is ApiResult.NetworkError -> AuthResult.Failure(AuthError.Network(isTimeout = result.isTimeout))
        }

    private suspend fun handleOtpApiError(apiError: ApiResult.ApiError): AuthError =
        when (val appError = apiError.error) {
            is AppError.OtpInvalid -> {
                val updated = pendingOtpStore.recordInvalidAttempt(appError.attemptsRemaining)
                AuthError.OtpInvalid(
                    attemptsRemaining = appError.attemptsRemaining ?: updated?.attemptsLeft,
                    detail = appError.detail,
                )
            }
            is AppError.RateLimited -> {
                val retrySeconds = (appError.retryAfterSeconds ?: AuthConstants.OTP_RATE_LIMIT_LOCKOUT_SECONDS)
                    .coerceAtLeast(AuthConstants.ZERO_SECONDS)
                pendingOtpStore.updateLockoutUntil(
                    serverClock.nowMillis() + retrySeconds * AuthConstants.MILLIS_PER_SECOND,
                )
                AuthError.RateLimited(retryAfterSeconds = retrySeconds, detail = appError.detail)
            }
            is AppError.OtpResendCooldown -> {
                val retrySeconds = (appError.retryAfterSeconds ?: AuthConstants.OTP_COOLDOWN_SECONDS)
                    .coerceAtLeast(AuthConstants.ZERO_SECONDS)
                pendingOtpStore.updateResendAvailableAt(
                    serverClock.nowMillis() + retrySeconds * AuthConstants.MILLIS_PER_SECOND,
                )
                AuthError.ResendCooldown(retryAfterSeconds = retrySeconds, detail = appError.detail)
            }
            is AppError.AccountSuspended -> {
                pendingOtpStore.clear()
                AuthError.AccountSuspended(detail = appError.detail)
            }
            else -> appError.toAuthError()
        }
}
