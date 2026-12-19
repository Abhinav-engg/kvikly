package com.abhinav.kvickly.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.network.ConnectivityObserver
import com.abhinav.kvickly.core.network.ServerClock
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.AuthRepository
import com.abhinav.kvickly.feature.auth.domain.OtpTimerCalculator
import com.abhinav.kvickly.feature.auth.domain.models.AuthError
import com.abhinav.kvickly.feature.auth.domain.models.AuthResult
import com.abhinav.kvickly.feature.auth.domain.models.PendingOtp
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import com.abhinav.kvickly.feature.auth.domain.models.UserStatus
import com.abhinav.kvickly.feature.auth.domain.usecase.ResendOtpUseCase
import com.abhinav.kvickly.feature.auth.domain.usecase.VerifyOtpUseCase
import com.abhinav.kvickly.feature.worker.domain.usecase.ResolveWorkerDestinationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@HiltViewModel
class OtpViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val resendOtpUseCase: ResendOtpUseCase,
    private val resolveWorkerDestinationUseCase: ResolveWorkerDestinationUseCase,
    private val serverClock: ServerClock,
    private val connectivityObserver: ConnectivityObserver,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        OtpUiState(isOffline = !connectivityObserver.isCurrentlyOnline()),
    )
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()

    private val _events = Channel<OtpEvent>(Channel.BUFFERED)
    val events: Flow<OtpEvent> = _events.receiveAsFlow()

    private val debouncer = ActionDebouncer()
    private var activePendingOtp: PendingOtp? = null
    private var lastSubmittedCode: String? = null
    private var lastFailedCode: String? = null
    private var hasCompletedFlow = false

    init {
        observeConnectivity()
        initializePendingOtp()
    }

    fun onOtpChanged(rawOtp: String) {
        if (!_uiState.value.isInputEnabled) return
        val filtered = rawOtp.filter(Char::isDigit).take(AuthConstants.OTP_LENGTH)
        _uiState.update { current ->
            current.copy(
                otpCode = filtered,
                visualState = OtpVisualState.Default,
                errorMessage = if (current.isLockedOut) current.errorMessage else null,
                infoMessage = null,
            )
        }
    }

    fun onOtpComplete(code: String) {
        submitOtp(code = code, isAutoSubmit = true)
    }

    fun onSmsCodeExtracted(code: String) {
        if (!_uiState.value.isInputEnabled) return
        val digits = code.filter(Char::isDigit).take(AuthConstants.OTP_LENGTH)
        if (digits.length == AuthConstants.OTP_LENGTH) {
            submitOtp(code = digits, isAutoSubmit = true)
        }
    }

    fun onVerifyClick() {
        submitOtp(code = _uiState.value.otpCode, isAutoSubmit = false)
    }

    fun onResendClick() {
        val state = _uiState.value
        if (!state.canResend ||
            state.isVerifying ||
            state.isResending ||
            state.isVerified ||
            !debouncer.canTrigger()
        ) {
            return
        }
        _uiState.update { it.copy(isResending = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            when (val result = resendOtpUseCase()) {
                is AuthResult.Success -> {
                    lastSubmittedCode = null
                    lastFailedCode = null
                    activePendingOtp = result.data
                    _uiState.update {
                        it.copy(
                            otpCode = "",
                            visualState = OtpVisualState.Default,
                            isResending = false,
                            isOtpExpired = false,
                            isAttemptsExhausted = false,
                            infoMessage = UiText(R.string.otp_resent_notice),
                        )
                    }
                    recomputeTimers(result.data)
                    _events.send(OtpEvent.RefocusOtpInput)
                }
                is AuthResult.Failure -> {
                    authRepository.getPendingOtp()?.let { updated ->
                        activePendingOtp = updated
                        recomputeTimers(updated)
                    }
                    _uiState.update {
                        it.copy(
                            isResending = false,
                            errorMessage = AuthErrorMessages.fromError(result.error),
                        )
                    }
                }
            }
        }
    }

    fun onChangeNumberClick() {
        val state = _uiState.value
        if (state.isVerifying || state.isResending || state.isVerified || !debouncer.canTrigger()) {
            return
        }
        viewModelScope.launch {
            emitNavigateBackToPhone(activePendingOtp, expiredNotice = false)
        }
    }

    private fun observeConnectivity() {
        viewModelScope.launch {
            connectivityObserver.isOnline.collect { online ->
                _uiState.update { it.copy(isOffline = !online) }
            }
        }
    }

    private fun initializePendingOtp() {
        viewModelScope.launch {
            val initial = authRepository.getPendingOtp()
            if (initial == null) {
                emitNavigateBackToPhone(null, expiredNotice = false)
                return@launch
            }
            if (OtpTimerCalculator.isExpired(initial, serverClock.nowMillis())) {
                authRepository.clearPendingOtp()
                emitNavigateBackToPhone(initial, expiredNotice = true)
                return@launch
            }
            activePendingOtp = initial
            recomputeTimers(initial)
            launch { observePendingOtpUpdates() }
            launch { runTimerTicker() }
        }
    }

    private suspend fun observePendingOtpUpdates() {
        authRepository.observePendingOtp().collect { pending ->
            if (pending == null) {
                val state = _uiState.value
                if (!hasCompletedFlow && !state.isVerified && !state.isVerifying) {
                    emitNavigateBackToPhone(activePendingOtp, expiredNotice = false)
                }
                return@collect
            }
            val isNewChallenge = activePendingOtp?.let {
                it.phone != pending.phone || it.expiresAtMillis != pending.expiresAtMillis
            } ?: false
            if (isNewChallenge) {
                lastSubmittedCode = null
                lastFailedCode = null
            }
            activePendingOtp = pending
            recomputeTimers(pending)
        }
    }

    private suspend fun runTimerTicker() {
        while (currentCoroutineContext().isActive) {
            delay(AuthConstants.ONE_SECOND_MS)
            if (hasCompletedFlow || _uiState.value.isVerified) break
            activePendingOtp?.let(::recomputeTimers)
        }
    }

    private fun recomputeTimers(pendingOtp: PendingOtp) {
        val nowMillis = serverClock.nowMillis()
        val expirySeconds = OtpTimerCalculator.remainingExpirySeconds(pendingOtp, nowMillis)
        val resendSeconds = OtpTimerCalculator.remainingResendSeconds(pendingOtp, nowMillis)
        val lockoutSeconds = OtpTimerCalculator.remainingLockoutSeconds(pendingOtp, nowMillis)
        val expired = OtpTimerCalculator.isExpired(pendingOtp, nowMillis)
        val lockedOut = OtpTimerCalculator.isLockedOut(pendingOtp, nowMillis)
        val attemptsExhausted = pendingOtp.attemptsLeft <= AuthConstants.ZERO_ATTEMPTS
        val canResend = OtpTimerCalculator.canResend(pendingOtp, nowMillis)

        _uiState.update { current ->
            val updatedError = when {
                lockedOut -> AuthErrorMessages.fromError(AuthError.LockedOut(lockoutSeconds))
                current.isLockedOut -> null
                expired && !current.isOtpExpired && !current.isVerified && !current.isVerifying ->
                    UiText(R.string.otp_expired_request_new)
                attemptsExhausted && current.errorMessage == null ->
                    UiText(R.string.otp_max_attempts_reached)
                else -> current.errorMessage
            }
            current.copy(
                phoneNumber = pendingOtp.phone,
                countryCode = pendingOtp.countryCode,
                role = pendingOtp.role,
                remainingExpirySeconds = expirySeconds,
                remainingResendSeconds = resendSeconds,
                remainingLockoutSeconds = lockoutSeconds,
                attemptsLeft = pendingOtp.attemptsLeft,
                isOtpExpired = expired,
                isLockedOut = lockedOut,
                isAttemptsExhausted = attemptsExhausted,
                canResend = canResend,
                errorMessage = updatedError,
            )
        }
    }

    private fun submitOtp(
        code: String,
        isAutoSubmit: Boolean,
    ) {
        val state = _uiState.value
        if (!state.isInputEnabled || hasCompletedFlow) return
        val normalized = code.filter(Char::isDigit)
        if (normalized.length != AuthConstants.OTP_LENGTH) {
            if (!isAutoSubmit) {
                _uiState.update {
                    it.copy(
                        visualState = OtpVisualState.Error,
                        errorMessage = AuthErrorMessages.fromError(AuthError.InvalidOtpFormat),
                    )
                }
            }
            return
        }
        if (isAutoSubmit && normalized == lastSubmittedCode) return
        if (!isAutoSubmit && !debouncer.canTrigger()) return

        lastSubmittedCode = normalized
        _uiState.update {
            it.copy(
                otpCode = normalized,
                isVerifying = true,
                visualState = OtpVisualState.Loading,
                errorMessage = null,
                infoMessage = null,
            )
        }
        viewModelScope.launch {
            val result = verifyOtpUseCase(
                code = normalized,
                selectedRole = state.role,
                isRetry = normalized == lastFailedCode,
            )
            when (result) {
                is AuthResult.Success -> {
                    hasCompletedFlow = true
                    lastFailedCode = null
                    val user = result.data.session.user
                    val destination = if (user.role == UserRole.WORKER && user.status != UserStatus.SUSPENDED) {
                        val workerDestination = resolveWorkerDestinationUseCase(user)
                        PostLoginRouter.routeForWorker(user, workerDestination, result.data.roleMismatch)
                    } else {
                        PostLoginRouter.route(result.data)
                    }
                    _uiState.update {
                        it.copy(
                            isVerifying = false,
                            isVerified = true,
                            visualState = OtpVisualState.Success,
                            errorMessage = null,
                        )
                    }
                    val mismatchMessage = result.data.roleMismatch?.let(AuthErrorMessages::fromRoleMismatch)
                    _events.send(OtpEvent.NavigateAfterLogin(destination, mismatchMessage))
                }
                is AuthResult.Failure -> handleVerifyFailure(normalized, result.error)
            }
        }
    }

    private suspend fun handleVerifyFailure(
        submittedCode: String,
        error: AuthError,
    ) {
        when (error) {
            is AuthError.OtpInvalid -> {
                val shouldKeepKeyboard = error.attemptsRemaining == null ||
                    error.attemptsRemaining > AuthConstants.ZERO_ATTEMPTS
                _uiState.update {
                    it.copy(
                        otpCode = "",
                        isVerifying = false,
                        visualState = OtpVisualState.Error,
                        errorMessage = AuthErrorMessages.fromError(error),
                    )
                }
                if (shouldKeepKeyboard) {
                    _events.send(OtpEvent.RefocusOtpInput)
                }
            }
            is AuthError.AccountSuspended -> {
                hasCompletedFlow = true
                _uiState.update {
                    it.copy(
                        isVerifying = false,
                        visualState = OtpVisualState.Error,
                        errorMessage = AuthErrorMessages.fromError(error),
                    )
                }
                _events.send(OtpEvent.NavigateAfterLogin(PostLoginDestination.Blocked()))
            }
            is AuthError.OtpExpired -> {
                lastFailedCode = submittedCode
                _uiState.update {
                    it.copy(
                        otpCode = "",
                        isVerifying = false,
                        isOtpExpired = true,
                        visualState = OtpVisualState.Error,
                        errorMessage = AuthErrorMessages.fromError(error),
                    )
                }
            }
            is AuthError.RateLimited, is AuthError.LockedOut -> {
                authRepository.getPendingOtp()?.let { updated ->
                    activePendingOtp = updated
                    recomputeTimers(updated)
                }
                _uiState.update {
                    it.copy(
                        isVerifying = false,
                        isLockedOut = true,
                        visualState = OtpVisualState.Error,
                        errorMessage = AuthErrorMessages.fromError(error),
                    )
                }
            }
            is AuthError.Network, is AuthError.Server, is AuthError.Unknown -> {
                lastFailedCode = submittedCode
                _uiState.update {
                    it.copy(
                        isVerifying = false,
                        visualState = OtpVisualState.Error,
                        errorMessage = AuthErrorMessages.fromError(error),
                    )
                }
            }
            else -> {
                _uiState.update {
                    it.copy(
                        isVerifying = false,
                        visualState = OtpVisualState.Error,
                        errorMessage = AuthErrorMessages.fromError(error),
                    )
                }
            }
        }
    }

    private suspend fun emitNavigateBackToPhone(
        pendingOtp: PendingOtp?,
        expiredNotice: Boolean,
    ) {
        if (hasCompletedFlow) return
        hasCompletedFlow = true
        val state = _uiState.value
        _events.send(
            OtpEvent.NavigateBackToPhone(
                phoneNumber = pendingOtp?.phone ?: state.phoneNumber,
                countryCode = pendingOtp?.countryCode ?: state.countryCode,
                role = pendingOtp?.role ?: state.role,
                expiredNotice = expiredNotice,
            ),
        )
    }
}
