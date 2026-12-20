package com.abhinav.kvickly.feature.profile.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.formatDisplayPhoneNumber
import com.abhinav.kvickly.core.network.ConnectivityObserver
import com.abhinav.kvickly.core.session.AuthState
import com.abhinav.kvickly.core.session.SessionManager
import com.abhinav.kvickly.core.session.SessionUser
import com.abhinav.kvickly.core.session.SessionUserRole
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.data.toDomainRole
import com.abhinav.kvickly.feature.auth.data.toDomainStatus
import com.abhinav.kvickly.feature.auth.domain.usecase.LogoutUseCase
import com.abhinav.kvickly.feature.auth.presentation.ActionDebouncer
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.auth.presentation.roleLabel
import com.abhinav.kvickly.feature.auth.presentation.statusLabel
import com.abhinav.kvickly.feature.worker.WorkerConstants
import com.abhinav.kvickly.feature.worker.domain.models.UpdateWorkerProfileInput
import com.abhinav.kvickly.feature.worker.domain.models.WorkerError
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.domain.models.WorkerResult
import com.abhinav.kvickly.feature.worker.domain.usecase.GetWorkerProfileUseCase
import com.abhinav.kvickly.feature.worker.domain.usecase.UpdateUserNameUseCase
import com.abhinav.kvickly.feature.worker.domain.usecase.UpdateWorkerProfileUseCase
import com.abhinav.kvickly.feature.worker.domain.validation.validateAlternateMobile
import com.abhinav.kvickly.feature.worker.domain.validation.validateBio
import com.abhinav.kvickly.feature.worker.domain.validation.validateEmail
import com.abhinav.kvickly.feature.worker.domain.validation.validateProfileName
import com.abhinav.kvickly.feature.worker.domain.validation.validateServiceArea
import com.abhinav.kvickly.feature.worker.presentation.WorkerErrorMessages
import com.abhinav.kvickly.feature.worker.presentation.onboarding.mapWorkerFieldErrorToUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val logoutUseCase: LogoutUseCase,
    private val updateUserNameUseCase: UpdateUserNameUseCase,
    private val getWorkerProfileUseCase: GetWorkerProfileUseCase,
    private val updateWorkerProfileUseCase: UpdateWorkerProfileUseCase,
    private val connectivityObserver: ConnectivityObserver,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val showLogoutDialogFlow = savedStateHandle.getStateFlow(
        key = ProfileConstants.KEY_SHOW_LOGOUT_DIALOG,
        initialValue = false,
    )
    private val isLoggingOutFlow = MutableStateFlow(false)
    private val isOfflineFlow = MutableStateFlow(!connectivityObserver.isCurrentlyOnline())
    private val nameEditFlow = MutableStateFlow(
        NameEditState(
            value = savedStateHandle.get<String>(ProfileConstants.KEY_NAME_DRAFT).orEmpty(),
            isEditing = savedStateHandle.get<Boolean>(ProfileConstants.KEY_NAME_EDITING) == true,
        ),
    )
    private val workerEditFlow = MutableStateFlow(
        WorkerProfileEditState(
            bio = savedStateHandle.get<String>(ProfileConstants.KEY_WORKER_BIO_DRAFT).orEmpty(),
            serviceArea = savedStateHandle.get<String>(ProfileConstants.KEY_WORKER_SERVICE_AREA_DRAFT).orEmpty(),
            alternateMobileNumber = savedStateHandle.get<String>(ProfileConstants.KEY_WORKER_ALT_MOBILE_DRAFT).orEmpty(),
            emailId = savedStateHandle.get<String>(ProfileConstants.KEY_WORKER_EMAIL_DRAFT).orEmpty(),
            isEditing = savedStateHandle.get<Boolean>(ProfileConstants.KEY_WORKER_EDITING) == true,
        ),
    )
    private val debouncer = ActionDebouncer()
    private var hasAttemptedWorkerLoad = false

    private val _events = Channel<ProfileEvent>(Channel.BUFFERED)
    val events: Flow<ProfileEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<ProfileUiState> = combine(
        sessionManager.authState,
        showLogoutDialogFlow,
        isLoggingOutFlow,
        isOfflineFlow,
        combine(nameEditFlow, workerEditFlow, ::Pair),
    ) { authState, showLogoutDialog, isLoggingOut, isOffline, edits ->
        buildUiState(
            authState = authState,
            showLogoutDialog = showLogoutDialog,
            isLoggingOut = isLoggingOut,
            isOffline = isOffline,
            nameEdit = edits.first,
            workerEdit = edits.second,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(ProfileConstants.STATE_STOP_TIMEOUT_MILLIS),
        initialValue = buildUiState(
            authState = sessionManager.authState.value,
            showLogoutDialog = showLogoutDialogFlow.value,
            isLoggingOut = isLoggingOutFlow.value,
            isOffline = isOfflineFlow.value,
            nameEdit = nameEditFlow.value,
            workerEdit = workerEditFlow.value,
        ),
    )

    init {
        viewModelScope.launch {
            connectivityObserver.isOnline.collect { online ->
                isOfflineFlow.value = !online
            }
        }
        viewModelScope.launch {
            sessionManager.authState.collect { authState ->
                val user = sessionUserFor(authState)
                if (user?.role == SessionUserRole.WORKER && !hasAttemptedWorkerLoad) {
                    hasAttemptedWorkerLoad = true
                    loadWorkerProfile()
                }
                if (user == null) {
                    hasAttemptedWorkerLoad = false
                }
            }
        }
    }

    fun onLoginClick() {
        if (uiState.value.isBusy || !debouncer.canTrigger()) return
        viewModelScope.launch {
            _events.send(ProfileEvent.NavigateToLogin)
        }
    }

    fun onLanguageClick() {
        if (uiState.value.isBusy || !debouncer.canTrigger()) return
        viewModelScope.launch {
            _events.send(ProfileEvent.NavigateToLanguageSelection)
        }
    }

    fun onLogoutClick() {
        if (uiState.value.isBusy || !debouncer.canTrigger()) return
        savedStateHandle[ProfileConstants.KEY_SHOW_LOGOUT_DIALOG] = true
    }

    fun onDismissLogoutDialog() {
        if (isLoggingOutFlow.value) return
        savedStateHandle[ProfileConstants.KEY_SHOW_LOGOUT_DIALOG] = false
    }

    fun onConfirmLogout() {
        if (uiState.value.isBusy || !debouncer.canTrigger()) return
        savedStateHandle[ProfileConstants.KEY_SHOW_LOGOUT_DIALOG] = false
        isLoggingOutFlow.value = true
        viewModelScope.launch {
            try {
                logoutUseCase()
                _events.send(ProfileEvent.NavigateAfterLogout)
            } finally {
                isLoggingOutFlow.value = false
            }
        }
    }

    fun onStartNameEdit() {
        if (uiState.value.isBusy || !debouncer.canTrigger()) return
        val currentName = currentSessionUser()?.name.orEmpty()
        savedStateHandle[ProfileConstants.KEY_NAME_EDITING] = true
        savedStateHandle[ProfileConstants.KEY_NAME_DRAFT] = currentName
        nameEditFlow.value = NameEditState(value = currentName, isEditing = true)
    }

    fun onNameInputChanged(value: String) {
        if (nameEditFlow.value.isSaving) return
        savedStateHandle[ProfileConstants.KEY_NAME_DRAFT] = value
        nameEditFlow.update { it.copy(value = value, error = null) }
    }

    fun onNameFocusLost() {
        val current = nameEditFlow.value
        if (!current.isEditing) return
        nameEditFlow.update { it.copy(error = validateProfileName(current.value)) }
    }

    fun onCancelNameEdit() {
        if (nameEditFlow.value.isSaving) return
        savedStateHandle[ProfileConstants.KEY_NAME_EDITING] = false
        savedStateHandle.remove<String>(ProfileConstants.KEY_NAME_DRAFT)
        nameEditFlow.value = NameEditState()
    }

    fun onSaveNameClick() {
        val current = nameEditFlow.value
        if (uiState.value.isBusy || !debouncer.canTrigger()) return
        val validationError = validateProfileName(current.value)
        if (validationError != null) {
            nameEditFlow.update { it.copy(error = validationError) }
            return
        }
        val user = currentSessionUser() ?: return
        val trimmedName = current.value.trim()
        val previousName = user.name
        nameEditFlow.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            sessionManager.updateUser(user.copy(name = trimmedName))
            when (val result = updateUserNameUseCase(trimmedName)) {
                is WorkerResult.Success -> {
                    sessionManager.updateUser(user.copy(name = result.data))
                    savedStateHandle[ProfileConstants.KEY_NAME_EDITING] = false
                    savedStateHandle.remove<String>(ProfileConstants.KEY_NAME_DRAFT)
                    nameEditFlow.value = NameEditState()
                    _events.send(ProfileEvent.ShowMessage(UiText(R.string.profile_name_updated)))
                }
                is WorkerResult.Failure -> {
                    sessionManager.updateUser(user.copy(name = previousName))
                    if (result.error.requiresAuthRedirect()) {
                        nameEditFlow.update { it.copy(isSaving = false) }
                        _events.send(ProfileEvent.NavigateToAuth)
                        return@launch
                    }
                    val message = WorkerErrorMessages.fromError(result.error)
                    val fieldError = if (result.error is WorkerError.Validation) {
                        UiText(R.string.worker_validation_profile_name_invalid)
                    } else {
                        null
                    }
                    nameEditFlow.update { it.copy(isSaving = false, error = fieldError) }
                    _events.send(ProfileEvent.ShowMessage(message, isError = true))
                }
            }
        }
    }

    fun onRetryLoadWorkerProfile() {
        if (workerEditFlow.value.isLoading || !debouncer.canTrigger()) return
        loadWorkerProfile()
    }

    fun onStartWorkerEdit() {
        val current = workerEditFlow.value
        val profile = current.profile ?: return
        if (uiState.value.isBusy || !debouncer.canTrigger()) return
        val bio = profile.bio.orEmpty()
        val serviceArea = profile.serviceArea.orEmpty()
        val altMobile = profile.alternateMobileNumber.orEmpty()
        val email = profile.emailId.orEmpty()
        saveWorkerDrafts(isEditing = true, bio = bio, serviceArea = serviceArea, altMobile = altMobile, email = email)
        workerEditFlow.value = current.copy(
            bio = bio,
            serviceArea = serviceArea,
            alternateMobileNumber = altMobile,
            emailId = email,
            fieldErrors = emptyMap(),
            isEditing = true,
        )
    }

    fun onBioChanged(value: String) = updateWorkerDraft(WorkerField.BIO) {
        savedStateHandle[ProfileConstants.KEY_WORKER_BIO_DRAFT] = value
        it.copy(bio = value)
    }

    fun onServiceAreaChanged(value: String) = updateWorkerDraft(WorkerField.SERVICE_AREA) {
        savedStateHandle[ProfileConstants.KEY_WORKER_SERVICE_AREA_DRAFT] = value
        it.copy(serviceArea = value)
    }

    fun onAlternateMobileChanged(value: String) {
        val digits = value.filter(Char::isDigit).take(WorkerConstants.MOBILE_LENGTH)
        updateWorkerDraft(WorkerField.ALTERNATE_MOBILE) {
            savedStateHandle[ProfileConstants.KEY_WORKER_ALT_MOBILE_DRAFT] = digits
            it.copy(alternateMobileNumber = digits)
        }
    }

    fun onEmailChanged(value: String) = updateWorkerDraft(WorkerField.EMAIL) {
        savedStateHandle[ProfileConstants.KEY_WORKER_EMAIL_DRAFT] = value
        it.copy(emailId = value)
    }

    fun onWorkerFieldFocusLost(field: WorkerField) {
        val current = workerEditFlow.value
        if (!current.isEditing) return
        val error = validateWorkerField(field, current)
        workerEditFlow.update { state ->
            state.copy(
                fieldErrors = if (error != null) state.fieldErrors + (field to error) else state.fieldErrors - field,
            )
        }
    }

    fun onCancelWorkerEdit() {
        if (workerEditFlow.value.isSaving) return
        clearWorkerDrafts()
        workerEditFlow.update { state ->
            state.copy(
                bio = state.profile?.bio.orEmpty(),
                serviceArea = state.profile?.serviceArea.orEmpty(),
                alternateMobileNumber = state.profile?.alternateMobileNumber.orEmpty(),
                emailId = state.profile?.emailId.orEmpty(),
                fieldErrors = emptyMap(),
                isEditing = false,
            )
        }
    }

    fun onSaveWorkerProfileClick() {
        val current = workerEditFlow.value
        if (uiState.value.isBusy || !current.isEditing || !debouncer.canTrigger()) return
        val validationErrors = validateEditableWorkerFields(current)
        if (validationErrors.isNotEmpty()) {
            workerEditFlow.update { it.copy(fieldErrors = validationErrors) }
            return
        }
        val input = UpdateWorkerProfileInput(
            alternateMobileNumber = current.alternateMobileNumber.trim().takeIf { it.isNotEmpty() },
            emailId = current.emailId.trim().takeIf { it.isNotEmpty() },
            bio = current.bio.trim().takeIf { it.isNotEmpty() },
            serviceArea = current.serviceArea.trim().takeIf { it.isNotEmpty() },
        )
        workerEditFlow.update { it.copy(isSaving = true, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            when (val result = updateWorkerProfileUseCase(input)) {
                is WorkerResult.Success -> {
                    val profile = result.data
                    clearWorkerDrafts()
                    workerEditFlow.value = WorkerProfileEditState(
                        profile = profile,
                        bio = profile.bio.orEmpty(),
                        serviceArea = profile.serviceArea.orEmpty(),
                        alternateMobileNumber = profile.alternateMobileNumber.orEmpty(),
                        emailId = profile.emailId.orEmpty(),
                    )
                    _events.send(ProfileEvent.ShowMessage(UiText(R.string.profile_worker_updated)))
                }
                is WorkerResult.Failure -> handleWorkerSaveFailure(result.error)
            }
        }
    }

    private fun loadWorkerProfile() {
        workerEditFlow.update { it.copy(isLoading = true, loadError = null) }
        viewModelScope.launch {
            when (val result = getWorkerProfileUseCase()) {
                is WorkerResult.Success -> {
                    val profile = result.data
                    workerEditFlow.update { current ->
                        current.copy(
                            profile = profile,
                            bio = if (current.isEditing) current.bio else profile.bio.orEmpty(),
                            serviceArea = if (current.isEditing) current.serviceArea else profile.serviceArea.orEmpty(),
                            alternateMobileNumber = if (current.isEditing) {
                                current.alternateMobileNumber
                            } else {
                                profile.alternateMobileNumber.orEmpty()
                            },
                            emailId = if (current.isEditing) current.emailId else profile.emailId.orEmpty(),
                            isLoading = false,
                            loadError = null,
                        )
                    }
                }
                is WorkerResult.Failure -> {
                    if (result.error.requiresAuthRedirect()) {
                        workerEditFlow.update { it.copy(isLoading = false) }
                        _events.send(ProfileEvent.NavigateToAuth)
                        return@launch
                    }
                    workerEditFlow.update {
                        it.copy(
                            isLoading = false,
                            loadError = WorkerErrorMessages.fromError(result.error),
                        )
                    }
                }
            }
        }
    }

    private suspend fun handleWorkerSaveFailure(error: WorkerError) {
        if (error.requiresAuthRedirect()) {
            workerEditFlow.update { it.copy(isSaving = false) }
            _events.send(ProfileEvent.NavigateToAuth)
            return
        }
        val mappedFieldErrors = if (error is WorkerError.Validation && error.fieldErrors.isNotEmpty()) {
            error.fieldErrors.keys.associateWith(::mapWorkerFieldErrorToUiText)
        } else {
            emptyMap()
        }
        workerEditFlow.update {
            it.copy(
                isSaving = false,
                fieldErrors = it.fieldErrors + mappedFieldErrors,
            )
        }
        _events.send(ProfileEvent.ShowMessage(WorkerErrorMessages.fromError(error), isError = true))
    }

    private fun updateWorkerDraft(
        field: WorkerField,
        transform: (WorkerProfileEditState) -> WorkerProfileEditState,
    ) {
        if (workerEditFlow.value.isSaving) return
        workerEditFlow.update { current ->
            transform(current).copy(fieldErrors = current.fieldErrors - field)
        }
    }

    private fun validateWorkerField(
        field: WorkerField,
        state: WorkerProfileEditState,
    ): UiText? =
        when (field) {
            WorkerField.BIO -> validateBio(state.bio)
            WorkerField.SERVICE_AREA -> validateServiceArea(state.serviceArea)
            WorkerField.ALTERNATE_MOBILE ->
                validateAlternateMobile(state.alternateMobileNumber, currentSessionUser()?.phone)
            WorkerField.EMAIL -> validateEmail(state.emailId)
            else -> null
        }

    private fun validateEditableWorkerFields(
        state: WorkerProfileEditState,
    ): Map<WorkerField, UiText> =
        listOf(
            WorkerField.BIO,
            WorkerField.SERVICE_AREA,
            WorkerField.ALTERNATE_MOBILE,
            WorkerField.EMAIL,
        ).mapNotNull { field ->
            validateWorkerField(field, state)?.let { field to it }
        }.toMap()

    private fun saveWorkerDrafts(
        isEditing: Boolean,
        bio: String,
        serviceArea: String,
        altMobile: String,
        email: String,
    ) {
        savedStateHandle[ProfileConstants.KEY_WORKER_EDITING] = isEditing
        savedStateHandle[ProfileConstants.KEY_WORKER_BIO_DRAFT] = bio
        savedStateHandle[ProfileConstants.KEY_WORKER_SERVICE_AREA_DRAFT] = serviceArea
        savedStateHandle[ProfileConstants.KEY_WORKER_ALT_MOBILE_DRAFT] = altMobile
        savedStateHandle[ProfileConstants.KEY_WORKER_EMAIL_DRAFT] = email
    }

    private fun clearWorkerDrafts() {
        savedStateHandle[ProfileConstants.KEY_WORKER_EDITING] = false
        listOf(
            ProfileConstants.KEY_WORKER_BIO_DRAFT,
            ProfileConstants.KEY_WORKER_SERVICE_AREA_DRAFT,
            ProfileConstants.KEY_WORKER_ALT_MOBILE_DRAFT,
            ProfileConstants.KEY_WORKER_EMAIL_DRAFT,
        ).forEach { key -> savedStateHandle.remove<String>(key) }
    }

    private fun buildUiState(
        authState: AuthState,
        showLogoutDialog: Boolean,
        isLoggingOut: Boolean,
        isOffline: Boolean,
        nameEdit: NameEditState,
        workerEdit: WorkerProfileEditState,
    ): ProfileUiState =
        ProfileUiState(
            content = mapAuthStateToContent(authState),
            showLogoutDialog = showLogoutDialog && !isLoggingOut,
            isLoggingOut = isLoggingOut,
            isOffline = isOffline,
            nameEdit = nameEdit,
            workerEdit = workerEdit,
        )

    private fun mapAuthStateToContent(authState: AuthState): ProfileContentState =
        when (authState) {
            is AuthState.Authenticated -> mapUserToLoggedIn(authState.user)
            is AuthState.Blocked -> authState.user?.let(::mapUserToLoggedIn) ?: ProfileContentState.Guest
            AuthState.Guest, AuthState.OtpPending -> ProfileContentState.Guest
            AuthState.Loading -> ProfileContentState.Loading
        }

    private fun mapUserToLoggedIn(user: SessionUser): ProfileContentState.LoggedIn {
        val displayDigits = formatDisplayPhoneNumber(
            raw = user.phone,
            countryCode = AuthConstants.DEFAULT_COUNTRY_CODE,
            maxLength = AuthConstants.PHONE_NUMBER_LENGTH,
        ).ifBlank { user.phone }
        return ProfileContentState.LoggedIn(
            role = roleLabel(user.role.toDomainRole()),
            phone = UiText(R.string.profile_phone_value, AuthConstants.DEFAULT_COUNTRY_CODE, displayDigits),
            status = statusLabel(user.status.toDomainStatus()),
            name = user.name,
            isWorker = user.role == SessionUserRole.WORKER,
        )
    }

    private fun currentSessionUser(): SessionUser? = sessionUserFor(sessionManager.authState.value)

    private fun sessionUserFor(authState: AuthState): SessionUser? =
        when (authState) {
            is AuthState.Authenticated -> authState.user
            is AuthState.Blocked -> authState.user
            AuthState.Guest, AuthState.Loading, AuthState.OtpPending -> null
        }

    private fun WorkerError.requiresAuthRedirect(): Boolean =
        this is WorkerError.SessionExpired ||
            this is WorkerError.Unauthorized ||
            this is WorkerError.AccountSuspended
}
