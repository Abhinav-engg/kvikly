package com.abhinav.kvickly.core.session

internal fun resolveAuthStateForUser(user: SessionUser): AuthState =
    when (user.status) {
        SessionUserStatus.ACTIVE -> AuthState.Authenticated(user)
        SessionUserStatus.SUSPENDED -> AuthState.Blocked(BlockedReason.SUSPENDED, user)
        SessionUserStatus.PENDING_VERIFICATION -> AuthState.Blocked(BlockedReason.PENDING_VERIFICATION, user)
    }
