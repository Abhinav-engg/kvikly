package com.abhinav.kvickly.feature.worker.onboarding

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingStep

internal fun workerOnboardingStepSubtitle(step: WorkerOnboardingStep): Int =
    when (step) {
        WorkerOnboardingStep.PERSONAL_DETAILS -> R.string.worker_onboarding_personal_subtitle
        WorkerOnboardingStep.ADDRESS_AND_SERVICE_AREA -> R.string.worker_onboarding_address_subtitle
        WorkerOnboardingStep.PHOTO -> R.string.worker_onboarding_photo_subtitle
        WorkerOnboardingStep.REVIEW_AND_SUBMIT -> R.string.worker_onboarding_review_subtitle
    }
