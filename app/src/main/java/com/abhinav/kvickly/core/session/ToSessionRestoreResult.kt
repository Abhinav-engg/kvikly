package com.abhinav.kvickly.core.session

internal fun toSessionRestoreResult(authState: AuthState): SessionRestoreResult =
    when (authState) {
        is AuthState.Authenticated -> SessionRestoreResult.Authenticated(authState.user)
        is AuthState.Blocked -> SessionRestoreResult.Blocked(authState.reason, authState.user)
        else -> SessionRestoreResult.NoSession
    }
