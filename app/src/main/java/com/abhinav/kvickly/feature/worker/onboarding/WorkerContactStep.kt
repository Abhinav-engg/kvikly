package com.abhinav.kvickly.feature.worker.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.KvicklyRequiredLabel
import com.abhinav.kvickly.core.designsystem.components.KvicklyTextField
import com.abhinav.kvickly.core.designsystem.components.PhoneNumberField
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingUiState

@Composable
internal fun WorkerContactStep(
    uiState: WorkerOnboardingUiState,
    onAlternateMobileChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onFieldFocusLost: (WorkerField) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val focusManager = LocalFocusManager.current
    val enabled = !uiState.isBusy
    val mobileError = uiState.fieldErrors[WorkerField.ALTERNATE_MOBILE]?.asString()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            KvicklyRequiredLabel(
                label = stringResource(R.string.worker_field_alternate_mobile_label),
                isRequired = true,
            )
            PhoneNumberField(
                phoneNumber = uiState.alternateMobileNumber,
                onPhoneNumberChange = onAlternateMobileChanged,
                placeholder = stringResource(R.string.worker_field_alternate_mobile_placeholder),
                enabled = enabled,
                isError = mobileError != null,
                leadingIconRes = R.drawable.ic_worker_phone,
                isCountryPickerEnabled = false,
                imeAction = ImeAction.Next,
                onDone = { focusManager.moveFocus(FocusDirection.Down) },
                onFocusLost = { onFieldFocusLost(WorkerField.ALTERNATE_MOBILE) },
            )
            if (mobileError != null) {
                Text(
                    text = mobileError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        KvicklyTextField(
            label = stringResource(R.string.worker_field_email_label),
            value = uiState.emailId,
            onValueChange = onEmailChanged,
            placeholder = stringResource(R.string.worker_field_email_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.EMAIL]?.asString(),
            enabled = enabled,
            leadingIconRes = R.drawable.ic_worker_mail,
            isRequired = true,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Done,
            onImeAction = { focusManager.clearFocus(force = true) },
            onFocusLost = { onFieldFocusLost(WorkerField.EMAIL) },
        )
    }
}
