package com.abhinav.kvickly.core.network

import com.abhinav.kvickly.core.network.dto.AuthResponseDto
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class TokenRefresher internal constructor(
    private val accessTokenHolder: AccessTokenHolder,
    private val serverClock: ServerClock,
    private val forcedLogoutEventBus: ForcedLogoutEventBus,
    private val apiErrorParser: ApiErrorParser,
    private val refreshAuthApi: AuthApi,
    private val hasRefreshToken: suspend () -> Boolean,
    private val clearRefreshToken: suspend () -> Unit,
) {
    @Inject
    constructor(
        accessTokenHolder: AccessTokenHolder,
        refreshTokenCookieJar: RefreshTokenCookieJar,
        serverClock: ServerClock,
        forcedLogoutEventBus: ForcedLogoutEventBus,
        apiErrorParser: ApiErrorParser,
        @RefreshAuthApi refreshAuthApi: AuthApi,
    ) : this(
        accessTokenHolder = accessTokenHolder,
        serverClock = serverClock,
        forcedLogoutEventBus = forcedLogoutEventBus,
        apiErrorParser = apiErrorParser,
        refreshAuthApi = refreshAuthApi,
        hasRefreshToken = refreshTokenCookieJar::hasRefreshToken,
        clearRefreshToken = refreshTokenCookieJar::clear,
    )

    private val refreshMutex = Mutex()
    private val _refreshedSessions = MutableSharedFlow<AuthResponseDto>(
        extraBufferCapacity = NetworkConstants.REFRESHED_SESSION_BUFFER_CAPACITY,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    val refreshedSessions: SharedFlow<AuthResponseDto> = _refreshedSessions.asSharedFlow()

    suspend fun refreshOnUnauthorized(failedAuthHeader: String?): String? =
        refreshMutex.withLock {
            val currentToken = accessTokenHolder.getToken()
            if (currentToken != null &&
                failedAuthHeader != "${NetworkConstants.BEARER_PREFIX}$currentToken"
            ) {
                return@withLock currentToken
            }
            when (val outcome = executeRefreshLocked(emitSession = true, emitForcedLogout = true)) {
                is RefreshOutcome.Refreshed -> outcome.auth.accessToken
                else -> null
            }
        }

    suspend fun refreshSession(
        force: Boolean = true,
        leewaySeconds: Long = NetworkConstants.PROACTIVE_REFRESH_LEEWAY_SECONDS,
    ): RefreshOutcome =
        refreshMutex.withLock {
            if (!force && !accessTokenHolder.isExpiringSoon(leewaySeconds)) {
                return@withLock RefreshOutcome.TokenStillValid
            }
            executeRefreshLocked(emitSession = false, emitForcedLogout = false)
        }

    private suspend fun executeRefreshLocked(
        emitSession: Boolean,
        emitForcedLogout: Boolean,
    ): RefreshOutcome {
        if (!hasRefreshToken()) {
            return RefreshOutcome.MissingRefreshToken
        }
        return when (val result = safeApiCall(apiErrorParser) { refreshAuthApi.refresh() }) {
            is ApiResult.Success -> {
                val auth = result.data
                serverClock.updateFromServerTime(auth.serverTime)
                accessTokenHolder.setToken(
                    token = auth.accessToken,
                    expiresInSeconds = auth.expiresIn,
                    serverTime = auth.serverTime,
                )
                if (emitSession) {
                    _refreshedSessions.tryEmit(auth)
                }
                RefreshOutcome.Refreshed(auth)
            }
            is ApiResult.ApiError -> {
                if (result.statusCode == NetworkConstants.HTTP_UNAUTHORIZED ||
                    result.statusCode == NetworkConstants.HTTP_FORBIDDEN
                ) {
                    accessTokenHolder.clear()
                    clearRefreshToken()
                    val reason = mapForcedLogoutReason(result.statusCode, result.error)
                    if (emitForcedLogout) {
                        forcedLogoutEventBus.emit(reason)
                    }
                    RefreshOutcome.Rejected(
                        reason = reason,
                        statusCode = result.statusCode,
                        error = result.error,
                    )
                } else {
                    RefreshOutcome.TransientFailure(result)
                }
            }
            is ApiResult.NetworkError -> RefreshOutcome.TransientFailure(result)
        }
    }
}
