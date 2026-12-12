package com.abhinav.kvickly.feature.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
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
import com.abhinav.kvickly.core.designsystem.components.AuthNoticeBanner
import com.abhinav.kvickly.core.designsystem.components.AuthScreenScaffold
import com.abhinav.kvickly.core.designsystem.components.CountryOption
import com.abhinav.kvickly.core.designsystem.components.CountryPickerSheet
import com.abhinav.kvickly.core.designsystem.components.KvicklyButton
import com.abhinav.kvickly.core.designsystem.components.KvicklyTextLink
import com.abhinav.kvickly.core.designsystem.components.OfflineBanner
import com.abhinav.kvickly.core.designsystem.components.PhoneNumberField
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import com.abhinav.kvickly.feature.auth.presentation.PhoneAuthEvent
import com.abhinav.kvickly.feature.auth.presentation.PhoneAuthViewModel
import com.abhinav.kvickly.feature.auth.presentation.UiText
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.yield

@Composable
fun PhoneAuthScreen(
    onNavigateToOtp: () -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier,
    initialRole: UserRole? = null,
    prefilledPhone: String? = null,
    prefilledCountryCode: String? = null,
    noticeMessage: UiText? = null,
    fromGuestProfile: Boolean = false,
    viewModel: PhoneAuthViewModel = hiltViewModel(),
) {
    val spacing = MaterialTheme.spacing
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    val currentIsImeVisible by rememberUpdatedState(isImeVisible)
    val currentOnNavigateToOtp by rememberUpdatedState(onNavigateToOtp)
    val currentOnSkipClick by rememberUpdatedState(onSkipClick)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val defaultCountryCode = stringResource(R.string.default_country_code)
    var maxPhoneDigits by rememberSaveable { mutableIntStateOf(AuthConstants.PHONE_NUMBER_LENGTH) }
    var pendingCountryPicker by rememberSaveable { mutableStateOf(false) }
    var showCountryPicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(fromGuestProfile) {
        viewModel.setFromGuestProfile(fromGuestProfile)
    }

    LaunchedEffect(prefilledPhone, prefilledCountryCode, initialRole, noticeMessage) {
        viewModel.applyInitialPrefill(
            phoneNumber = prefilledPhone,
            countryCode = prefilledCountryCode,
            role = initialRole,
            noticeMessage = noticeMessage,
        )
        if (prefilledPhone == null && initialRole != null) {
            viewModel.onRoleSelected(initialRole)
        }
    }

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    PhoneAuthEvent.NavigateToOtp -> currentOnNavigateToOtp()
                    PhoneAuthEvent.NavigateToGuestHome -> currentOnSkipClick()
                }
            }
        }
    }

    LaunchedEffect(pendingCountryPicker) {
        if (pendingCountryPicker) {
            if (currentIsImeVisible) {
                withTimeoutOrNull(AuthConstants.IME_HIDE_TIMEOUT_MS) {
                    snapshotFlow { currentIsImeVisible }.first { !it }
                }
            } else {
                yield()
            }
            pendingCountryPicker = false
            showCountryPicker = true
        }
    }

    val countries = listOf(
        CountryOption(
            flagEmoji = stringResource(R.string.country_india_flag),
            name = stringResource(R.string.country_india_name),
            dialCode = defaultCountryCode,
            maxDigits = AuthConstants.PHONE_NUMBER_LENGTH,
        ),
    )

    AuthScreenScaffold(modifier = modifier) {
        if (uiState.isOffline) {
            OfflineBanner()
            Spacer(modifier = Modifier.height(spacing.md))
        }
        uiState.noticeMessage?.let { notice ->
            AuthNoticeBanner(message = notice.asString())
            Spacer(modifier = Modifier.height(spacing.md))
        }
        AuthHeader(
            iconRes = R.drawable.ic_auth_phone,
            title = stringResource(R.string.phone_auth_title),
            subtitle = stringResource(R.string.phone_auth_subtitle),
        )
        Spacer(modifier = Modifier.height(spacing.authFieldTop))
        PhoneNumberField(
            phoneNumber = uiState.phoneNumber,
            onPhoneNumberChange = viewModel::onPhoneNumberChanged,
            countryCode = uiState.countryCode,
            onCountryCodeClick = {
                if (!uiState.isSubmitting && !uiState.isSkipping && !showCountryPicker) {
                    pendingCountryPicker = true
                }
            },
            maxLength = maxPhoneDigits,
            enabled = !uiState.isSubmitting && !uiState.isSkipping,
            isError = uiState.errorMessage != null,
            onDone = {
                focusManager.clearFocus(force = true)
                keyboardController?.hide()
                if (uiState.canSubmit) {
                    viewModel.onContinueClick()
                }
            },
        )
        uiState.errorMessage?.let { error ->
            Text(
                text = error.asString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = spacing.sm),
            )
        }
        Spacer(modifier = Modifier.height(spacing.authButtonTop))
        KvicklyButton(
            text = stringResource(R.string.continue_action),
            onClick = {
                focusManager.clearFocus(force = true)
                keyboardController?.hide()
                viewModel.onContinueClick()
            },
            enabled = uiState.canSubmit,
            isLoading = uiState.isSubmitting,
        )
        if (!fromGuestProfile) {
            Spacer(modifier = Modifier.height(spacing.xl))
            KvicklyTextLink(
                text = stringResource(R.string.skip_action),
                onClick = {
                    focusManager.clearFocus(force = true)
                    keyboardController?.hide()
                    viewModel.onSkipClick()
                },
                enabled = !uiState.isSubmitting && !uiState.isSkipping,
                modifier = Modifier.align(Alignment.End),
            )
        }
    }

    if (showCountryPicker) {
        CountryPickerSheet(
            countries = countries,
            selectedDialCode = uiState.countryCode,
            onSelectCountry = { country ->
                maxPhoneDigits = country.maxDigits
                viewModel.onCountryCodeChanged(country.dialCode, country.maxDigits)
            },
            onDismiss = { showCountryPicker = false },
        )
    }
}
