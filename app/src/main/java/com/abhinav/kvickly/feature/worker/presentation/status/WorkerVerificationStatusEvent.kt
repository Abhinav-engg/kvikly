package com.abhinav.kvickly.feature.worker.presentation.status

sealed interface WorkerVerificationStatusEvent {
    data object NavigateToOnboarding : WorkerVerificationStatusEvent

    data object NavigateToHome : WorkerVerificationStatusEvent

    data object NavigateToAuth : WorkerVerificationStatusEvent

    data object OpenSupportEmail : WorkerVerificationStatusEvent
}
