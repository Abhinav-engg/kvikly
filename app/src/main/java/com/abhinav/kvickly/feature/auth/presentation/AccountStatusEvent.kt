package com.abhinav.kvickly.feature.auth.presentation

sealed interface AccountStatusEvent {
    data object NavigateToAuth : AccountStatusEvent

    data class NavigateAfterStatusRefresh(val destination: PostLoginDestination) : AccountStatusEvent
}
