package com.abhinav.kvickly.feature.worker.presentation.onboarding

import com.abhinav.kvickly.feature.worker.domain.models.WorkerField

internal fun stepForWorkerField(field: WorkerField): WorkerOnboardingStep =
    when (field) {
        WorkerField.NAME,
        WorkerField.GENDER,
        WorkerField.DATE_OF_BIRTH,
        -> WorkerOnboardingStep.BASIC
        WorkerField.ALTERNATE_MOBILE,
        WorkerField.EMAIL,
        -> WorkerOnboardingStep.CONTACT
        WorkerField.HOUSE_NUMBER,
        WorkerField.LOCALITY,
        WorkerField.ADDRESS,
        WorkerField.PINCODE,
        WorkerField.STATE,
        WorkerField.CITY,
        -> WorkerOnboardingStep.LOCATION
        WorkerField.JOB_ROLE,
        WorkerField.EXPERIENCE,
        WorkerField.AADHAAR,
        -> WorkerOnboardingStep.WORK
        WorkerField.PROFILE_PICTURE -> WorkerOnboardingStep.PHOTO
        WorkerField.BIO,
        WorkerField.SERVICE_AREA,
        -> WorkerOnboardingStep.REVIEW_AND_SUBMIT
    }
