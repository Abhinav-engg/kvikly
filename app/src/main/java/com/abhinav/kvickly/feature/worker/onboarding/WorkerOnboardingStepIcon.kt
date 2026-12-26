package com.abhinav.kvickly.feature.worker.onboarding

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingStep

internal fun workerOnboardingStepIcon(step: WorkerOnboardingStep): Int =
    when (step) {
        WorkerOnboardingStep.BASIC -> R.drawable.ic_worker_person
        WorkerOnboardingStep.CONTACT -> R.drawable.ic_worker_phone
        WorkerOnboardingStep.LOCATION -> R.drawable.ic_worker_location
        WorkerOnboardingStep.WORK -> R.drawable.ic_worker_id_card
        WorkerOnboardingStep.PHOTO -> R.drawable.ic_auth_profile
        WorkerOnboardingStep.REVIEW_AND_SUBMIT -> R.drawable.ic_worker_id_card
    }
