package com.abhinav.kvickly.core.session

import com.abhinav.kvickly.core.network.AccessTokenHolder
import com.abhinav.kvickly.core.network.AppError
import com.abhinav.kvickly.core.network.ConnectivityObserver
import com.abhinav.kvickly.core.network.ForcedLogoutEventBus
import com.abhinav.kvickly.core.network.ForcedLogoutReason
import com.abhinav.kvickly.core.network.NetworkConstants
import com.abhinav.kvickly.core.network.RefreshOutcome
import com.abhinav.kvickly.core.network.RefreshTokenCookieJar
import com.abhinav.kvickly.core.network.ServerClock
import com.abhinav.kvickly.core.network.TokenRefresher
import com.abhinav.kvickly.core.network.dto.AuthResponseDto
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class SessionManager internal constructor(
    private val sessionStore: SessionStore,
    private val accessTokenHolder: AccessTokenHolder,
    private val serverClock: ServerClock,
    private val tokenRefresher: TokenRefresher,
    private val forcedLogoutEventBus: ForcedLogoutEventBus,
    private val hasRefreshToken: suspend () -> Boolean,
    private val clearRefreshToken: suspend () -> Unit,
    private val isCurrentlyOnline: () -> Boolean,
    private val onlineFlow: Flow<Boolean>,
    private val scope: CoroutineScope,
) {
    @Inject
    constructor(
        sessionStore: SessionStore,
        accessTokenHolder: AccessTokenHolder,
        refreshTokenCookieJar: RefreshTokenCookieJar,
        serverClock: ServerClock,
        tokenRefresher: TokenRefresher,
        forcedLogoutEventBus: ForcedLogoutEventBus,
        connectivityObserver: ConnectivityObserver,
    ) : this(
        sessionStore = sessionStore,
        accessTokenHolder = accessTokenHolder,
        serverClock = serverClock,
        tokenRefresher = tokenRefresher,
        forcedLogoutEventBus = forcedLogoutEventBus,
        hasRefreshToken = refreshTokenCookieJar::hasRefreshToken,
        clearRefreshToken = refreshTokenCookieJar::clear,
        isCurrentlyOnline = connectivityObserver::isCurrentlyOnline,
        onlineFlow = connectivityObserver.isOnline,
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    )

    private val stateMutex = Mutex()
    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _forcedLogoutEvents = Channel<ForcedLogoutReason>(Channel.BUFFERED)
    val forcedLogoutEvents: Flow<ForcedLogoutReason> = _forcedLogoutEvents.receiveAsFlow()

    private val _sessionResetVersion = MutableStateFlow(SessionConstants.INITIAL_RESET_VERSION)
    internal val sessionResetVersion: StateFlow<Long> = _sessionResetVersion.asStateFlow()

    private var proactiveRefreshJob: Job? = null

    init {
        scope.launch {
            forcedLogoutEventBus.events.collect { reason ->
                stateMutex.withLock { forceLogoutLocked(reason) }
            }
        }
        scope.launch {
            tokenRefresher.refreshedSessions.collect { authResponse ->
                syncRefreshedSession(authResponse)
            }
        }
    }

    suspend fun saveSession(authResponse: AuthResponseDto): AuthState =
        stateMutex.withLock {
            persistRefreshResponseLocked(authResponse, scheduleRefresh = true)
        }

    suspend fun saveSession(
        accessToken: String,
        expiresInSeconds: Long,
        serverTime: String?,
        session: StoredSession,
    ): AuthState =
        stateMutex.withLock {
            persistSessionLocked(accessToken, expiresInSeconds, serverTime, session, scheduleRefresh = true)
        }

    suspend fun restoreSession(): SessionRestoreResult =
        stateMutex.withLock {
            val stored = sessionStore.getSession() ?: return@withLock restoreWithoutStoredSessionLocked()
            if (!hasRefreshToken() || isStoredSessionExpired(stored)) {
                resetToGuestLocked()
                return@withLock SessionRestoreResult.Expired(ForcedLogoutReason.SESSION_EXPIRED)
            }
            if (stored.user.status == SessionUserStatus.SUSPENDED) {
                return@withLock tryOnlineRefreshToRestoreLocked() ?: blockSuspendedLocked(stored.user)
            }
            if (!isCurrentlyOnline()) {
                return@withLock activateOfflineSessionLocked(stored, initialDelayOverrideMillis = null)
            }
            when (val outcome = tokenRefresher.refreshSession(force = true)) {
                is RefreshOutcome.Refreshed ->
                    toSessionRestoreResult(persistRefreshResponseLocked(outcome.auth, scheduleRefresh = true))
                is RefreshOutcome.TokenStillValid ->
                    activateOfflineSessionLocked(stored, initialDelayOverrideMillis = null)
                is RefreshOutcome.MissingRefreshToken -> {
                    resetToGuestLocked()
                    SessionRestoreResult.Expired(ForcedLogoutReason.SESSION_EXPIRED)
                }
                is RefreshOutcome.Rejected -> handleRestoreRejectionLocked(outcome.reason, stored.user)
                is RefreshOutcome.TransientFailure ->
                    activateOfflineSessionLocked(stored, SessionConstants.PROACTIVE_RETRY_BACKOFF_MILLIS)
            }
        }

    suspend fun refreshSession(force: Boolean = true): RefreshOutcome =
        stateMutex.withLock {
            val stored = sessionStore.getSession()
            if (stored != null && isStoredSessionExpired(stored)) {
                forceLogoutLocked(ForcedLogoutReason.SESSION_EXPIRED)
                return@withLock RefreshOutcome.Rejected(
                    reason = ForcedLogoutReason.SESSION_EXPIRED,
                    statusCode = NetworkConstants.HTTP_UNAUTHORIZED,
                    error = AppError.SessionExpired(),
                )
            }
            val outcome = tokenRefresher.refreshSession(force = force)
            when (outcome) {
                is RefreshOutcome.Refreshed -> persistRefreshResponseLocked(outcome.auth, scheduleRefresh = true)
                is RefreshOutcome.Rejected -> forceLogoutLocked(outcome.reason)
                is RefreshOutcome.MissingRefreshToken -> forceLogoutLocked(ForcedLogoutReason.SESSION_EXPIRED)
                is RefreshOutcome.TokenStillValid, is RefreshOutcome.TransientFailure -> Unit
            }
            outcome
        }

    suspend fun updateUser(user: SessionUser) {
        stateMutex.withLock {
            if (user.status == SessionUserStatus.SUSPENDED) {
                blockSuspendedLocked(user)
                return@withLock
            }
            if (sessionStore.updateUser(user)) {
                _authState.value = resolveAuthStateForUser(user)
            }
        }
    }

    suspend fun logout() {
        stateMutex.withLock {
            resetToGuestLocked()
            bumpSessionResetVersion()
        }
    }

    suspend fun forceLogout(reason: ForcedLogoutReason) {
        stateMutex.withLock { forceLogoutLocked(reason) }
    }

    fun markOtpPending() {
        cancelProactiveRefresh()
        _authState.update { current ->
            if (current is AuthState.Authenticated || current is AuthState.Blocked) current else AuthState.OtpPending
        }
    }

    fun enterGuestMode() {
        val current = _authState.value
        if (current is AuthState.Authenticated || current is AuthState.Blocked) return
        cancelProactiveRefresh()
        _authState.value = AuthState.Guest
        if (current != AuthState.Loading) {
            bumpSessionResetVersion()
        }
    }

    private suspend fun restoreWithoutStoredSessionLocked(): SessionRestoreResult {
        if (hasRefreshToken()) {
            tryOnlineRefreshToRestoreLocked()?.let { return it }
        }
        accessTokenHolder.clear()
        return SessionRestoreResult.NoSession
    }

    private suspend fun tryOnlineRefreshToRestoreLocked(): SessionRestoreResult? {
        if (!isCurrentlyOnline()) return null
        val outcome = tokenRefresher.refreshSession(force = true) as? RefreshOutcome.Refreshed ?: return null
        return toSessionRestoreResult(persistRefreshResponseLocked(outcome.auth, scheduleRefresh = true))
    }

    private suspend fun handleRestoreRejectionLocked(
        reason: ForcedLogoutReason,
        user: SessionUser,
    ): SessionRestoreResult =
        if (reason == ForcedLogoutReason.ACCOUNT_SUSPENDED) {
            blockSuspendedLocked(user)
        } else {
            resetToGuestLocked()
            SessionRestoreResult.Expired(reason)
        }

    private suspend fun blockSuspendedLocked(user: SessionUser): SessionRestoreResult.Blocked {
        clearLocalSessionLocked()
        _authState.value = AuthState.Blocked(BlockedReason.SUSPENDED, user)
        return SessionRestoreResult.Blocked(BlockedReason.SUSPENDED, user)
    }

    private fun activateOfflineSessionLocked(
        stored: StoredSession,
        initialDelayOverrideMillis: Long?,
    ): SessionRestoreResult {
        val state = resolveAuthStateForUser(stored.user)
        _authState.value = state
        scheduleProactiveRefreshLocked(expiresInSeconds = null, initialDelayOverrideMillis = initialDelayOverrideMillis)
        return toSessionRestoreResult(state)
    }

    private suspend fun syncRefreshedSession(authResponse: AuthResponseDto) {
        stateMutex.withLock {
            val current = _authState.value
            if (current is AuthState.Guest || current is AuthState.OtpPending || !hasRefreshToken()) {
                clearLocalSessionLocked()
                return@withLock
            }
            persistRefreshResponseLocked(authResponse, scheduleRefresh = true)
        }
    }

    private suspend fun persistRefreshResponseLocked(
        authResponse: AuthResponseDto,
        scheduleRefresh: Boolean,
    ): AuthState {
        val stored = mapAuthResponseToStoredSession(authResponse) ?: return resetToGuestLocked()
        return persistSessionLocked(
            accessToken = authResponse.accessToken,
            expiresInSeconds = authResponse.expiresIn,
            serverTime = authResponse.serverTime,
            stored = stored,
            scheduleRefresh = scheduleRefresh,
        )
    }

    private suspend fun persistSessionLocked(
        accessToken: String,
        expiresInSeconds: Long,
        serverTime: String?,
        stored: StoredSession,
        scheduleRefresh: Boolean,
    ): AuthState {
        val normalizedToken = accessToken.trim().takeIf { it.isNotEmpty() } ?: return resetToGuestLocked()
        if (serverTime != null) {
            serverClock.updateFromServerTime(serverTime)
        }
        if (isStoredSessionExpired(stored)) {
            return resetToGuestLocked()
        }
        if (stored.user.status == SessionUserStatus.SUSPENDED) {
            return blockSuspendedLocked(stored.user).let { AuthState.Blocked(it.reason, it.user) }
        }
        if (!sessionStore.saveSession(stored)) {
            return resetToGuestLocked()
        }
        accessTokenHolder.setToken(normalizedToken, expiresInSeconds, serverTime)
        val nextState = resolveAuthStateForUser(stored.user)
        _authState.value = nextState
        if (scheduleRefresh) {
            scheduleProactiveRefreshLocked(expiresInSeconds = expiresInSeconds)
        }
        return nextState
    }

    private fun scheduleProactiveRefreshLocked(
        expiresInSeconds: Long?,
        initialDelayOverrideMillis: Long? = null,
    ) {
        cancelProactiveRefresh()
        if (!shouldMaintainProactiveRefresh(_authState.value)) return
        val initialDelayMillis = initialDelayOverrideMillis ?: nextDelayForAccessToken(expiresInSeconds)
        proactiveRefreshJob = scope.launch { runProactiveRefreshLoop(initialDelayMillis) }
    }

    private suspend fun runProactiveRefreshLoop(initialDelayMillis: Long) {
        var nextDelayMillis = initialDelayMillis
        while (currentCoroutineContext().isActive) {
            if (nextDelayMillis > SessionConstants.ZERO_MILLIS) {
                delay(nextDelayMillis)
            }
            onlineFlow.first { it }
            nextDelayMillis = executeProactiveRefreshStep() ?: return
        }
    }

    private suspend fun executeProactiveRefreshStep(): Long? =
        stateMutex.withLock {
            if (!shouldMaintainProactiveRefresh(_authState.value)) return@withLock null
            val stored = sessionStore.getSession()
            if (stored == null || isStoredSessionExpired(stored)) {
                forceLogoutLocked(ForcedLogoutReason.SESSION_EXPIRED)
                return@withLock null
            }
            when (val outcome = tokenRefresher.refreshSession(force = false)) {
                is RefreshOutcome.Refreshed -> {
                    val nextState = persistRefreshResponseLocked(outcome.auth, scheduleRefresh = false)
                    if (!shouldMaintainProactiveRefresh(nextState)) {
                        if (nextState is AuthState.Guest) {
                            bumpSessionResetVersion()
                            _forcedLogoutEvents.trySend(ForcedLogoutReason.SESSION_EXPIRED)
                        }
                        return@withLock null
                    }
                    nextDelayForAccessToken(outcome.auth.expiresIn)
                        .coerceAtLeast(SessionConstants.MIN_PROACTIVE_REFRESH_DELAY_MILLIS)
                }
                is RefreshOutcome.TokenStillValid -> {
                    val expiresAtMillis = accessTokenHolder.getExpiresAtMillis()
                        ?: return@withLock SessionConstants.PROACTIVE_RETRY_BACKOFF_MILLIS
                    computeProactiveRefreshDelayMillis(expiresAtMillis, serverClock.nowMillis())
                        .coerceAtLeast(SessionConstants.MIN_PROACTIVE_REFRESH_DELAY_MILLIS)
                }
                is RefreshOutcome.Rejected -> {
                    forceLogoutLocked(outcome.reason)
                    null
                }
                is RefreshOutcome.MissingRefreshToken -> {
                    forceLogoutLocked(ForcedLogoutReason.SESSION_EXPIRED)
                    null
                }
                is RefreshOutcome.TransientFailure -> SessionConstants.PROACTIVE_RETRY_BACKOFF_MILLIS
            }
        }

    private fun nextDelayForAccessToken(expiresInSeconds: Long?): Long {
        val expiresAtMillis = accessTokenHolder.getExpiresAtMillis() ?: return SessionConstants.ZERO_MILLIS
        if (expiresInSeconds != null && expiresInSeconds <= NetworkConstants.ZERO_SECONDS) {
            return SessionConstants.PROACTIVE_RETRY_BACKOFF_MILLIS
        }
        return computeProactiveRefreshDelayMillis(
            expiresAtMillis = expiresAtMillis,
            nowMillis = serverClock.nowMillis(),
            totalTtlMillis = expiresInSeconds?.times(NetworkConstants.MILLIS_PER_SECOND),
        )
    }

    private fun isStoredSessionExpired(stored: StoredSession): Boolean =
        isSessionExpired(stored.refreshExpiresAtMillis, stored.sessionExpiresAtMillis, serverClock.nowMillis())

    private suspend fun forceLogoutLocked(reason: ForcedLogoutReason) {
        val wasActive = _authState.value is AuthState.Authenticated ||
            _authState.value is AuthState.Blocked ||
            sessionStore.getSession() != null
        resetToGuestLocked()
        bumpSessionResetVersion()
        if (wasActive) {
            _forcedLogoutEvents.trySend(reason)
        }
    }

    private suspend fun resetToGuestLocked(): AuthState {
        clearLocalSessionLocked()
        _authState.value = AuthState.Guest
        return AuthState.Guest
    }

    private suspend fun clearLocalSessionLocked() {
        cancelProactiveRefresh()
        accessTokenHolder.clear()
        clearRefreshToken()
        sessionStore.clear()
    }

    private fun cancelProactiveRefresh() {
        proactiveRefreshJob?.cancel()
        proactiveRefreshJob = null
    }

    private fun bumpSessionResetVersion() {
        _sessionResetVersion.update { it + SessionConstants.RESET_VERSION_STEP }
    }
}
