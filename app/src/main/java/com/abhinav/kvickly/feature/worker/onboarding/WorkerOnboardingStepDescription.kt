package com.abhinav.kvickly.feature.worker.onboarding

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingStep

internal fun workerOnboardingStepDescription(step: WorkerOnboardingStep): Int? =
    when (step) {
        WorkerOnboardingStep.BASIC -> R.string.worker_onboarding_step_basic_description
        WorkerOnboardingStep.CONTACT,
        WorkerOnboardingStep.LOCATION,
        WorkerOnboardingStep.WORK,
        WorkerOnboardingStep.PHOTO,
        WorkerOnboardingStep.REVIEW_AND_SUBMIT,
        -> null
    }
