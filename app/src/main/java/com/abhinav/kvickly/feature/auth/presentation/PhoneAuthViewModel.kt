package com.abhinav.kvickly.feature.auth.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.network.ConnectivityObserver
import com.abhinav.kvickly.core.network.ServerClock
import com.abhinav.kvickly.core.session.AuthGate
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.AuthRepository
import com.abhinav.kvickly.feature.auth.domain.OtpTimerCalculator
import com.abhinav.kvickly.feature.auth.domain.PhoneNormalizer
import com.abhinav.kvickly.feature.auth.domain.models.AuthResult
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import com.abhinav.kvickly.feature.auth.domain.usecase.RequestOtpUseCase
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
class PhoneAuthViewModel @Inject constructor(
    private val requestOtpUseCase: RequestOtpUseCase,
    private val authRepository: AuthRepository,
    private val authGate: AuthGate,
    private val connectivityObserver: ConnectivityObserver,
    private val serverClock: ServerClock,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val initialPhone = savedStateHandle.get<String>(AuthConstants.KEY_SAVED_PHONE).orEmpty()
    private val initialCountryCode =
        savedStateHandle.get<String>(AuthConstants.KEY_SAVED_COUNTRY_CODE) ?: AuthConstants.DEFAULT_COUNTRY_CODE
    private val initialRole = savedStateHandle.get<String>(AuthConstants.KEY_SAVED_ROLE)
        ?.let { raw -> UserRole.entries.firstOrNull { it.name == raw } }

    private val _uiState = MutableStateFlow(
        PhoneAuthUiState(
            phoneNumber = initialPhone,
            countryCode = initialCountryCode,
            selectedRole = initialRole,
            isPhoneValid = PhoneNormalizer.normalize(initialPhone) != null,
            isOffline = !connectivityObserver.isCurrentlyOnline(),
        ),
    )
    val uiState: StateFlow<PhoneAuthUiState> = _uiState.asStateFlow()

    private val _events = Channel<PhoneAuthEvent>(Channel.BUFFERED)
    val events: Flow<PhoneAuthEvent> = _events.receiveAsFlow()

    private val debouncer = ActionDebouncer()
    private var maxPhoneLength = AuthConstants.PHONE_NUMBER_LENGTH
    private var hasAppliedInitialPrefill = false

    init {
        observeConnectivity()
        restorePendingPhoneIfEmpty()
    }

    fun setFromGuestProfile(fromGuestProfile: Boolean) {
        _uiState.update { it.copy(fromGuestProfile = fromGuestProfile) }
    }

    fun applyInitialPrefill(
        phoneNumber: String?,
        countryCode: String? = null,
        role: UserRole? = null,
        noticeMessage: UiText? = null,
    ) {
        if (hasAppliedInitialPrefill) return
        if (phoneNumber.isNullOrBlank() && countryCode.isNullOrBlank() && role == null && noticeMessage == null) {
            return
        }
        hasAppliedInitialPrefill = true
        applyPrefillIfBlank(phoneNumber, countryCode, role, noticeMessage)
    }

    private fun applyPrefillIfBlank(
        phoneNumber: String?,
        countryCode: String?,
        role: UserRole?,
        noticeMessage: UiText?,
    ) {
        val normalizedPhone = phoneNumber?.let { PhoneNormalizer.normalize(it) ?: it.filter(Char::isDigit).take(maxPhoneLength) }
        _uiState.update { current ->
            val updatedPhone = if (current.phoneNumber.isBlank() && !normalizedPhone.isNullOrBlank()) {
                savedStateHandle[AuthConstants.KEY_SAVED_PHONE] = normalizedPhone
                normalizedPhone
            } else {
                current.phoneNumber
            }
            val updatedCountry = if (current.phoneNumber.isBlank() && !countryCode.isNullOrBlank()) {
                savedStateHandle[AuthConstants.KEY_SAVED_COUNTRY_CODE] = countryCode
                countryCode
            } else {
                current.countryCode
            }
            val updatedRole = current.selectedRole ?: role?.also {
                savedStateHandle[AuthConstants.KEY_SAVED_ROLE] = it.name
            }
            current.copy(
                phoneNumber = updatedPhone,
                countryCode = updatedCountry,
                selectedRole = updatedRole,
                isPhoneValid = PhoneNormalizer.normalize(updatedPhone) != null,
                noticeMessage = current.noticeMessage ?: noticeMessage,
            )
        }
    }

    fun onPhoneNumberChanged(rawInput: String) {
        if (rawInput.any(Char::isLetter)) return
        val normalized = PhoneNormalizer.normalize(rawInput)
        if (normalized != null) {
            updatePhoneState(normalized, isValid = true)
            return
        }
        val digits = rawInput.filter(Char::isDigit)
        if (digits.length <= maxPhoneLength) {
            updatePhoneState(digits, isValid = false)
            return
        }
        if (_uiState.value.phoneNumber.length < maxPhoneLength) {
            _uiState.update { it.copy(errorMessage = UiText(R.string.auth_error_invalid_phone)) }
        }
    }

    fun onCountryCodeChanged(
        countryCode: String,
        maxDigits: Int = AuthConstants.PHONE_NUMBER_LENGTH,
    ) {
        maxPhoneLength = maxDigits.coerceAtLeast(AuthConstants.SINGLE_ATTEMPT)
        val trimmedPhone = _uiState.value.phoneNumber.take(maxPhoneLength)
        savedStateHandle[AuthConstants.KEY_SAVED_COUNTRY_CODE] = countryCode
        savedStateHandle[AuthConstants.KEY_SAVED_PHONE] = trimmedPhone
        _uiState.update {
            it.copy(
                countryCode = countryCode,
                phoneNumber = trimmedPhone,
                isPhoneValid = PhoneNormalizer.normalize(trimmedPhone) != null,
                errorMessage = null,
            )
        }
    }

    fun onRoleSelected(role: UserRole) {
        savedStateHandle[AuthConstants.KEY_SAVED_ROLE] = role.name
        _uiState.update { it.copy(selectedRole = role) }
    }

    fun onContinueClick() {
        val state = _uiState.value
        if (state.isSubmitting || state.isSkipping || !debouncer.canTrigger()) return
        if (PhoneNormalizer.normalize(state.phoneNumber) == null) {
            _uiState.update { it.copy(errorMessage = UiText(R.string.auth_error_invalid_phone)) }
            return
        }
        _uiState.update { it.copy(isSubmitting = true, errorMessage = null, noticeMessage = null) }
        viewModelScope.launch {
            when (
                val result = requestOtpUseCase(
                    rawPhone = state.phoneNumber,
                    countryCode = state.countryCode,
                    role = state.selectedRole,
                )
            ) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _events.send(PhoneAuthEvent.NavigateToOtp)
                }
                is AuthResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = AuthErrorMessages.fromError(result.error),
                        )
                    }
                }
            }
        }
    }

    fun onSkipClick() {
        val state = _uiState.value
        if (state.fromGuestProfile || state.isSubmitting || state.isSkipping || !debouncer.canTrigger()) {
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
            _events.send(PhoneAuthEvent.NavigateToGuestHome)
        }
    }

    fun dismissNotice() {
        _uiState.update { it.copy(noticeMessage = null) }
    }

    private fun observeConnectivity() {
        viewModelScope.launch {
            connectivityObserver.isOnline.collect { online ->
                _uiState.update { it.copy(isOffline = !online) }
            }
        }
    }

    private fun restorePendingPhoneIfEmpty() {
        if (initialPhone.isNotBlank()) return
        viewModelScope.launch {
            val pending = authRepository.getPendingOtp() ?: return@launch
            val expired = OtpTimerCalculator.isExpired(pending, serverClock.nowMillis())
            if (expired) {
                authRepository.clearPendingOtp()
            }
            applyPrefillIfBlank(
                phoneNumber = pending.phone,
                countryCode = pending.countryCode,
                role = pending.role,
                noticeMessage = if (expired) UiText(R.string.otp_expired_request_new) else null,
            )
        }
    }

    private fun updatePhoneState(
        phone: String,
        isValid: Boolean,
    ) {
        savedStateHandle[AuthConstants.KEY_SAVED_PHONE] = phone
        _uiState.update {
            it.copy(
                phoneNumber = phone,
                isPhoneValid = isValid,
                errorMessage = null,
                noticeMessage = null,
            )
        }
    }
}
