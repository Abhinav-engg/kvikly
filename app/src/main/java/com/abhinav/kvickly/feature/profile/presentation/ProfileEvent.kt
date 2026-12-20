package com.abhinav.kvickly.feature.profile.presentation

import com.abhinav.kvickly.feature.auth.presentation.UiText

sealed interface ProfileEvent {
    data object NavigateToLogin : ProfileEvent

    data object NavigateAfterLogout : ProfileEvent

    data object NavigateToLanguageSelection : ProfileEvent

    data object NavigateToAuth : ProfileEvent

    data class ShowMessage(
        val message: UiText,
        val isError: Boolean = false,
    ) : ProfileEvent
}
