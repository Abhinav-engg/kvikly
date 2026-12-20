package com.abhinav.kvickly.feature.worker.presentation.status

import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.domain.models.WorkerProfile
import com.abhinav.kvickly.feature.worker.domain.models.WorkerVerificationStatus

data class WorkerVerificationStatusUiState(
    val status: WorkerVerificationStatus = WorkerVerificationStatus.PENDING,
    val profile: WorkerProfile? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoggingOut: Boolean = false,
    val isOffline: Boolean = false,
    val feedbackMessage: UiText? = null,
    val isErrorFeedback: Boolean = false,
) {
    val isBusy: Boolean
        get() = isLoading || isRefreshing || isLoggingOut
}
