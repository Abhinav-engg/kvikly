package com.abhinav.kvickly.feature.profile.presentation

import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.domain.models.WorkerProfile

sealed interface ProfileContentState {
    data object Loading : ProfileContentState

    data object Guest : ProfileContentState

    data class LoggedIn(
        val role: UiText,
        val phone: UiText,
        val status: UiText,
        val name: String? = null,
        val isWorker: Boolean = false,
    ) : ProfileContentState
}

data class NameEditState(
    val value: String = "",
    val error: UiText? = null,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
)

data class WorkerProfileEditState(
    val profile: WorkerProfile? = null,
    val bio: String = "",
    val serviceArea: String = "",
    val alternateMobileNumber: String = "",
    val emailId: String = "",
    val fieldErrors: Map<WorkerField, UiText> = emptyMap(),
    val isLoading: Boolean = false,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val loadError: UiText? = null,
)

data class ProfileUiState(
    val content: ProfileContentState = ProfileContentState.Loading,
    val showLogoutDialog: Boolean = false,
    val isLoggingOut: Boolean = false,
    val isOffline: Boolean = false,
    val nameEdit: NameEditState = NameEditState(),
    val workerEdit: WorkerProfileEditState = WorkerProfileEditState(),
) {
    val isBusy: Boolean
        get() = isLoggingOut || nameEdit.isSaving || workerEdit.isSaving
}
