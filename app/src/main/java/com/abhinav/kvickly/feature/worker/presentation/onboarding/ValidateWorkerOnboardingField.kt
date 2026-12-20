package com.abhinav.kvickly.feature.worker.presentation.onboarding

import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.domain.validation.validateAddress
import com.abhinav.kvickly.feature.worker.domain.validation.validateAlternateMobile
import com.abhinav.kvickly.feature.worker.domain.validation.validateBio
import com.abhinav.kvickly.feature.worker.domain.validation.validateDateOfBirth
import com.abhinav.kvickly.feature.worker.domain.validation.validateEmail
import com.abhinav.kvickly.feature.worker.domain.validation.validateGender
import com.abhinav.kvickly.feature.worker.domain.validation.validatePincode
import com.abhinav.kvickly.feature.worker.domain.validation.validateProfilePicture
import com.abhinav.kvickly.feature.worker.domain.validation.validateRegionName
import com.abhinav.kvickly.feature.worker.domain.validation.validateServiceArea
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
        WorkerField.ALTERNATE_MOBILE -> validateAlternateMobile(state.alternateMobileNumber, loginPhone)
        WorkerField.EMAIL -> validateEmail(state.emailId)
        WorkerField.BIO -> validateBio(state.bio)
        WorkerField.ADDRESS -> validateAddress(state.address)
        WorkerField.PINCODE -> validatePincode(state.pincode)
        WorkerField.STATE -> validateRegionName(state.state, isCity = false)
        WorkerField.CITY -> validateRegionName(state.city, isCity = true)
        WorkerField.SERVICE_AREA -> validateServiceArea(state.serviceArea)
        WorkerField.PROFILE_PICTURE -> validateProfilePicture(state.uploadedPhotoUrl)
    }
