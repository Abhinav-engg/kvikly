package com.abhinav.kvickly.feature.worker.presentation.onboarding

import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender

internal data class WorkerOnboardingDraft(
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
    val uploadedPhotoUri: String? = null,
)
