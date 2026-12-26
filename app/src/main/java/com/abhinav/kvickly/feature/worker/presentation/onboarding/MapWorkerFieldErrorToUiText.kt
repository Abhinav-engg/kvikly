package com.abhinav.kvickly.feature.worker.presentation.onboarding

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.WorkerConstants
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField

internal fun mapWorkerFieldErrorToUiText(field: WorkerField): UiText =
    when (field) {
        WorkerField.NAME -> UiText(R.string.worker_validation_name_invalid)
        WorkerField.GENDER -> UiText(R.string.worker_validation_gender_required)
        WorkerField.DATE_OF_BIRTH -> UiText(R.string.worker_validation_dob_invalid)
        WorkerField.ALTERNATE_MOBILE -> UiText(R.string.worker_validation_alternate_mobile_invalid)
        WorkerField.EMAIL -> UiText(R.string.worker_validation_email_invalid)
        WorkerField.BIO -> UiText(R.string.worker_validation_bio_too_long, WorkerConstants.MAX_BIO_LENGTH)
        WorkerField.HOUSE_NUMBER -> UiText(R.string.worker_validation_house_number_required)
        WorkerField.LOCALITY -> UiText(R.string.worker_validation_locality_required)
        WorkerField.ADDRESS -> UiText(R.string.worker_validation_address_too_long, WorkerConstants.MAX_ADDRESS_LENGTH)
        WorkerField.PINCODE -> UiText(R.string.worker_validation_pincode_invalid)
        WorkerField.STATE -> UiText(R.string.worker_validation_state_invalid)
        WorkerField.CITY -> UiText(R.string.worker_validation_city_invalid)
        WorkerField.SERVICE_AREA ->
            UiText(R.string.worker_validation_service_area_too_long, WorkerConstants.MAX_SERVICE_AREA_LENGTH)
        WorkerField.JOB_ROLE -> UiText(R.string.worker_validation_job_role_required)
        WorkerField.EXPERIENCE -> UiText(R.string.worker_validation_experience_required)
        WorkerField.AADHAAR -> UiText(R.string.worker_validation_aadhaar_invalid)
        WorkerField.PROFILE_PICTURE -> UiText(R.string.worker_validation_photo_required)
    }
