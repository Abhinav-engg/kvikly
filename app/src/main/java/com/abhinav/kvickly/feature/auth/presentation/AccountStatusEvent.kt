package com.abhinav.kvickly.feature.auth.presentation

sealed interface AccountStatusEvent {
    data object NavigateToAuth : AccountStatusEvent

    data object OpenSupportEmail : AccountStatusEvent

    data class NavigateAfterStatusRefresh(val destination: PostLoginDestination) : AccountStatusEvent
}
