package com.abhinav.kvickly.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.network.ConnectivityObserver
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.AuthRepository
import com.abhinav.kvickly.feature.auth.domain.models.AccountBlockReason
import com.abhinav.kvickly.feature.auth.domain.models.AuthError
import com.abhinav.kvickly.feature.auth.domain.models.AuthResult
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import com.abhinav.kvickly.feature.auth.domain.models.UserStatus
import com.abhinav.kvickly.feature.auth.domain.usecase.LogoutUseCase
import com.abhinav.kvickly.feature.worker.domain.usecase.ResolveWorkerDestinationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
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
class AccountStatusViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase,
    private val authRepository: AuthRepository,
    private val resolveWorkerDestinationUseCase: ResolveWorkerDestinationUseCase,
    private val connectivityObserver: ConnectivityObserver,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        AccountStatusUiState(isOffline = !connectivityObserver.isCurrentlyOnline()),
    )
    val uiState: StateFlow<AccountStatusUiState> = _uiState.asStateFlow()

    private val _events = Channel<AccountStatusEvent>(Channel.BUFFERED)
    val events: Flow<AccountStatusEvent> = _events.receiveAsFlow()

    private val debouncer = ActionDebouncer()

    init {
        viewModelScope.launch {
            connectivityObserver.isOnline.collect { online ->
                _uiState.update { it.copy(isOffline = !online) }
            }
        }
    }

    fun initialize(reason: AccountBlockReason) {
        _uiState.update { it.copy(reason = reason) }
    }

    fun onCheckStatusClick() {
        val state = _uiState.value
        if (state.reason != AccountBlockReason.PENDING_VERIFICATION || state.isBusy || !debouncer.canTrigger()) {
            return
        }
        _uiState.update { it.copy(isCheckingStatus = true, feedbackMessage = null) }
        viewModelScope.launch {
            when (val result = authRepository.refreshSession()) {
                is AuthResult.Success -> {
                    val user = result.data.user
                    val destination = if (user.role == UserRole.WORKER && user.status != UserStatus.SUSPENDED) {
                        val workerDestination = resolveWorkerDestinationUseCase(user)
                        PostLoginRouter.routeForWorker(user, workerDestination)
                    } else {
                        PostLoginRouter.route(user)
                    }
                    when (destination) {
                        is PostLoginDestination.WorkerPending -> _uiState.update {
                            it.copy(
                                isCheckingStatus = false,
                                feedbackMessage = UiText(R.string.account_pending_still_reviewing),
                                isErrorFeedback = false,
                            )
                        }
                        is PostLoginDestination.Blocked -> _uiState.update {
                            it.copy(
                                reason = AccountBlockReason.SUSPENDED,
                                isCheckingStatus = false,
                                feedbackMessage = null,
                            )
                        }
                        else -> {
                            _uiState.update { it.copy(isCheckingStatus = false) }
                            _events.send(AccountStatusEvent.NavigateAfterStatusRefresh(destination))
                        }
                    }
                }
                is AuthResult.Failure -> handleStatusRefreshError(result.error)
            }
        }
    }

    fun onLogoutClick() {
        if (_uiState.value.isBusy || !debouncer.canTrigger()) return
        _uiState.update { it.copy(isLoggingOut = true, feedbackMessage = null) }
        viewModelScope.launch {
            logoutUseCase()
            _uiState.update { it.copy(isLoggingOut = false) }
            _events.send(AccountStatusEvent.NavigateToAuth)
        }
    }

    fun onContactSupportClick() {
        if (_uiState.value.isBusy || !debouncer.canTrigger()) return
        _uiState.update { it.copy(feedbackMessage = null) }
        viewModelScope.launch {
            _events.send(AccountStatusEvent.OpenSupportEmail)
        }
    }

    fun onSupportUnavailable() {
        _uiState.update {
            it.copy(
                feedbackMessage = UiText(R.string.support_email_unavailable, AuthConstants.SUPPORT_EMAIL),
                isErrorFeedback = false,
            )
        }
    }

    private suspend fun handleStatusRefreshError(error: AuthError) {
        when (error) {
            is AuthError.AccountSuspended -> _uiState.update {
                it.copy(
                    reason = AccountBlockReason.SUSPENDED,
                    isCheckingStatus = false,
                    feedbackMessage = null,
                )
            }
            is AuthError.SessionExpired, is AuthError.Unauthorized -> {
                logoutUseCase()
                _uiState.update { it.copy(isCheckingStatus = false) }
                _events.send(AccountStatusEvent.NavigateToAuth)
            }
            else -> _uiState.update {
                it.copy(
                    isCheckingStatus = false,
                    feedbackMessage = AuthErrorMessages.fromError(error),
                    isErrorFeedback = true,
                )
            }
        }
    }
}
