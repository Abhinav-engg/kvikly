package com.abhinav.kvickly.core.session

import com.abhinav.kvickly.core.network.ForcedLogoutReason

sealed interface SessionRestoreResult {
    data class Authenticated(val user: SessionUser) : SessionRestoreResult

    data class Blocked(
        val reason: BlockedReason,
        val user: SessionUser? = null,
    ) : SessionRestoreResult

    data class Expired(val reason: ForcedLogoutReason) : SessionRestoreResult

    data object NoSession : SessionRestoreResult
}
