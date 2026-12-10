package com.abhinav.kvickly.feature.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.AuthHeader
import com.abhinav.kvickly.core.designsystem.components.AuthScreenScaffold
import com.abhinav.kvickly.core.designsystem.components.KvicklyButton
import com.abhinav.kvickly.core.designsystem.components.KvicklyTextLink
import com.abhinav.kvickly.core.designsystem.components.OtpState
import com.abhinav.kvickly.core.designsystem.components.OtpTextField
import com.abhinav.kvickly.core.designsystem.components.ResendCodeTimer
import com.abhinav.kvickly.core.designsystem.theme.spacing
import kotlinx.coroutines.delay

@Composable
fun OtpVerificationScreen(
    countryCode: String,
    phoneNumber: String,
    onVerified: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val currentOnVerified by rememberUpdatedState(onVerified)

    var otp by rememberSaveable { mutableStateOf("") }
    var otpState by rememberSaveable { mutableStateOf(OtpState.Default) }
    var remainingSeconds by rememberSaveable { mutableIntStateOf(AuthConstants.OTP_RESEND_TIMEOUT_SECONDS) }
    var hasNavigated by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(remainingSeconds) {
        if (remainingSeconds > 0) {
            delay(AuthConstants.ONE_SECOND_MS)
            remainingSeconds -= 1
        }
    }

    LaunchedEffect(otpState) {
        if (otpState == OtpState.Success && !hasNavigated) {
            delay(AuthConstants.OTP_AUTO_NAVIGATE_DELAY_MS)
            if (!hasNavigated) {
                hasNavigated = true
                currentOnVerified()
            }
        }
    }

    AuthScreenScaffold(modifier = modifier) {
        AuthHeader(
            iconRes = R.drawable.ic_auth_message,
            title = stringResource(R.string.otp_auth_title),
            subtitle = stringResource(R.string.otp_auth_subtitle, countryCode, phoneNumber),
        )
        Spacer(modifier = Modifier.height(spacing.lg))
        OtpTextField(
            otp = otp,
            onOtpChange = { updatedOtp ->
                if (!hasNavigated) {
                    otp = updatedOtp
                    if (otpState != OtpState.Default) {
                        otpState = OtpState.Default
                    }
                }
            },
            state = otpState,
            onOtpComplete = { completedCode ->
                otpState = if (completedCode == AuthConstants.DEMO_VALID_OTP) {
                    OtpState.Success
                } else {
                    OtpState.Error
                }
            },
            length = AuthConstants.OTP_LENGTH,
        )
        Spacer(modifier = Modifier.height(spacing.md))
        ResendCodeTimer(
            remainingSeconds = remainingSeconds,
            onResendClick = {
                if (!hasNavigated && remainingSeconds == 0) {
                    remainingSeconds = AuthConstants.OTP_RESEND_TIMEOUT_SECONDS
                    otp = ""
                    otpState = OtpState.Default
                }
            },
        )
        Spacer(modifier = Modifier.height(spacing.md))
        KvicklyButton(
            text = stringResource(R.string.continue_action),
            onClick = {
                if (otpState == OtpState.Success && !hasNavigated) {
                    hasNavigated = true
                    onVerified()
                }
            },
            enabled = otpState == OtpState.Success && !hasNavigated,
        )
        Spacer(modifier = Modifier.height(spacing.xl))
        KvicklyTextLink(
            text = stringResource(R.string.back_action),
            onClick = {
                if (!hasNavigated) {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    onBackClick()
                }
            },
            modifier = Modifier.align(Alignment.End),
        )
    }
}
