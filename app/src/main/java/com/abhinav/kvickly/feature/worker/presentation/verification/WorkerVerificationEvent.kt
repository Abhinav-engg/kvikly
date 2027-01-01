package com.abhinav.kvickly.feature.worker.presentation.verification

sealed interface WorkerVerificationEvent {
    data class OpenBrowser(val url: String) : WorkerVerificationEvent

    data object NavigateToHome : WorkerVerificationEvent

    data object NavigateToOnboarding : WorkerVerificationEvent

    data object NavigateToAuth : WorkerVerificationEvent

    data object OpenSupportEmail : WorkerVerificationEvent
}
