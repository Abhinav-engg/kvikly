package com.abhinav.kvickly.feature.auth.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhinav.kvickly.core.session.AuthGate
import com.abhinav.kvickly.core.session.AuthState
import com.abhinav.kvickly.core.session.SessionManager
import com.abhinav.kvickly.core.session.SessionUserRole
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.AuthRepository
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class RoleSelectionViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val authGate: AuthGate,
    private val sessionManager: SessionManager,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val initialRole = savedStateHandle.get<String>(AuthConstants.KEY_SAVED_ROLE)
        ?.let { raw -> UserRole.entries.firstOrNull { it.name == raw } }

    private val _uiState = MutableStateFlow(RoleSelectionUiState(selectedRole = initialRole))
    val uiState: StateFlow<RoleSelectionUiState> = _uiState.asStateFlow()

    private val _events = Channel<RoleSelectionEvent>(Channel.BUFFERED)
    val events: Flow<RoleSelectionEvent> = _events.receiveAsFlow()

    private val debouncer = ActionDebouncer()

    fun setPostLogin(isPostLogin: Boolean) {
        _uiState.update { it.copy(isPostLogin = isPostLogin) }
    }

    fun setFromGuestProfile(fromGuestProfile: Boolean) {
        _uiState.update { it.copy(fromGuestProfile = fromGuestProfile) }
    }

    fun onRoleSelected(role: UserRole) {
        if (_uiState.value.isSubmitting || _uiState.value.isSkipping) return
        savedStateHandle[AuthConstants.KEY_SAVED_ROLE] = role.name
        _uiState.update { it.copy(selectedRole = role) }
    }

    fun onContinueClick() {
        val state = _uiState.value
        val role = state.selectedRole ?: return
        if (state.isSubmitting || state.isSkipping || !debouncer.canTrigger()) return
        if (!state.isPostLogin) {
            viewModelScope.launch {
                _events.send(RoleSelectionEvent.NavigateToPhone(role))
            }
            return
        }
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val currentAuth = sessionManager.authState.value
            if (currentAuth is AuthState.Authenticated) {
                val sessionRole = when (role) {
                    UserRole.CUSTOMER -> SessionUserRole.CUSTOMER
                    UserRole.WORKER -> SessionUserRole.WORKER
                    UserRole.ADMIN -> SessionUserRole.ADMIN
                }
                sessionManager.updateUser(currentAuth.user.copy(role = sessionRole))
            }
            _uiState.update { it.copy(isSubmitting = false) }
            _events.send(RoleSelectionEvent.NavigateToPostLoginNext)
        }
    }

    fun onSkipClick() {
        val state = _uiState.value
        if (state.isPostLogin ||
            state.fromGuestProfile ||
            state.isSubmitting ||
            state.isSkipping ||
            !debouncer.canTrigger()
        ) {
            return
        }
        _uiState.update { it.copy(isSkipping = true) }
        viewModelScope.launch {
            authGate.cancel()
            withContext(NonCancellable) {
                authRepository.markLoginSkipped()
            }
            authRepository.enterGuestMode()
            _uiState.update { it.copy(isSkipping = false) }
            _events.send(RoleSelectionEvent.NavigateToGuestHome)
        }
    }
}
