package com.abhinav.kvickly.feature.worker.presentation.verification

import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.domain.models.VerificationAttempt

data class WorkerVerificationUiState(
    val step: WorkerVerificationStep = WorkerVerificationStep.LOADING,
    val attempt: VerificationAttempt? = null,
    val consentAccepted: Boolean = false,
    val activeLaunchUrl: String? = null,
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val failureReason: String? = null,
    val feedbackMessage: UiText? = null,
    val isErrorFeedback: Boolean = false,
) {
    val isBusy: Boolean
        get() = step == WorkerVerificationStep.LOADING ||
            step == WorkerVerificationStep.REDIRECTING ||
            step == WorkerVerificationStep.VERIFYING ||
            isRefreshing
}
