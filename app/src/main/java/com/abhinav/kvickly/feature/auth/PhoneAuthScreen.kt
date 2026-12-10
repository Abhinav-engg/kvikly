package com.abhinav.kvickly.feature.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.material3.MaterialTheme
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
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.AuthHeader
import com.abhinav.kvickly.core.designsystem.components.AuthScreenScaffold
import com.abhinav.kvickly.core.designsystem.components.CountryOption
import com.abhinav.kvickly.core.designsystem.components.CountryPickerSheet
import com.abhinav.kvickly.core.designsystem.components.KvicklyButton
import com.abhinav.kvickly.core.designsystem.components.KvicklyTextLink
import com.abhinav.kvickly.core.designsystem.components.PhoneNumberField
import com.abhinav.kvickly.core.designsystem.theme.spacing
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.yield

@Composable
fun PhoneAuthScreen(
    onContinueClick: (countryCode: String, phoneNumber: String) -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    val currentIsImeVisible by rememberUpdatedState(isImeVisible)
    val defaultCountryCode = stringResource(R.string.default_country_code)

    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var selectedCountryCode by rememberSaveable { mutableStateOf(defaultCountryCode) }
    var maxPhoneDigits by rememberSaveable { mutableIntStateOf(AuthConstants.PHONE_NUMBER_LENGTH) }
    var pendingCountryPicker by rememberSaveable { mutableStateOf(false) }
    var showCountryPicker by rememberSaveable { mutableStateOf(false) }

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
    val isValidPhone = phoneNumber.length == maxPhoneDigits

    AuthScreenScaffold(modifier = modifier) {
        AuthHeader(
            iconRes = R.drawable.ic_auth_phone,
            title = stringResource(R.string.phone_auth_title),
            subtitle = stringResource(R.string.phone_auth_subtitle),
        )
        Spacer(modifier = Modifier.height(spacing.authFieldTop))
        PhoneNumberField(
            phoneNumber = phoneNumber,
            onPhoneNumberChange = { phoneNumber = it },
            countryCode = selectedCountryCode,
            onCountryCodeClick = {
                if (!showCountryPicker) {
                    pendingCountryPicker = true
                }
            },
            maxLength = maxPhoneDigits,
            onDone = {
                focusManager.clearFocus(force = true)
                keyboardController?.hide()
                if (isValidPhone) {
                    onContinueClick(selectedCountryCode, phoneNumber)
                }
            },
        )
        Spacer(modifier = Modifier.height(spacing.authButtonTop))
        KvicklyButton(
            text = stringResource(R.string.continue_action),
            onClick = {
                if (isValidPhone) {
                    focusManager.clearFocus(force = true)
                    keyboardController?.hide()
                    onContinueClick(selectedCountryCode, phoneNumber)
                }
            },
            enabled = isValidPhone,
        )
        Spacer(modifier = Modifier.height(spacing.xl))
        KvicklyTextLink(
            text = stringResource(R.string.skip_action),
            onClick = {
                focusManager.clearFocus(force = true)
                keyboardController?.hide()
                onSkipClick()
            },
            modifier = Modifier.align(Alignment.End),
        )
    }

    if (showCountryPicker) {
        CountryPickerSheet(
            countries = countries,
            selectedDialCode = selectedCountryCode,
            onSelectCountry = { country ->
                selectedCountryCode = country.dialCode
                maxPhoneDigits = country.maxDigits
                phoneNumber = phoneNumber.take(country.maxDigits)
            },
            onDismiss = { showCountryPicker = false },
        )
    }
}
