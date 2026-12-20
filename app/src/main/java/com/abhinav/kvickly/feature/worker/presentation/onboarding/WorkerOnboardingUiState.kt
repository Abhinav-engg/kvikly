package com.abhinav.kvickly.feature.worker.presentation.onboarding

import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender

data class WorkerOnboardingUiState(
    val currentStep: WorkerOnboardingStep = WorkerOnboardingStep.PERSONAL_DETAILS,
    val name: String = "",
    val gender: WorkerGender? = null,
    val dateOfBirth: String = "",
    val alternateMobileNumber: String = "",
    val emailId: String = "",
    val bio: String = "",
    val address: String = "",
    val pincode: String = "",
    val state: String = "",
    val city: String = "",
    val serviceArea: String = "",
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
        get() = currentStep != WorkerOnboardingStep.PERSONAL_DETAILS && !isBusy

    val canSubmit: Boolean
        get() = !isBusy
}
