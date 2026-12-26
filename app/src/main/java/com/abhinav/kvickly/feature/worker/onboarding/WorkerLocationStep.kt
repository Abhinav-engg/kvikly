package com.abhinav.kvickly.feature.worker.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingUiState

@Composable
internal fun WorkerLocationStep(
    uiState: WorkerOnboardingUiState,
    onHouseNumberChanged: (String) -> Unit,
    onLocalityChanged: (String) -> Unit,
    onCityChanged: (String) -> Unit,
    onStateChanged: (String) -> Unit,
    onPincodeChanged: (String) -> Unit,
    onFieldFocusLost: (WorkerField) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val focusManager = LocalFocusManager.current
    val enabled = !uiState.isBusy
    val houseNumberError = (uiState.fieldErrors[WorkerField.HOUSE_NUMBER]
        ?: uiState.fieldErrors[WorkerField.ADDRESS])?.asString()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        KvicklyTextField(
            label = stringResource(R.string.worker_field_house_number_label),
            value = uiState.houseNumber,
            onValueChange = onHouseNumberChanged,
            placeholder = stringResource(R.string.worker_field_house_number_placeholder),
            errorMessage = houseNumberError,
            enabled = enabled,
            leadingIconRes = R.drawable.ic_worker_home,
            isRequired = true,
            capitalization = KeyboardCapitalization.Sentences,
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            onFocusLost = { onFieldFocusLost(WorkerField.HOUSE_NUMBER) },
        )
        KvicklyTextField(
            label = stringResource(R.string.worker_field_locality_label),
            value = uiState.locality,
            onValueChange = onLocalityChanged,
            placeholder = stringResource(R.string.worker_field_locality_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.LOCALITY]?.asString(),
            enabled = enabled,
            leadingIconRes = R.drawable.ic_worker_map,
            isRequired = true,
            capitalization = KeyboardCapitalization.Words,
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            onFocusLost = { onFieldFocusLost(WorkerField.LOCALITY) },
        )
        KvicklyTextField(
            label = stringResource(R.string.worker_field_city_label),
            value = uiState.city,
            onValueChange = onCityChanged,
            placeholder = stringResource(R.string.worker_field_city_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.CITY]?.asString(),
            enabled = enabled,
            leadingIconRes = R.drawable.ic_worker_city,
            isRequired = true,
            capitalization = KeyboardCapitalization.Words,
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            onFocusLost = { onFieldFocusLost(WorkerField.CITY) },
        )
        KvicklyTextField(
            label = stringResource(R.string.worker_field_state_label),
            value = uiState.state,
            onValueChange = onStateChanged,
            placeholder = stringResource(R.string.worker_field_state_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.STATE]?.asString(),
            enabled = enabled,
            leadingIconRes = R.drawable.ic_worker_location,
            isRequired = true,
            capitalization = KeyboardCapitalization.Words,
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            onFocusLost = { onFieldFocusLost(WorkerField.STATE) },
        )
        KvicklyTextField(
            label = stringResource(R.string.worker_field_pincode_label),
            value = uiState.pincode,
            onValueChange = onPincodeChanged,
            placeholder = stringResource(R.string.worker_field_pincode_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.PINCODE]?.asString(),
            enabled = enabled,
            leadingIconRes = R.drawable.ic_worker_pincode,
            isRequired = true,
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
            onImeAction = { focusManager.clearFocus(force = true) },
            onFocusLost = { onFieldFocusLost(WorkerField.PINCODE) },
        )
    }
}
