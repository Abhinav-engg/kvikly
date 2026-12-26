package com.abhinav.kvickly.feature.worker.presentation.onboarding

import com.abhinav.kvickly.feature.worker.domain.models.WorkerExperience
import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender
import com.abhinav.kvickly.feature.worker.domain.models.WorkerJobRole

internal data class WorkerOnboardingDraft(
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
    val selectedPhotoUri: String? = null,
    val uploadedPhotoUrl: String? = null,
    val uploadedPhotoUri: String? = null,
)
