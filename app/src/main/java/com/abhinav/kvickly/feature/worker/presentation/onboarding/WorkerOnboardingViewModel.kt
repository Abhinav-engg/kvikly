package com.abhinav.kvickly.feature.worker.presentation.onboarding

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.network.ConnectivityObserver
import com.abhinav.kvickly.core.session.AuthState
import com.abhinav.kvickly.core.session.SessionManager
import com.abhinav.kvickly.core.session.SessionStore
import com.abhinav.kvickly.core.session.SessionUser
import com.abhinav.kvickly.feature.auth.data.toDomainUser
import com.abhinav.kvickly.feature.auth.presentation.ActionDebouncer
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.WorkerConstants
import com.abhinav.kvickly.feature.worker.domain.joinWorkerAddress
import com.abhinav.kvickly.feature.worker.domain.models.CreateWorkerProfileInput
import com.abhinav.kvickly.feature.worker.domain.models.WorkerError
import com.abhinav.kvickly.feature.worker.domain.models.WorkerExperience
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender
import com.abhinav.kvickly.feature.worker.domain.models.WorkerJobRole
import com.abhinav.kvickly.feature.worker.domain.models.WorkerResult
import com.abhinav.kvickly.feature.worker.domain.models.WorkerRouteDestination
import com.abhinav.kvickly.feature.worker.domain.models.WorkerVerificationStatus
import com.abhinav.kvickly.feature.worker.domain.usecase.CreateWorkerProfileUseCase
import com.abhinav.kvickly.feature.worker.domain.usecase.ResolveWorkerDestinationUseCase
import com.abhinav.kvickly.feature.worker.domain.usecase.UploadProfilePictureUseCase
import com.abhinav.kvickly.feature.worker.presentation.WorkerErrorMessages
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class WorkerOnboardingViewModel @Inject constructor(
    private val createWorkerProfileUseCase: CreateWorkerProfileUseCase,
    private val uploadProfilePictureUseCase: UploadProfilePictureUseCase,
    private val resolveWorkerDestinationUseCase: ResolveWorkerDestinationUseCase,
    private val sessionManager: SessionManager,
    private val sessionStore: SessionStore,
    private val connectivityObserver: ConnectivityObserver,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val draftStore = WorkerOnboardingDraftStore(savedStateHandle)
    private val initialDraft = draftStore.restore()
    private var uploadedPhotoUri: String? = initialDraft.uploadedPhotoUri

    private val _uiState = MutableStateFlow(
        WorkerOnboardingUiState(
            currentStep = initialDraft.currentStep,
            name = initialDraft.name,
            gender = initialDraft.gender,
            dateOfBirth = initialDraft.dateOfBirth,
            alternateMobileNumber = initialDraft.alternateMobileNumber,
            emailId = initialDraft.emailId,
            houseNumber = initialDraft.houseNumber,
            locality = initialDraft.locality,
            pincode = initialDraft.pincode,
            state = initialDraft.state,
            city = initialDraft.city,
            jobRole = initialDraft.jobRole,
            experience = initialDraft.experience,
            selectedPhotoUri = initialDraft.selectedPhotoUri,
            uploadedPhotoUrl = initialDraft.uploadedPhotoUrl,
            isOffline = !connectivityObserver.isCurrentlyOnline(),
        ),
    )
    val uiState: StateFlow<WorkerOnboardingUiState> = _uiState.asStateFlow()

    private val _events = Channel<WorkerOnboardingEvent>(Channel.BUFFERED)
    val events: Flow<WorkerOnboardingEvent> = _events.receiveAsFlow()

    private val debouncer = ActionDebouncer()

    init {
        viewModelScope.launch {
            connectivityObserver.isOnline.collect { online ->
                _uiState.update { it.copy(isOffline = !online) }
            }
        }
    }

    fun onNameChanged(value: String) = updateField(WorkerField.NAME) { it.copy(name = value) }

    fun onGenderSelected(gender: WorkerGender) = updateField(WorkerField.GENDER) { it.copy(gender = gender) }

    fun onDateOfBirthChanged(value: String) = updateField(WorkerField.DATE_OF_BIRTH) { it.copy(dateOfBirth = value) }

    fun onAlternateMobileChanged(value: String) {
        val digits = value.filter(Char::isDigit).take(WorkerConstants.MOBILE_LENGTH)
        updateField(WorkerField.ALTERNATE_MOBILE) { it.copy(alternateMobileNumber = digits) }
    }

    fun onEmailChanged(value: String) = updateField(WorkerField.EMAIL) { it.copy(emailId = value) }

    fun onHouseNumberChanged(value: String) =
        updateAddressField(WorkerField.HOUSE_NUMBER) { it.copy(houseNumber = value) }

    fun onLocalityChanged(value: String) =
        updateAddressField(WorkerField.LOCALITY) { it.copy(locality = value) }

    fun onPincodeChanged(value: String) {
        val digits = value.filter(Char::isDigit).take(WorkerConstants.PINCODE_LENGTH)
        updateField(WorkerField.PINCODE) { it.copy(pincode = digits) }
    }

    fun onStateChanged(value: String) = updateField(WorkerField.STATE) { it.copy(state = value) }

    fun onCityChanged(value: String) = updateField(WorkerField.CITY) { it.copy(city = value) }

    fun onJobRoleSelected(jobRole: WorkerJobRole) = updateField(WorkerField.JOB_ROLE) { it.copy(jobRole = jobRole) }

    fun onExperienceSelected(experience: WorkerExperience) =
        updateField(WorkerField.EXPERIENCE) { it.copy(experience = experience) }

    fun onAadhaarChanged(value: String) {
        if (_uiState.value.isBusy) return
        val digits = value.filter(Char::isDigit).take(WorkerConstants.AADHAAR_LENGTH)
        _uiState.update { current ->
            current.copy(
                aadhaarNumber = digits,
                fieldErrors = current.fieldErrors - WorkerField.AADHAAR,
                bannerError = null,
            )
        }
    }

    fun onPhotoSelected(uriString: String?) {
        if (_uiState.value.isBusy) return
        if (uriString != uploadedPhotoUri) {
            uploadedPhotoUri = null
        }
        updateField(WorkerField.PROFILE_PICTURE) { current ->
            current.copy(
                selectedPhotoUri = uriString,
                uploadedPhotoUrl = if (uriString == uploadedPhotoUri) current.uploadedPhotoUrl else null,
            )
        }
    }

    fun onFieldFocusLost(field: WorkerField) {
        val state = _uiState.value
        val loginPhone = currentSessionUser()?.phone
        val error = validateWorkerOnboardingField(field, state, loginPhone)
        _uiState.update { current ->
            var updatedErrors = if (error != null) {
                current.fieldErrors + (field to error)
            } else {
                current.fieldErrors - field
            }
            if (field == WorkerField.HOUSE_NUMBER || field == WorkerField.LOCALITY) {
                val joinedError = validateWorkerOnboardingField(WorkerField.ADDRESS, state, loginPhone)
                updatedErrors = if (joinedError != null) {
                    updatedErrors + (WorkerField.ADDRESS to joinedError)
                } else {
                    updatedErrors - WorkerField.ADDRESS
                }
            }
            current.copy(fieldErrors = updatedErrors)
        }
    }

    fun onNextStepClick() {
        val state = _uiState.value
        if (!state.canContinue || !debouncer.canTrigger()) return
        val nextStep = state.currentStep.next() ?: return
        val stepErrors = validateWorkerOnboardingStep(state.currentStep, state, currentSessionUser()?.phone)
        if (stepErrors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = it.fieldErrors + stepErrors, bannerError = null) }
            return
        }
        updateAndPersist { it.copy(currentStep = nextStep, bannerError = null) }
    }

    fun onPreviousStepClick() {
        val state = _uiState.value
        if (!state.canGoBack || !debouncer.canTrigger()) return
        val previousStep = state.currentStep.previous() ?: return
        updateAndPersist { it.copy(currentStep = previousStep, bannerError = null) }
    }

    fun onUploadPhotoClick() {
        val state = _uiState.value
        if (state.isBusy || !debouncer.canTrigger()) return
        val uri = state.selectedPhotoUri?.takeIf { it.isNotBlank() }
        if (uri == null) {
            val error = UiText(R.string.worker_validation_photo_required)
            _uiState.update {
                it.copy(fieldErrors = it.fieldErrors + (WorkerField.PROFILE_PICTURE to error))
            }
            return
        }
        if (!state.uploadedPhotoUrl.isNullOrBlank() && uploadedPhotoUri == uri) {
            viewModelScope.launch {
                _events.send(WorkerOnboardingEvent.ShowMessage(UiText(R.string.worker_onboarding_photo_uploaded)))
            }
            return
        }
        _uiState.update {
            it.copy(
                isUploadingPhoto = true,
                bannerError = null,
                fieldErrors = it.fieldErrors - WorkerField.PROFILE_PICTURE,
            )
        }
        viewModelScope.launch {
            when (val result = uploadProfilePictureUseCase(uri)) {
                is WorkerResult.Success -> {
                    uploadedPhotoUri = uri
                    updateAndPersist {
                        it.copy(
                            isUploadingPhoto = false,
                            uploadedPhotoUrl = result.data,
                            bannerError = null,
                            fieldErrors = it.fieldErrors - WorkerField.PROFILE_PICTURE,
                        )
                    }
                    _events.send(WorkerOnboardingEvent.ShowMessage(UiText(R.string.worker_onboarding_photo_uploaded)))
                }
                is WorkerResult.Failure -> handlePhotoUploadFailure(result.error)
            }
        }
    }

    fun onSubmitClick() {
        val state = _uiState.value
        if (state.isBusy || !debouncer.canTrigger()) return
        val errors = validateWorkerOnboardingStep(
            WorkerOnboardingStep.REVIEW_AND_SUBMIT,
            state,
            currentSessionUser()?.phone,
        )
        if (errors.isNotEmpty()) {
            val targetStep = errors.keys.minOfOrNull { stepForWorkerField(it).stepIndex }
                ?.let { WorkerOnboardingStep.entries[it] }
                ?: state.currentStep
            updateAndPersist {
                it.copy(
                    currentStep = targetStep,
                    fieldErrors = errors,
                    bannerError = null,
                )
            }
            return
        }
        val gender = state.gender ?: return
        val dateOfBirth = runCatching { LocalDate.parse(state.dateOfBirth.trim()) }.getOrNull() ?: return
        val input = CreateWorkerProfileInput(
            name = state.name.trim(),
            gender = gender,
            dateOfBirth = dateOfBirth,
            alternateMobileNumber = state.alternateMobileNumber.trim().takeIf { it.isNotEmpty() },
            emailId = state.emailId.trim().takeIf { it.isNotEmpty() },
            bio = null,
            address = joinWorkerAddress(state.houseNumber, state.locality),
            pincode = state.pincode.trim(),
            state = state.state.trim(),
            city = state.city.trim(),
        )
        _uiState.update { it.copy(isSubmitting = true, bannerError = null) }
        viewModelScope.launch {
            when (val result = createWorkerProfileUseCase(input)) {
                is WorkerResult.Success -> {
                    sessionStore.setWorkerHasProfile(true)
                    currentSessionUser()?.let { sessionUser ->
                        if (result.data.name.isNotBlank()) {
                            sessionManager.updateUser(sessionUser.copy(name = result.data.name))
                        }
                    }
                    draftStore.clear()
                    _uiState.update { it.copy(isSubmitting = false, aadhaarNumber = "") }
                    _events.send(WorkerOnboardingEvent.ShowMessage(UiText(R.string.worker_onboarding_submit_success)))
                    val event = if (result.data.verificationStatus == WorkerVerificationStatus.VERIFIED) {
                        WorkerOnboardingEvent.NavigateToHome
                    } else {
                        WorkerOnboardingEvent.NavigateToVerificationStatus
                    }
                    _events.send(event)
                }
                is WorkerResult.Failure -> handleSubmitFailure(result.error)
            }
        }
    }

    private suspend fun handlePhotoUploadFailure(error: WorkerError) {
        if (error.requiresAuthRedirect()) {
            _uiState.update { it.copy(isUploadingPhoto = false) }
            _events.send(WorkerOnboardingEvent.NavigateToAuth)
            return
        }
        val message = WorkerErrorMessages.fromError(error)
        val isPhotoFieldError = error is WorkerError.EmptyFile ||
            error is WorkerError.FileTooLarge ||
            error is WorkerError.InvalidFileType ||
            error is WorkerError.FileReadError
        _uiState.update {
            it.copy(
                isUploadingPhoto = false,
                fieldErrors = if (isPhotoFieldError) {
                    it.fieldErrors + (WorkerField.PROFILE_PICTURE to message)
                } else {
                    it.fieldErrors
                },
                bannerError = if (isPhotoFieldError) null else message,
            )
        }
    }

    private suspend fun handleSubmitFailure(error: WorkerError) {
        if (error is WorkerError.ProfileAlreadyExists) {
            sessionStore.setWorkerHasProfile(true)
            draftStore.clear()
            val destination = currentSessionUser()?.toDomainUser()?.let { resolveWorkerDestinationUseCase(it) }
            _uiState.update { it.copy(isSubmitting = false, aadhaarNumber = "") }
            _events.send(
                if (destination == WorkerRouteDestination.HOME) {
                    WorkerOnboardingEvent.NavigateToHome
                } else {
                    WorkerOnboardingEvent.NavigateToVerificationStatus
                },
            )
            return
        }
        if (error.requiresAuthRedirect()) {
            _uiState.update { it.copy(isSubmitting = false) }
            _events.send(WorkerOnboardingEvent.NavigateToAuth)
            return
        }
        if (error is WorkerError.Validation && error.fieldErrors.isNotEmpty()) {
            val mappedErrors = error.fieldErrors.keys.associateWith(::mapWorkerFieldErrorToUiText)
            val targetStep = mappedErrors.keys.minOfOrNull { stepForWorkerField(it).stepIndex }
                ?.let { WorkerOnboardingStep.entries[it] }
                ?: _uiState.value.currentStep
            updateAndPersist {
                it.copy(
                    currentStep = targetStep,
                    isSubmitting = false,
                    fieldErrors = it.fieldErrors + mappedErrors,
                    bannerError = WorkerErrorMessages.fromError(error),
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                isSubmitting = false,
                bannerError = WorkerErrorMessages.fromError(error),
            )
        }
    }

    private fun updateField(
        field: WorkerField,
        transform: (WorkerOnboardingUiState) -> WorkerOnboardingUiState,
    ) {
        if (_uiState.value.isBusy) return
        updateAndPersist { current ->
            transform(current).copy(
                fieldErrors = current.fieldErrors - field,
                bannerError = null,
            )
        }
    }

    private fun updateAddressField(
        field: WorkerField,
        transform: (WorkerOnboardingUiState) -> WorkerOnboardingUiState,
    ) {
        if (_uiState.value.isBusy) return
        updateAndPersist { current ->
            transform(current).copy(
                fieldErrors = current.fieldErrors - field - WorkerField.ADDRESS,
                bannerError = null,
            )
        }
    }

    private fun updateAndPersist(
        transform: (WorkerOnboardingUiState) -> WorkerOnboardingUiState,
    ) {
        _uiState.update { current ->
            transform(current).also { updated ->
                draftStore.save(updated, uploadedPhotoUri)
            }
        }
    }

    private fun currentSessionUser(): SessionUser? =
        when (val state = sessionManager.authState.value) {
            is AuthState.Authenticated -> state.user
            is AuthState.Blocked -> state.user
            AuthState.Guest, AuthState.Loading, AuthState.OtpPending -> null
        }

    private fun WorkerError.requiresAuthRedirect(): Boolean =
        this is WorkerError.SessionExpired ||
            this is WorkerError.Unauthorized ||
            this is WorkerError.AccountSuspended
}
