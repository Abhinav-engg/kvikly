package com.abhinav.kvickly.feature.profile.presentation

sealed interface ProfileEvent {
    data object NavigateToLogin : ProfileEvent

    data object NavigateAfterLogout : ProfileEvent
}
