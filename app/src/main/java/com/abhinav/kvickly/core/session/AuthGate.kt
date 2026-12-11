package com.abhinav.kvickly.core.session

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@Singleton
class AuthGate internal constructor(
    private val sessionManager: SessionManager,
    private val scope: CoroutineScope,
) {
    @Inject
    constructor(
        sessionManager: SessionManager,
    ) : this(
        sessionManager = sessionManager,
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Main),
    )

    private data class PendingProtectedAction(
        val resetVersion: Long,
        val action: () -> Unit,
    )

    private val lock = Any()
    private var pendingAction: PendingProtectedAction? = null

    private val _hasPendingAction = MutableStateFlow(false)
    val hasPendingAction: StateFlow<Boolean> = _hasPendingAction.asStateFlow()

    private val _events = Channel<AuthGateEvent>(Channel.CONFLATED)
    val events: Flow<AuthGateEvent> = _events.receiveAsFlow()

    init {
        scope.launch {
            sessionManager.sessionResetVersion.collect { version ->
                synchronized(lock) {
                    val current = pendingAction ?: return@synchronized
                    if (current.resetVersion != version) {
                        pendingAction = null
                        _hasPendingAction.value = false
                    }
                }
            }
        }
        scope.launch {
            sessionManager.authState.collect { state ->
                when (state) {
                    is AuthState.Authenticated -> resumePendingIfAuthenticated()
                    is AuthState.Blocked -> clear()
                    AuthState.Loading, AuthState.Guest, AuthState.OtpPending -> Unit
                }
            }
        }
    }

    fun requireAuth(action: () -> Unit): Boolean =
        when (val current = sessionManager.authState.value) {
            is AuthState.Authenticated -> {
                clear()
                action()
                true
            }
            is AuthState.Blocked -> {
                clear()
                _events.trySend(AuthGateEvent.Blocked(current.reason))
                false
            }
            AuthState.Loading -> false
            AuthState.Guest, AuthState.OtpPending -> {
                synchronized(lock) {
                    pendingAction = PendingProtectedAction(
                        resetVersion = sessionManager.sessionResetVersion.value,
                        action = action,
                    )
                    _hasPendingAction.value = true
                }
                _events.trySend(AuthGateEvent.RequireLogin)
                false
            }
        }

    fun cancel() {
        clear()
    }

    fun clear() {
        synchronized(lock) {
            pendingAction = null
            _hasPendingAction.value = false
        }
    }

    private fun resumePendingIfAuthenticated() {
        val actionToRun = synchronized(lock) {
            val current = pendingAction ?: return@synchronized null
            if (current.resetVersion != sessionManager.sessionResetVersion.value) {
                pendingAction = null
                _hasPendingAction.value = false
                return@synchronized null
            }
            pendingAction = null
            _hasPendingAction.value = false
            current.action
        }
        if (actionToRun != null && sessionManager.authState.value is AuthState.Authenticated) {
            actionToRun()
        }
    }
}
