package com.abhinav.kvickly.feature.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.AuthHeader
import com.abhinav.kvickly.core.designsystem.components.AuthScreenScaffold
import com.abhinav.kvickly.core.designsystem.components.KvicklyButton
import com.abhinav.kvickly.core.designsystem.components.KvicklyTextLink
import com.abhinav.kvickly.core.designsystem.components.OfflineBanner
import com.abhinav.kvickly.core.designsystem.components.OtpState
import com.abhinav.kvickly.core.designsystem.components.OtpTextField
import com.abhinav.kvickly.core.designsystem.components.ResendCodeTimer
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.auth.presentation.OtpAutoReadEffect
import com.abhinav.kvickly.feature.auth.presentation.OtpEvent
import com.abhinav.kvickly.feature.auth.presentation.OtpViewModel
import com.abhinav.kvickly.feature.auth.presentation.OtpVisualState
import com.abhinav.kvickly.feature.auth.presentation.PostLoginDestination
import com.abhinav.kvickly.feature.auth.presentation.UiText

@Composable
fun OtpVerificationScreen(
    onNavigateAfterLogin: (PostLoginDestination, UiText?) -> Unit,
    onNavigateBackToPhone: (OtpEvent.NavigateBackToPhone) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OtpViewModel = hiltViewModel(),
) {
    val spacing = MaterialTheme.spacing
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnNavigateAfterLogin by rememberUpdatedState(onNavigateAfterLogin)
    val currentOnNavigateBackToPhone by rememberUpdatedState(onNavigateBackToPhone)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var refocusKey by remember { mutableIntStateOf(0) }

    BackHandler(enabled = !uiState.isVerifying && !uiState.isResending && !uiState.isVerified) {
        viewModel.onChangeNumberClick()
    }

    OtpAutoReadEffect(
        isActive = uiState.isInputEnabled && !uiState.isVerified,
        onCodeExtracted = viewModel::onSmsCodeExtracted,
        sessionKey = uiState.phoneNumber,
    )

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is OtpEvent.NavigateAfterLogin -> {
                        focusManager.clearFocus(force = true)
                        keyboardController?.hide()
                        currentOnNavigateAfterLogin(event.destination, event.roleMismatchMessage)
                    }
                    is OtpEvent.NavigateBackToPhone -> {
                        focusManager.clearFocus(force = true)
                        keyboardController?.hide()
                        currentOnNavigateBackToPhone(event)
                    }
                    OtpEvent.RefocusOtpInput -> refocusKey += 1
                }
            }
        }
    }

    val fieldState = when {
        uiState.visualState == OtpVisualState.Loading -> OtpState.Loading
        uiState.visualState == OtpVisualState.Success -> OtpState.Success
        uiState.visualState == OtpVisualState.Error || uiState.errorMessage != null -> OtpState.Error
        else -> OtpState.Default
    }
    val helperText = when (fieldState) {
        OtpState.Error -> uiState.errorMessage?.asString()
        OtpState.Success -> stringResource(R.string.otp_verified)
        OtpState.Loading -> stringResource(R.string.otp_verifying)
        OtpState.Default -> uiState.infoMessage?.asString()
    }
    val isFieldEnabled = !uiState.isVerified &&
        !uiState.isLockedOut &&
        !uiState.isAttemptsExhausted &&
        !uiState.isOtpExpired

    AuthScreenScaffold(modifier = modifier) {
        if (uiState.isOffline) {
            OfflineBanner()
            Spacer(modifier = Modifier.height(spacing.md))
        }
        AuthHeader(
            iconRes = R.drawable.ic_auth_message,
            title = stringResource(R.string.otp_auth_title),
            subtitle = stringResource(
                R.string.otp_auth_subtitle,
                uiState.countryCode,
                uiState.phoneNumber,
            ),
        )
        Spacer(modifier = Modifier.height(spacing.lg))
        OtpTextField(
            otp = uiState.otpCode,
            onOtpChange = viewModel::onOtpChanged,
            state = fieldState,
            onOtpComplete = viewModel::onOtpComplete,
            length = AuthConstants.OTP_LENGTH,
            enabled = isFieldEnabled,
            helperText = helperText,
            refocusKey = refocusKey,
        )
        Spacer(modifier = Modifier.height(spacing.md))
        ResendCodeTimer(
            remainingSeconds = uiState.remainingResendSeconds,
            onResendClick = viewModel::onResendClick,
            enabled = uiState.canResend && !uiState.isVerifying && !uiState.isResending && !uiState.isVerified,
            isLoading = uiState.isResending,
        )
        Spacer(modifier = Modifier.height(spacing.md))
        KvicklyButton(
            text = stringResource(R.string.continue_action),
            onClick = viewModel::onVerifyClick,
            enabled = uiState.canVerify,
            isLoading = uiState.isVerifying,
        )
        Spacer(modifier = Modifier.height(spacing.xl))
        KvicklyTextLink(
            text = stringResource(R.string.back_action),
            onClick = viewModel::onChangeNumberClick,
            enabled = !uiState.isVerifying && !uiState.isResending && !uiState.isVerified,
            modifier = Modifier.align(Alignment.End),
        )
    }
}
