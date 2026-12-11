package com.abhinav.kvickly.feature.auth.domain.models

sealed interface RestoredSession {
    data class Authenticated(val session: Session) : RestoredSession

    data class Blocked(
        val reason: AccountBlockReason,
        val user: User? = null,
    ) : RestoredSession

    data object Expired : RestoredSession

    data object None : RestoredSession
}
