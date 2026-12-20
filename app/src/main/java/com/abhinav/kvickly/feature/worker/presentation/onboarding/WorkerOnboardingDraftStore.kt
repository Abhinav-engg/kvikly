package com.abhinav.kvickly.feature.worker.presentation.onboarding

import androidx.lifecycle.SavedStateHandle
import com.abhinav.kvickly.feature.worker.WorkerConstants
import com.abhinav.kvickly.feature.worker.data.mapper.parseWorkerGender

internal class WorkerOnboardingDraftStore(
    private val savedStateHandle: SavedStateHandle,
) {
    fun restore(): WorkerOnboardingDraft {
        val rawStep = savedStateHandle.get<String>(WorkerConstants.KEY_STEP)
        val step = WorkerOnboardingStep.entries.firstOrNull { it.name == rawStep }
            ?: WorkerOnboardingStep.PERSONAL_DETAILS
        return WorkerOnboardingDraft(
            currentStep = step,
            name = savedStateHandle.get<String>(WorkerConstants.KEY_NAME).orEmpty(),
            gender = parseWorkerGender(savedStateHandle.get<String>(WorkerConstants.KEY_GENDER)),
            dateOfBirth = savedStateHandle.get<String>(WorkerConstants.KEY_DOB).orEmpty(),
            alternateMobileNumber = savedStateHandle.get<String>(WorkerConstants.KEY_ALTERNATE_MOBILE).orEmpty(),
            emailId = savedStateHandle.get<String>(WorkerConstants.KEY_EMAIL).orEmpty(),
            bio = savedStateHandle.get<String>(WorkerConstants.KEY_BIO).orEmpty(),
            address = savedStateHandle.get<String>(WorkerConstants.KEY_ADDRESS).orEmpty(),
            pincode = savedStateHandle.get<String>(WorkerConstants.KEY_PINCODE).orEmpty(),
            state = savedStateHandle.get<String>(WorkerConstants.KEY_STATE).orEmpty(),
            city = savedStateHandle.get<String>(WorkerConstants.KEY_CITY).orEmpty(),
            serviceArea = savedStateHandle.get<String>(WorkerConstants.KEY_SERVICE_AREA).orEmpty(),
            selectedPhotoUri = savedStateHandle.get<String>(WorkerConstants.KEY_PHOTO_URI),
            uploadedPhotoUrl = savedStateHandle.get<String>(WorkerConstants.KEY_UPLOADED_PHOTO_URL),
            uploadedPhotoUri = savedStateHandle.get<String>(WorkerConstants.KEY_UPLOADED_PHOTO_URI),
        )
    }

    fun save(state: WorkerOnboardingUiState, uploadedPhotoUri: String?) {
        savedStateHandle[WorkerConstants.KEY_STEP] = state.currentStep.name
        savedStateHandle[WorkerConstants.KEY_NAME] = state.name
        savedStateHandle[WorkerConstants.KEY_GENDER] = state.gender?.name
        savedStateHandle[WorkerConstants.KEY_DOB] = state.dateOfBirth
        savedStateHandle[WorkerConstants.KEY_ALTERNATE_MOBILE] = state.alternateMobileNumber
        savedStateHandle[WorkerConstants.KEY_EMAIL] = state.emailId
        savedStateHandle[WorkerConstants.KEY_BIO] = state.bio
        savedStateHandle[WorkerConstants.KEY_ADDRESS] = state.address
        savedStateHandle[WorkerConstants.KEY_PINCODE] = state.pincode
        savedStateHandle[WorkerConstants.KEY_STATE] = state.state
        savedStateHandle[WorkerConstants.KEY_CITY] = state.city
        savedStateHandle[WorkerConstants.KEY_SERVICE_AREA] = state.serviceArea
        savedStateHandle[WorkerConstants.KEY_PHOTO_URI] = state.selectedPhotoUri
        savedStateHandle[WorkerConstants.KEY_UPLOADED_PHOTO_URL] = state.uploadedPhotoUrl
        savedStateHandle[WorkerConstants.KEY_UPLOADED_PHOTO_URI] = uploadedPhotoUri
    }

    fun clear() {
        listOf(
            WorkerConstants.KEY_STEP,
            WorkerConstants.KEY_NAME,
            WorkerConstants.KEY_GENDER,
            WorkerConstants.KEY_DOB,
            WorkerConstants.KEY_ALTERNATE_MOBILE,
            WorkerConstants.KEY_EMAIL,
            WorkerConstants.KEY_BIO,
            WorkerConstants.KEY_ADDRESS,
            WorkerConstants.KEY_PINCODE,
            WorkerConstants.KEY_STATE,
            WorkerConstants.KEY_CITY,
            WorkerConstants.KEY_SERVICE_AREA,
            WorkerConstants.KEY_PHOTO_URI,
            WorkerConstants.KEY_UPLOADED_PHOTO_URL,
            WorkerConstants.KEY_UPLOADED_PHOTO_URI,
        ).forEach { key -> savedStateHandle.remove<String>(key) }
    }
}
