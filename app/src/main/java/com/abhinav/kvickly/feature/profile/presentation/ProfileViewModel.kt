package com.abhinav.kvickly.feature.profile.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.formatDisplayPhoneNumber
import com.abhinav.kvickly.core.session.AuthState
import com.abhinav.kvickly.core.session.SessionManager
import com.abhinav.kvickly.core.session.SessionUser
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.data.toDomainRole
import com.abhinav.kvickly.feature.auth.data.toDomainStatus
import com.abhinav.kvickly.feature.auth.domain.usecase.LogoutUseCase
import com.abhinav.kvickly.feature.auth.presentation.ActionDebouncer
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.auth.presentation.roleLabel
import com.abhinav.kvickly.feature.auth.presentation.statusLabel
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
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val logoutUseCase: LogoutUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val showLogoutDialogFlow = savedStateHandle.getStateFlow(
        key = ProfileConstants.KEY_SHOW_LOGOUT_DIALOG,
        initialValue = false,
    )
    private val isLoggingOutFlow = MutableStateFlow(false)
    private val debouncer = ActionDebouncer()

    private val _events = Channel<ProfileEvent>(Channel.BUFFERED)
    val events: Flow<ProfileEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<ProfileUiState> = combine(
        sessionManager.authState,
        showLogoutDialogFlow,
        isLoggingOutFlow,
        ::buildUiState,
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(ProfileConstants.STATE_STOP_TIMEOUT_MILLIS),
        initialValue = buildUiState(
            authState = sessionManager.authState.value,
            showLogoutDialog = showLogoutDialogFlow.value,
            isLoggingOut = isLoggingOutFlow.value,
        ),
    )

    fun onLoginClick() {
        if (isLoggingOutFlow.value || !debouncer.canTrigger()) return
        viewModelScope.launch {
            _events.send(ProfileEvent.NavigateToLogin)
        }
    }

    fun onLogoutClick() {
        if (isLoggingOutFlow.value || !debouncer.canTrigger()) return
        savedStateHandle[ProfileConstants.KEY_SHOW_LOGOUT_DIALOG] = true
    }

    fun onDismissLogoutDialog() {
        if (isLoggingOutFlow.value) return
        savedStateHandle[ProfileConstants.KEY_SHOW_LOGOUT_DIALOG] = false
    }

    fun onConfirmLogout() {
        if (isLoggingOutFlow.value || !debouncer.canTrigger()) return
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

    private fun buildUiState(
        authState: AuthState,
        showLogoutDialog: Boolean,
        isLoggingOut: Boolean,
    ): ProfileUiState =
        ProfileUiState(
            content = mapAuthStateToContent(authState),
            showLogoutDialog = showLogoutDialog && !isLoggingOut,
            isLoggingOut = isLoggingOut,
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
        )
    }
}
