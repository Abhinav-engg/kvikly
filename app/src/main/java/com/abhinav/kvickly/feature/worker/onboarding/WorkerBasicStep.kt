package com.abhinav.kvickly.feature.worker.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.KvicklyTextField
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.worker.domain.formatDisplayDate
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingUiState

@Composable
internal fun WorkerBasicStep(
    uiState: WorkerOnboardingUiState,
    onNameChanged: (String) -> Unit,
    onGenderSelected: (WorkerGender) -> Unit,
    onDateOfBirthChanged: (String) -> Unit,
    onFieldFocusLost: (WorkerField) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val focusManager = LocalFocusManager.current
    val enabled = !uiState.isBusy
    var showDobDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        KvicklyTextField(
            label = stringResource(R.string.worker_field_full_name_label),
            value = uiState.name,
            onValueChange = onNameChanged,
            placeholder = stringResource(R.string.worker_field_name_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.NAME]?.asString(),
            enabled = enabled,
            leadingIconRes = R.drawable.ic_worker_person,
            isRequired = true,
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Done,
            onImeAction = { focusManager.clearFocus(force = true) },
            onFocusLost = { onFieldFocusLost(WorkerField.NAME) },
        )
        WorkerGenderSelector(
            selectedGender = uiState.gender,
            onGenderSelected = onGenderSelected,
            errorMessage = uiState.fieldErrors[WorkerField.GENDER]?.asString(),
            enabled = enabled,
        )
        KvicklyTextField(
            label = stringResource(R.string.worker_field_dob_label),
            value = formatDisplayDate(uiState.dateOfBirth),
            onValueChange = {},
            placeholder = stringResource(R.string.worker_field_dob_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.DATE_OF_BIRTH]?.asString(),
            enabled = enabled,
            readOnly = true,
            leadingIconRes = R.drawable.ic_worker_calendar,
            trailingIconRes = R.drawable.ic_worker_calendar,
            isRequired = true,
            onClick = { showDobDialog = true },
        )
    }

    if (showDobDialog) {
        WorkerDateOfBirthDialog(
            initialDateRaw = uiState.dateOfBirth,
            onDateSelected = onDateOfBirthChanged,
            onDismiss = {
                showDobDialog = false
                onFieldFocusLost(WorkerField.DATE_OF_BIRTH)
            },
        )
    }
}
