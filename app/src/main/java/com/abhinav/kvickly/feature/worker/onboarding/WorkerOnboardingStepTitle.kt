package com.abhinav.kvickly.feature.worker.onboarding

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingStep

internal fun workerOnboardingStepTitle(step: WorkerOnboardingStep): Int =
    when (step) {
        WorkerOnboardingStep.PERSONAL_DETAILS -> R.string.worker_onboarding_step_personal
        WorkerOnboardingStep.ADDRESS_AND_SERVICE_AREA -> R.string.worker_onboarding_step_address
        WorkerOnboardingStep.PHOTO -> R.string.worker_onboarding_step_photo
        WorkerOnboardingStep.REVIEW_AND_SUBMIT -> R.string.worker_onboarding_step_review
    }
