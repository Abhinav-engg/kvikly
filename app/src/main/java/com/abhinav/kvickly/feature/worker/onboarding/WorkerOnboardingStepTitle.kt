package com.abhinav.kvickly.feature.worker.onboarding

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingStep

internal fun workerOnboardingStepTitle(step: WorkerOnboardingStep): Int =
    when (step) {
        WorkerOnboardingStep.BASIC -> R.string.worker_onboarding_step_basic
        WorkerOnboardingStep.CONTACT -> R.string.worker_onboarding_step_contact
        WorkerOnboardingStep.LOCATION -> R.string.worker_onboarding_step_location
        WorkerOnboardingStep.WORK -> R.string.worker_onboarding_step_work
        WorkerOnboardingStep.PHOTO -> R.string.worker_onboarding_step_photo
        WorkerOnboardingStep.REVIEW_AND_SUBMIT -> R.string.worker_onboarding_step_review
    }
