package com.abhinav.kvickly.feature.profile.presentation

import com.abhinav.kvickly.feature.auth.presentation.UiText

sealed interface ProfileContentState {
    data object Loading : ProfileContentState

    data object Guest : ProfileContentState

    data class LoggedIn(
        val role: UiText,
        val phone: UiText,
        val status: UiText,
    ) : ProfileContentState
}

data class ProfileUiState(
    val content: ProfileContentState = ProfileContentState.Loading,
    val showLogoutDialog: Boolean = false,
    val isLoggingOut: Boolean = false,
)
