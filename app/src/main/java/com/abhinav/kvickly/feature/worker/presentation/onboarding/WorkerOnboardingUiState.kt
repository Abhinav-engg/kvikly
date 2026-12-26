package com.abhinav.kvickly.feature.worker.presentation.onboarding

import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.domain.models.WorkerExperience
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender
import com.abhinav.kvickly.feature.worker.domain.models.WorkerJobRole

data class WorkerOnboardingUiState(
    val currentStep: WorkerOnboardingStep = WorkerOnboardingStep.BASIC,
    val name: String = "",
    val gender: WorkerGender? = null,
    val dateOfBirth: String = "",
    val alternateMobileNumber: String = "",
    val emailId: String = "",
    val houseNumber: String = "",
    val locality: String = "",
    val pincode: String = "",
    val state: String = "",
    val city: String = "",
    val jobRole: WorkerJobRole? = null,
    val experience: WorkerExperience? = null,
    val aadhaarNumber: String = "",
    val selectedPhotoUri: String? = null,
    val uploadedPhotoUrl: String? = null,
    val fieldErrors: Map<WorkerField, UiText> = emptyMap(),
    val bannerError: UiText? = null,
    val isOffline: Boolean = false,
    val isUploadingPhoto: Boolean = false,
    val isSubmitting: Boolean = false,
) {
    val isBusy: Boolean
        get() = isUploadingPhoto || isSubmitting

    val canGoBack: Boolean
        get() = currentStep != WorkerOnboardingStep.BASIC && !isBusy

    val isCurrentStepComplete: Boolean
        get() = when (currentStep) {
            WorkerOnboardingStep.BASIC ->
                name.isNotBlank() && gender != null && dateOfBirth.isNotBlank()
            WorkerOnboardingStep.CONTACT ->
                alternateMobileNumber.isNotBlank() && emailId.isNotBlank()
            WorkerOnboardingStep.LOCATION ->
                houseNumber.isNotBlank() &&
                    locality.isNotBlank() &&
                    city.isNotBlank() &&
                    state.isNotBlank() &&
                    pincode.isNotBlank()
            WorkerOnboardingStep.WORK ->
                jobRole != null && experience != null
            WorkerOnboardingStep.PHOTO ->
                !uploadedPhotoUrl.isNullOrBlank()
            WorkerOnboardingStep.REVIEW_AND_SUBMIT -> true
        }

    val canContinue: Boolean
        get() = !isBusy && isCurrentStepComplete

    val canSubmit: Boolean
        get() = !isBusy
}
