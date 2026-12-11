package com.abhinav.kvickly.core.session

sealed interface AuthGateEvent {
    data object RequireLogin : AuthGateEvent

    data class Blocked(val reason: BlockedReason) : AuthGateEvent
}
