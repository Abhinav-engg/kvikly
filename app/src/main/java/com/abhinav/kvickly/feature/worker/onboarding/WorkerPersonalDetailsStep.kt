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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.KvicklyTextField
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.worker.WorkerConstants
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingUiState

@Composable
internal fun WorkerPersonalDetailsStep(
    uiState: WorkerOnboardingUiState,
    onNameChanged: (String) -> Unit,
    onGenderSelected: (WorkerGender) -> Unit,
    onDateOfBirthChanged: (String) -> Unit,
    onAlternateMobileChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onBioChanged: (String) -> Unit,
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
            label = stringResource(R.string.profile_name_label),
            value = uiState.name,
            onValueChange = onNameChanged,
            placeholder = stringResource(R.string.worker_field_name_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.NAME]?.asString(),
            enabled = enabled,
            capitalization = KeyboardCapitalization.Words,
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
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
            value = uiState.dateOfBirth,
            onValueChange = {},
            placeholder = stringResource(R.string.worker_field_dob_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.DATE_OF_BIRTH]?.asString(),
            enabled = enabled,
            readOnly = true,
            onClick = { showDobDialog = true },
        )
        KvicklyTextField(
            label = stringResource(
                R.string.worker_field_optional_label,
                stringResource(R.string.profile_alternate_mobile_label),
            ),
            value = uiState.alternateMobileNumber,
            onValueChange = onAlternateMobileChanged,
            placeholder = stringResource(R.string.worker_field_alternate_mobile_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.ALTERNATE_MOBILE]?.asString(),
            enabled = enabled,
            keyboardType = KeyboardType.Phone,
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            onFocusLost = { onFieldFocusLost(WorkerField.ALTERNATE_MOBILE) },
        )
        KvicklyTextField(
            label = stringResource(
                R.string.worker_field_optional_label,
                stringResource(R.string.profile_email_label),
            ),
            value = uiState.emailId,
            onValueChange = onEmailChanged,
            placeholder = stringResource(R.string.worker_field_email_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.EMAIL]?.asString(),
            enabled = enabled,
            keyboardType = KeyboardType.Email,
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            onFocusLost = { onFieldFocusLost(WorkerField.EMAIL) },
        )
        KvicklyTextField(
            label = stringResource(
                R.string.worker_field_optional_label,
                stringResource(R.string.profile_bio_label),
            ),
            value = uiState.bio,
            onValueChange = onBioChanged,
            placeholder = stringResource(R.string.worker_field_bio_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.BIO]?.asString(),
            supportingText = stringResource(
                R.string.worker_bio_counter_format,
                uiState.bio.length,
                WorkerConstants.MAX_BIO_LENGTH,
            ),
            enabled = enabled,
            singleLine = false,
            minHeight = spacing.workerBioMinHeight,
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
            onImeAction = { focusManager.clearFocus(force = true) },
            onFocusLost = { onFieldFocusLost(WorkerField.BIO) },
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
