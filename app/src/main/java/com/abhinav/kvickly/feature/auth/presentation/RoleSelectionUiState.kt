package com.abhinav.kvickly.feature.auth.presentation

import com.abhinav.kvickly.feature.auth.domain.models.UserRole

data class RoleSelectionUiState(
    val selectedRole: UserRole? = null,
    val isPostLogin: Boolean = false,
    val fromGuestProfile: Boolean = false,
    val isSubmitting: Boolean = false,
    val isSkipping: Boolean = false,
) {
    val canContinue: Boolean
        get() = selectedRole != null && !isSubmitting && !isSkipping
}
