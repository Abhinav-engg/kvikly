package com.abhinav.kvickly.core.session

sealed interface AuthState {
    data object Loading : AuthState

    data object Guest : AuthState

    data object OtpPending : AuthState

    data class Authenticated(val user: SessionUser) : AuthState

    data class Blocked(
        val reason: BlockedReason,
        val user: SessionUser? = null,
    ) : AuthState
}
