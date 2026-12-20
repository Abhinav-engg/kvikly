package com.abhinav.kvickly.feature.worker.presentation.status

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.network.ConnectivityObserver
import com.abhinav.kvickly.core.session.SessionStore
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.AuthRepository
import com.abhinav.kvickly.feature.auth.domain.usecase.LogoutUseCase
import com.abhinav.kvickly.feature.auth.presentation.ActionDebouncer
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.domain.models.WorkerError
import com.abhinav.kvickly.feature.worker.domain.models.WorkerResult
import com.abhinav.kvickly.feature.worker.domain.models.WorkerVerificationStatus
import com.abhinav.kvickly.feature.worker.domain.usecase.GetWorkerProfileUseCase
import com.abhinav.kvickly.feature.worker.presentation.WorkerErrorMessages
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
class WorkerVerificationStatusViewModel @Inject constructor(
    private val getWorkerProfileUseCase: GetWorkerProfileUseCase,
    private val authRepository: AuthRepository,
    private val logoutUseCase: LogoutUseCase,
    private val sessionStore: SessionStore,
    private val connectivityObserver: ConnectivityObserver,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        WorkerVerificationStatusUiState(isOffline = !connectivityObserver.isCurrentlyOnline()),
    )
    val uiState: StateFlow<WorkerVerificationStatusUiState> = _uiState.asStateFlow()

    private val _events = Channel<WorkerVerificationStatusEvent>(Channel.BUFFERED)
    val events: Flow<WorkerVerificationStatusEvent> = _events.receiveAsFlow()

    private val debouncer = ActionDebouncer()

    init {
        observeConnectivity()
        loadStatus(isManualRefresh = false)
    }

    fun onRefreshClick() {
        if (_uiState.value.isBusy || !debouncer.canTrigger()) return
        loadStatus(isManualRefresh = true)
    }

    fun onCompleteProfileClick() {
        if (_uiState.value.isBusy || !debouncer.canTrigger()) return
        viewModelScope.launch {
            _events.send(WorkerVerificationStatusEvent.NavigateToOnboarding)
        }
    }

    fun onContinueToHomeClick() {
        val state = _uiState.value
        if (state.isBusy || state.status != WorkerVerificationStatus.VERIFIED || !debouncer.canTrigger()) return
        viewModelScope.launch {
            _events.send(WorkerVerificationStatusEvent.NavigateToHome)
        }
    }

    fun onContactSupportClick() {
        if (_uiState.value.isBusy || !debouncer.canTrigger()) return
        _uiState.update { it.copy(feedbackMessage = null) }
        viewModelScope.launch {
            _events.send(WorkerVerificationStatusEvent.OpenSupportEmail)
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

    fun onLogoutClick() {
        if (_uiState.value.isBusy || !debouncer.canTrigger()) return
        _uiState.update { it.copy(isLoggingOut = true, feedbackMessage = null) }
        viewModelScope.launch {
            logoutUseCase()
            _uiState.update { it.copy(isLoggingOut = false) }
            _events.send(WorkerVerificationStatusEvent.NavigateToAuth)
        }
    }

    private fun observeConnectivity() {
        viewModelScope.launch {
            connectivityObserver.isOnline.collect { online ->
                _uiState.update { it.copy(isOffline = !online) }
            }
        }
    }

    private fun loadStatus(isManualRefresh: Boolean) {
        _uiState.update {
            it.copy(
                isLoading = !isManualRefresh,
                isRefreshing = isManualRefresh,
                feedbackMessage = null,
                isErrorFeedback = false,
            )
        }
        viewModelScope.launch {
            if (isManualRefresh) {
                authRepository.refreshSession()
            }
            when (val result = getWorkerProfileUseCase()) {
                is WorkerResult.Success -> {
                    sessionStore.setWorkerHasProfile(true)
                    val profile = result.data
                    _uiState.update {
                        it.copy(
                            status = profile.verificationStatus,
                            profile = profile,
                            isLoading = false,
                            isRefreshing = false,
                            feedbackMessage = if (isManualRefresh &&
                                profile.verificationStatus == WorkerVerificationStatus.PENDING
                            ) {
                                UiText(R.string.worker_status_still_pending)
                            } else {
                                null
                            },
                            isErrorFeedback = false,
                        )
                    }
                    if (isManualRefresh && profile.verificationStatus == WorkerVerificationStatus.VERIFIED) {
                        _events.send(WorkerVerificationStatusEvent.NavigateToHome)
                    }
                }
                is WorkerResult.Failure -> handleFailure(result.error)
            }
        }
    }

    private suspend fun handleFailure(error: WorkerError) {
        when (error) {
            is WorkerError.ProfileNotFound -> {
                sessionStore.setWorkerHasProfile(false)
                _uiState.update {
                    it.copy(
                        status = WorkerVerificationStatus.NOT_STARTED,
                        profile = null,
                        isLoading = false,
                        isRefreshing = false,
                        feedbackMessage = null,
                    )
                }
            }
            is WorkerError.SessionExpired,
            is WorkerError.Unauthorized,
            is WorkerError.AccountSuspended,
            -> {
                logoutUseCase()
                _uiState.update { it.copy(isLoading = false, isRefreshing = false) }
                _events.send(WorkerVerificationStatusEvent.NavigateToAuth)
            }
            else -> _uiState.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    feedbackMessage = WorkerErrorMessages.fromError(error),
                    isErrorFeedback = true,
                )
            }
        }
    }
}
