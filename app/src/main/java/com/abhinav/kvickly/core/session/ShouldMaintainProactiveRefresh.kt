package com.abhinav.kvickly.core.session

internal fun shouldMaintainProactiveRefresh(state: AuthState): Boolean =
    state is AuthState.Authenticated ||
        (state is AuthState.Blocked && state.reason == BlockedReason.PENDING_VERIFICATION)
