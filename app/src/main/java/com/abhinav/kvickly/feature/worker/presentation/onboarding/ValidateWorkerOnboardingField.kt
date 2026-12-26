package com.abhinav.kvickly.feature.worker.presentation.onboarding

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.domain.joinWorkerAddress
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.domain.validation.validateAadhaar
import com.abhinav.kvickly.feature.worker.domain.validation.validateAddress
import com.abhinav.kvickly.feature.worker.domain.validation.validateAlternateMobile
import com.abhinav.kvickly.feature.worker.domain.validation.validateDateOfBirth
import com.abhinav.kvickly.feature.worker.domain.validation.validateEmail
import com.abhinav.kvickly.feature.worker.domain.validation.validateExperience
import com.abhinav.kvickly.feature.worker.domain.validation.validateGender
import com.abhinav.kvickly.feature.worker.domain.validation.validateHouseNumber
import com.abhinav.kvickly.feature.worker.domain.validation.validateJobRole
import com.abhinav.kvickly.feature.worker.domain.validation.validateLocality
import com.abhinav.kvickly.feature.worker.domain.validation.validatePincode
import com.abhinav.kvickly.feature.worker.domain.validation.validateProfilePicture
import com.abhinav.kvickly.feature.worker.domain.validation.validateRegionName
import com.abhinav.kvickly.feature.worker.domain.validation.validateWorkerName

internal fun validateWorkerOnboardingField(
    field: WorkerField,
    state: WorkerOnboardingUiState,
    loginPhone: String?,
): UiText? =
    when (field) {
        WorkerField.NAME -> validateWorkerName(state.name)
        WorkerField.GENDER -> validateGender(state.gender)
        WorkerField.DATE_OF_BIRTH -> validateDateOfBirth(state.dateOfBirth)
        WorkerField.ALTERNATE_MOBILE -> {
            if (state.alternateMobileNumber.trim().isEmpty()) {
                UiText(R.string.worker_validation_alternate_mobile_required)
            } else {
                validateAlternateMobile(state.alternateMobileNumber, loginPhone)
            }
        }
        WorkerField.EMAIL -> {
            if (state.emailId.trim().isEmpty()) {
                UiText(R.string.worker_validation_email_required)
            } else {
                validateEmail(state.emailId)
            }
        }
        WorkerField.BIO -> null
        WorkerField.HOUSE_NUMBER -> validateHouseNumber(state.houseNumber)
        WorkerField.LOCALITY -> validateLocality(state.locality)
        WorkerField.ADDRESS -> {
            if (state.houseNumber.isNotBlank() && state.locality.isNotBlank()) {
                validateAddress(joinWorkerAddress(state.houseNumber, state.locality))
            } else {
                null
            }
        }
        WorkerField.PINCODE -> validatePincode(state.pincode)
        WorkerField.STATE -> validateRegionName(state.state, isCity = false)
        WorkerField.CITY -> validateRegionName(state.city, isCity = true)
        WorkerField.SERVICE_AREA -> null
        WorkerField.JOB_ROLE -> validateJobRole(state.jobRole)
        WorkerField.EXPERIENCE -> validateExperience(state.experience)
        WorkerField.AADHAAR -> validateAadhaar(state.aadhaarNumber)
        WorkerField.PROFILE_PICTURE -> validateProfilePicture(state.uploadedPhotoUrl)
    }
