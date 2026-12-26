package com.abhinav.kvickly.feature.worker.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.KvicklyDropdownField
import com.abhinav.kvickly.core.designsystem.components.KvicklyTextField
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.worker.domain.models.WorkerExperience
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.domain.models.WorkerJobRole
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingUiState

@Composable
internal fun WorkerWorkStep(
    uiState: WorkerOnboardingUiState,
    onJobRoleSelected: (WorkerJobRole) -> Unit,
    onExperienceSelected: (WorkerExperience) -> Unit,
    onAadhaarChanged: (String) -> Unit,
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
        KvicklyDropdownField(
            label = stringResource(R.string.worker_field_job_role_label),
            selectedOption = uiState.jobRole,
            options = WorkerJobRole.entries,
            optionLabel = { stringResource(workerJobRoleLabel(it)) },
            onOptionSelected = onJobRoleSelected,
            placeholder = stringResource(R.string.worker_field_job_role_placeholder),
            leadingIconRes = R.drawable.ic_worker_briefcase,
            isRequired = true,
            errorMessage = uiState.fieldErrors[WorkerField.JOB_ROLE]?.asString(),
            enabled = enabled,
            onDismissWithoutSelection = { onFieldFocusLost(WorkerField.JOB_ROLE) },
        )
        KvicklyDropdownField(
            label = stringResource(R.string.worker_field_experience_label),
            selectedOption = uiState.experience,
            options = WorkerExperience.entries,
            optionLabel = { stringResource(workerExperienceLabel(it)) },
            onOptionSelected = onExperienceSelected,
            placeholder = stringResource(R.string.worker_field_experience_placeholder),
            leadingIconRes = R.drawable.ic_worker_experience,
            isRequired = true,
            errorMessage = uiState.fieldErrors[WorkerField.EXPERIENCE]?.asString(),
            enabled = enabled,
            onDismissWithoutSelection = { onFieldFocusLost(WorkerField.EXPERIENCE) },
        )
        KvicklyTextField(
            label = stringResource(R.string.worker_field_aadhaar_label),
            value = uiState.aadhaarNumber,
            onValueChange = onAadhaarChanged,
            placeholder = stringResource(R.string.worker_field_aadhaar_placeholder),
            errorMessage = uiState.fieldErrors[WorkerField.AADHAAR]?.asString(),
            enabled = enabled,
            leadingIconRes = R.drawable.ic_worker_id_card,
            optionalSuffix = stringResource(R.string.worker_field_optional_suffix),
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
            onImeAction = { focusManager.clearFocus(force = true) },
            onFocusLost = { onFieldFocusLost(WorkerField.AADHAAR) },
        )
    }
}
