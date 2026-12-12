package com.abhinav.kvickly.feature.auth.presentation

import com.abhinav.kvickly.feature.auth.domain.models.AccountBlockReason

data class AccountStatusUiState(
    val reason: AccountBlockReason = AccountBlockReason.PENDING_VERIFICATION,
    val isOffline: Boolean = false,
    val isLoggingOut: Boolean = false,
    val isCheckingStatus: Boolean = false,
    val feedbackMessage: UiText? = null,
    val isErrorFeedback: Boolean = false,
) {
    val isBusy: Boolean
        get() = isLoggingOut || isCheckingStatus
}
