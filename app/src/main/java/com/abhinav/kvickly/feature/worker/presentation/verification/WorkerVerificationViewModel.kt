package com.abhinav.kvickly.feature.worker.presentation.verification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.network.ConnectivityObserver
import com.abhinav.kvickly.core.session.PendingVerificationSession
import com.abhinav.kvickly.core.session.SessionStore
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.usecase.LogoutUseCase
import com.abhinav.kvickly.feature.auth.presentation.ActionDebouncer
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.WorkerConstants
import com.abhinav.kvickly.feature.worker.domain.models.CompleteVerificationInput
import com.abhinav.kvickly.feature.worker.domain.models.VerificationAttempt
import com.abhinav.kvickly.feature.worker.domain.models.VerificationAttemptStatus
import com.abhinav.kvickly.feature.worker.domain.models.VerificationCallbackPayload
import com.abhinav.kvickly.feature.worker.domain.models.WorkerError
import com.abhinav.kvickly.feature.worker.domain.models.WorkerResult
import com.abhinav.kvickly.feature.worker.domain.usecase.CompleteVerificationUseCase
import com.abhinav.kvickly.feature.worker.domain.usecase.GetLatestVerificationUseCase
import com.abhinav.kvickly.feature.worker.domain.usecase.InitiateDigiLockerVerificationUseCase
import com.abhinav.kvickly.feature.worker.presentation.WorkerErrorMessages
import com.abhinav.kvickly.feature.worker.verification.VerificationCallbackBus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class WorkerVerificationViewModel @Inject constructor(
    private val initiateVerificationUseCase: InitiateDigiLockerVerificationUseCase,
    private val completeVerificationUseCase: CompleteVerificationUseCase,
    private val getLatestVerificationUseCase: GetLatestVerificationUseCase,
    private val verificationCallbackBus: VerificationCallbackBus,
    private val sessionStore: SessionStore,
    private val logoutUseCase: LogoutUseCase,
    private val connectivityObserver: ConnectivityObserver,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        WorkerVerificationUiState(isOffline = !connectivityObserver.isCurrentlyOnline()),
    )
    val uiState: StateFlow<WorkerVerificationUiState> = _uiState.asStateFlow()

    private val _events = Channel<WorkerVerificationEvent>(Channel.BUFFERED)
    val events: Flow<WorkerVerificationEvent> = _events.receiveAsFlow()

    private val debouncer = ActionDebouncer()

    init {
        observeConnectivity()
        observeCallback()
        if (verificationCallbackBus.pendingCallback.value == null) {
            loadLatestStatus(isManualRefresh = false)
        }
    }

    fun onStartVerificationClick() {
        if (_uiState.value.isBusy || !debouncer.canTrigger()) return
        _uiState.update {
            it.copy(
                step = WorkerVerificationStep.CONSENT,
                consentAccepted = false,
                feedbackMessage = null,
                failureReason = null,
            )
        }
    }

    fun onConsentChanged(accepted: Boolean) {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(consentAccepted = accepted, feedbackMessage = null) }
    }

    fun onBackFromConsentClick() {
        if (_uiState.value.isBusy || !debouncer.canTrigger()) return
        _uiState.update { it.copy(step = WorkerVerificationStep.INTRO, feedbackMessage = null) }
    }

    fun onContinueToDigiLockerClick() {
        val state = _uiState.value
        if (state.isBusy || !state.consentAccepted || !debouncer.canTrigger()) return
        initiateVerification()
    }

    fun onRetryClick() {
        if (_uiState.value.isBusy || !debouncer.canTrigger()) return
        _uiState.update {
            it.copy(
                step = WorkerVerificationStep.CONSENT,
                consentAccepted = false,
                failureReason = null,
                feedbackMessage = null,
            )
        }
    }

    fun onResumeBrowserClick() {
        val url = _uiState.value.activeLaunchUrl
        if (url.isNullOrBlank()) {
            onRetryClick()
            return
        }
        if (!debouncer.canTrigger()) return
        viewModelScope.launch {
            _events.send(WorkerVerificationEvent.OpenBrowser(url))
        }
    }

    fun onCheckStatusClick() {
        if (_uiState.value.isBusy || !debouncer.canTrigger()) return
        loadLatestStatus(isManualRefresh = true)
    }

    fun onBrowserLaunched() {
        _uiState.update { current ->
            if (current.step == WorkerVerificationStep.REDIRECTING) {
                current.copy(step = WorkerVerificationStep.PENDING)
            } else {
                current
            }
        }
    }

    fun onBrowserUnavailable() {
        _uiState.update {
            it.copy(
                step = WorkerVerificationStep.FAILED,
                feedbackMessage = UiText(R.string.worker_verify_error_browser_unavailable),
                isErrorFeedback = true,
            )
        }
    }

    fun onSkipClick() {
        if (_uiState.value.isBusy || !debouncer.canTrigger()) return
        viewModelScope.launch {
            _events.send(WorkerVerificationEvent.NavigateToHome)
        }
    }

    fun onContinueToDashboardClick() {
        val state = _uiState.value
        if (state.isBusy || state.step != WorkerVerificationStep.VERIFIED || !debouncer.canTrigger()) return
        viewModelScope.launch {
            _events.send(WorkerVerificationEvent.NavigateToHome)
        }
    }

    fun onContactSupportClick() {
        if (_uiState.value.isBusy || !debouncer.canTrigger()) return
        _uiState.update { it.copy(feedbackMessage = null) }
        viewModelScope.launch {
            _events.send(WorkerVerificationEvent.OpenSupportEmail)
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

    private fun observeConnectivity() {
        viewModelScope.launch {
            connectivityObserver.isOnline.collect { online ->
                _uiState.update { it.copy(isOffline = !online) }
            }
        }
    }

    private fun observeCallback() {
        viewModelScope.launch {
            verificationCallbackBus.pendingCallback
                .filterNotNull()
                .collect {
                    val payload = verificationCallbackBus.consume() ?: return@collect
                    handleCallback(payload)
                }
        }
    }

    private fun initiateVerification() {
        _uiState.update {
            it.copy(
                step = WorkerVerificationStep.REDIRECTING,
                failureReason = null,
                feedbackMessage = null,
                isErrorFeedback = false,
            )
        }
        viewModelScope.launch {
            when (val result = initiateVerificationUseCase()) {
                is WorkerResult.Success -> {
                    sessionStore.savePendingVerification(
                        PendingVerificationSession(
                            verificationId = result.data.verificationId,
                            validUpto = result.data.validUpto,
                        ),
                    )
                    _uiState.update { it.copy(activeLaunchUrl = result.data.url) }
                    delay(WorkerConstants.VERIFICATION_LAUNCH_DELAY_MS)
                    _events.send(WorkerVerificationEvent.OpenBrowser(result.data.url))
                }
                is WorkerResult.Failure -> handleInitiateFailure(result.error)
            }
        }
    }

    private suspend fun handleCallback(payload: VerificationCallbackPayload) {
        _uiState.update {
            it.copy(
                step = WorkerVerificationStep.VERIFYING,
                failureReason = null,
                feedbackMessage = null,
                isErrorFeedback = false,
            )
        }
        val verificationId = resolvePendingVerificationId()
        if (verificationId == null) {
            _uiState.update {
                it.copy(
                    step = WorkerVerificationStep.FAILED,
                    feedbackMessage = UiText(R.string.worker_verify_error_not_found),
                    isErrorFeedback = true,
                )
            }
            return
        }
        val input = CompleteVerificationInput(
            verificationId = verificationId,
            success = payload.success,
            scope = payload.scope,
            errCode = payload.errCode,
            errMessage = payload.errMessage,
        )
        when (val result = completeVerificationUseCase(input)) {
            is WorkerResult.Success -> applyAttempt(result.data)
            is WorkerResult.Failure -> handleActionFailure(result.error)
        }
    }

    private suspend fun resolvePendingVerificationId(): String? {
        sessionStore.getPendingVerification()?.verificationId?.let { return it }
        val stateId = _uiState.value.attempt?.takeIf {
            it.status == VerificationAttemptStatus.INITIATED ||
                it.status == VerificationAttemptStatus.AUTHENTICATED
        }?.verificationId
        if (!stateId.isNullOrBlank()) return stateId
        val latest = getLatestVerificationUseCase() as? WorkerResult.Success ?: return null
        return latest.data.verificationId
    }

    private fun loadLatestStatus(isManualRefresh: Boolean) {
        _uiState.update {
            it.copy(
                step = if (isManualRefresh) it.step else WorkerVerificationStep.LOADING,
                isRefreshing = isManualRefresh,
                feedbackMessage = null,
                isErrorFeedback = false,
            )
        }
        viewModelScope.launch {
            when (val result = getLatestVerificationUseCase()) {
                is WorkerResult.Success -> applyAttempt(result.data)
                is WorkerResult.Failure -> handleLoadFailure(result.error)
            }
        }
    }

    private suspend fun applyAttempt(attempt: VerificationAttempt) {
        val nextStep = when (attempt.status) {
            VerificationAttemptStatus.VERIFIED -> {
                sessionStore.savePendingVerification(null)
                WorkerVerificationStep.VERIFIED
            }
            VerificationAttemptStatus.MANUAL_REVIEW -> {
                sessionStore.savePendingVerification(null)
                WorkerVerificationStep.MANUAL_REVIEW
            }
            VerificationAttemptStatus.REJECTED,
            VerificationAttemptStatus.EXPIRED,
            VerificationAttemptStatus.FAILED,
            -> {
                sessionStore.savePendingVerification(null)
                WorkerVerificationStep.FAILED
            }
            VerificationAttemptStatus.INITIATED,
            VerificationAttemptStatus.AUTHENTICATED,
            -> {
                sessionStore.savePendingVerification(
                    PendingVerificationSession(
                        verificationId = attempt.verificationId,
                        validUpto = attempt.validUpto,
                    ),
                )
                WorkerVerificationStep.PENDING
            }
        }
        _uiState.update {
            it.copy(
                step = nextStep,
                attempt = attempt,
                failureReason = attempt.rejectionReason,
                isRefreshing = false,
                feedbackMessage = null,
                isErrorFeedback = false,
            )
        }
    }

    private suspend fun handleInitiateFailure(error: WorkerError) {
        if (error is WorkerError.AlreadyVerified) {
            sessionStore.savePendingVerification(null)
            _uiState.update {
                it.copy(
                    step = WorkerVerificationStep.VERIFIED,
                    feedbackMessage = null,
                    isErrorFeedback = false,
                )
            }
            return
        }
        handleActionFailure(error)
    }

    private suspend fun handleLoadFailure(error: WorkerError) {
        when (error) {
            is WorkerError.VerificationNotFound -> {
                sessionStore.savePendingVerification(null)
                _uiState.update {
                    it.copy(
                        step = WorkerVerificationStep.INTRO,
                        attempt = null,
                        isRefreshing = false,
                        feedbackMessage = null,
                    )
                }
            }
            is WorkerError.ProfileNotFound -> {
                sessionStore.setWorkerHasProfile(false)
                _uiState.update { it.copy(isRefreshing = false) }
                _events.send(WorkerVerificationEvent.NavigateToOnboarding)
            }
            is WorkerError.SessionExpired,
            is WorkerError.Unauthorized,
            is WorkerError.AccountSuspended,
            -> redirectToAuth()
            else -> _uiState.update {
                it.copy(
                    step = WorkerVerificationStep.INTRO,
                    isRefreshing = false,
                    feedbackMessage = WorkerErrorMessages.fromError(error),
                    isErrorFeedback = true,
                )
            }
        }
    }

    private suspend fun handleActionFailure(error: WorkerError) {
        when (error) {
            is WorkerError.ProfileNotFound -> {
                sessionStore.setWorkerHasProfile(false)
                _uiState.update { it.copy(isRefreshing = false) }
                _events.send(WorkerVerificationEvent.NavigateToOnboarding)
            }
            is WorkerError.SessionExpired,
            is WorkerError.Unauthorized,
            is WorkerError.AccountSuspended,
            -> redirectToAuth()
            is WorkerError.DigiLockerNotAuthenticated -> _uiState.update {
                it.copy(
                    step = WorkerVerificationStep.PENDING,
                    isRefreshing = false,
                    feedbackMessage = WorkerErrorMessages.fromError(error),
                    isErrorFeedback = true,
                )
            }
            else -> _uiState.update {
                it.copy(
                    step = WorkerVerificationStep.FAILED,
                    isRefreshing = false,
                    failureReason = error.detailOrNull(),
                    feedbackMessage = WorkerErrorMessages.fromError(error),
                    isErrorFeedback = true,
                )
            }
        }
    }

    private suspend fun redirectToAuth() {
        sessionStore.savePendingVerification(null)
        logoutUseCase()
        _uiState.update { it.copy(isRefreshing = false) }
        _events.send(WorkerVerificationEvent.NavigateToAuth)
    }

    private fun WorkerError.detailOrNull(): String? =
        when (this) {
            is WorkerError.KycProviderError -> detail
            is WorkerError.Server -> detail
            is WorkerError.Unknown -> detail
            else -> null
        }
}
