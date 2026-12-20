package com.abhinav.kvickly.feature.worker.presentation.onboarding

import com.abhinav.kvickly.feature.worker.domain.models.WorkerField

internal fun stepForWorkerField(field: WorkerField): WorkerOnboardingStep =
    when (field) {
        WorkerField.NAME,
        WorkerField.GENDER,
        WorkerField.DATE_OF_BIRTH,
        WorkerField.ALTERNATE_MOBILE,
        WorkerField.EMAIL,
        WorkerField.BIO,
        -> WorkerOnboardingStep.PERSONAL_DETAILS
        WorkerField.ADDRESS,
        WorkerField.PINCODE,
        WorkerField.STATE,
        WorkerField.CITY,
        WorkerField.SERVICE_AREA,
        -> WorkerOnboardingStep.ADDRESS_AND_SERVICE_AREA
        WorkerField.PROFILE_PICTURE -> WorkerOnboardingStep.PHOTO
    }
