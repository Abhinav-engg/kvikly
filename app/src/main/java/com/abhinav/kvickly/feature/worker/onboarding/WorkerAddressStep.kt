package com.abhinav.kvickly.feature.worker.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.KvicklyTextField
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingUiState

@Composable
internal fun WorkerAddressStep(
    uiState: WorkerOnboardingUiState,
    onAddressChanged: (String) -> Unit,
    onPincodeChanged: (String) -> Unit,
    onCityChanged: (String) -> Unit,
    onStateChanged: (String) -> Unit,
    onServiceAreaChanged: (String) -> Unit,
    onFieldFocusLost: (WorkerField) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val focusManager = LocalFocusManager.current
    val enabled = !uiState.isBusy

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        KvicklyTextField(
            label = stringResource(R.string.worker_field_address_label),
            value = uiState.address,
            onValueChange = onAddressChanged,
            placeholder = stringResource(R.string.worker_field_address_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.ADDRESS]?.asString(),
            enabled = enabled,
            singleLine = false,
            capitalization = KeyboardCapitalization.Sentences,
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            onFocusLost = { onFieldFocusLost(WorkerField.ADDRESS) },
        )
        KvicklyTextField(
            label = stringResource(R.string.worker_field_pincode_label),
            value = uiState.pincode,
            onValueChange = onPincodeChanged,
            placeholder = stringResource(R.string.worker_field_pincode_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.PINCODE]?.asString(),
            enabled = enabled,
            keyboardType = KeyboardType.Number,
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            onFocusLost = { onFieldFocusLost(WorkerField.PINCODE) },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            KvicklyTextField(
                label = stringResource(R.string.worker_field_city_label),
                value = uiState.city,
                onValueChange = onCityChanged,
                placeholder = stringResource(R.string.worker_field_city_placeholder),
                errorMessage = uiState.fieldErrors[WorkerField.CITY]?.asString(),
                enabled = enabled,
                capitalization = KeyboardCapitalization.Words,
                onImeAction = { focusManager.moveFocus(FocusDirection.Right) },
                onFocusLost = { onFieldFocusLost(WorkerField.CITY) },
                modifier = Modifier.weight(DesignSystemConstants.FULL_WEIGHT),
            )
            KvicklyTextField(
                label = stringResource(R.string.worker_field_state_label),
                value = uiState.state,
                onValueChange = onStateChanged,
                placeholder = stringResource(R.string.worker_field_state_placeholder),
                errorMessage = uiState.fieldErrors[WorkerField.STATE]?.asString(),
                enabled = enabled,
                capitalization = KeyboardCapitalization.Words,
                onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                onFocusLost = { onFieldFocusLost(WorkerField.STATE) },
                modifier = Modifier.weight(DesignSystemConstants.FULL_WEIGHT),
            )
        }
        KvicklyTextField(
            label = stringResource(
                R.string.worker_field_optional_label,
                stringResource(R.string.profile_service_area_label),
            ),
            value = uiState.serviceArea,
            onValueChange = onServiceAreaChanged,
            placeholder = stringResource(R.string.worker_field_service_area_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.SERVICE_AREA]?.asString(),
            enabled = enabled,
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
            onImeAction = { focusManager.clearFocus(force = true) },
            onFocusLost = { onFieldFocusLost(WorkerField.SERVICE_AREA) },
        )
    }
}
