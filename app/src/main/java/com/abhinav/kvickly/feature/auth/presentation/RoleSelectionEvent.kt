package com.abhinav.kvickly.feature.auth.presentation

import com.abhinav.kvickly.feature.auth.domain.models.UserRole

sealed interface RoleSelectionEvent {
    data class NavigateToPhone(val role: UserRole) : RoleSelectionEvent

    data object NavigateToPostLoginNext : RoleSelectionEvent

    data object NavigateToGuestHome : RoleSelectionEvent
}
