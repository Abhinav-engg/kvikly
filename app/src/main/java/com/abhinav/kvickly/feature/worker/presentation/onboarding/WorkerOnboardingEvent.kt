package com.abhinav.kvickly.feature.worker.presentation.onboarding

import com.abhinav.kvickly.feature.auth.presentation.UiText

sealed interface WorkerOnboardingEvent {
    data object NavigateToVerificationStatus : WorkerOnboardingEvent

    data object NavigateToHome : WorkerOnboardingEvent

    data object NavigateToAuth : WorkerOnboardingEvent

    data class ShowMessage(val message: UiText) : WorkerOnboardingEvent
}
