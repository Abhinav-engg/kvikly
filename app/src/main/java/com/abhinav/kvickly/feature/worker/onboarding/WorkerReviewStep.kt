package com.abhinav.kvickly.feature.worker.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.KvicklyDetailCard
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.profile.ProfileDetailRow
import com.abhinav.kvickly.feature.worker.domain.formatDisplayDate
import com.abhinav.kvickly.feature.worker.domain.maskAadhaarNumber
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingUiState

@Composable
internal fun WorkerReviewStep(
    uiState: WorkerOnboardingUiState,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors
    val notProvided = stringResource(R.string.worker_onboarding_not_provided)
    val photoModel = uiState.selectedPhotoUri ?: uiState.uploadedPhotoUrl
    val maskedSuffix = maskAadhaarNumber(uiState.aadhaarNumber)
    val aadhaarDisplay = if (maskedSuffix.isNotEmpty()) {
        stringResource(R.string.worker_aadhaar_masked_format, maskedSuffix)
    } else {
        notProvided
    }
    val phoneDisplay = if (uiState.alternateMobileNumber.isNotBlank()) {
        stringResource(
            R.string.profile_phone_value,
            stringResource(R.string.default_country_code),
            uiState.alternateMobileNumber,
        )
    } else {
        notProvided
    }
    val dividerColor = MaterialTheme.colorScheme.outline

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        KvicklyDetailCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                if (photoModel != null) {
                    AsyncImage(
                        model = photoModel,
                        contentDescription = stringResource(R.string.worker_photo_preview_description),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(spacing.workerReviewPhotoSize)
                            .clip(CircleShape),
                    )
                }
                Column(
                    modifier = Modifier.weight(DesignSystemConstants.FULL_WEIGHT),
                    verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                ) {
                    Text(
                        text = uiState.name.ifBlank { notProvided },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.authTitle,
                    )
                    Text(
                        text = uiState.gender?.let { stringResource(workerGenderLabel(it)) } ?: notProvided,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.authSubtitle,
                    )
                }
            }
            HorizontalDivider(thickness = spacing.inputBorderWidth, color = dividerColor)
            ProfileDetailRow(
                label = stringResource(R.string.worker_field_dob_label),
                value = formatDisplayDate(uiState.dateOfBirth).ifBlank { notProvided },
            )
            HorizontalDivider(thickness = spacing.inputBorderWidth, color = dividerColor)
            ProfileDetailRow(
                label = stringResource(R.string.worker_field_alternate_mobile_label),
                value = phoneDisplay,
            )
            HorizontalDivider(thickness = spacing.inputBorderWidth, color = dividerColor)
            ProfileDetailRow(
                label = stringResource(R.string.worker_field_email_label),
                value = uiState.emailId.ifBlank { notProvided },
            )
        }
        KvicklyDetailCard {
            ProfileDetailRow(
                label = stringResource(R.string.worker_field_house_number_label),
                value = uiState.houseNumber.ifBlank { notProvided },
            )
            HorizontalDivider(thickness = spacing.inputBorderWidth, color = dividerColor)
            ProfileDetailRow(
                label = stringResource(R.string.worker_field_locality_label),
                value = uiState.locality.ifBlank { notProvided },
            )
            HorizontalDivider(thickness = spacing.inputBorderWidth, color = dividerColor)
            ProfileDetailRow(
                label = stringResource(R.string.worker_field_city_label),
                value = uiState.city.ifBlank { notProvided },
            )
            HorizontalDivider(thickness = spacing.inputBorderWidth, color = dividerColor)
            ProfileDetailRow(
                label = stringResource(R.string.worker_field_state_label),
                value = uiState.state.ifBlank { notProvided },
            )
            HorizontalDivider(thickness = spacing.inputBorderWidth, color = dividerColor)
            ProfileDetailRow(
                label = stringResource(R.string.worker_field_pincode_label),
                value = uiState.pincode.ifBlank { notProvided },
            )
        }
        KvicklyDetailCard {
            ProfileDetailRow(
                label = stringResource(R.string.worker_field_job_role_label),
                value = uiState.jobRole?.let { stringResource(workerJobRoleLabel(it)) } ?: notProvided,
            )
            HorizontalDivider(thickness = spacing.inputBorderWidth, color = dividerColor)
            ProfileDetailRow(
                label = stringResource(R.string.worker_field_experience_label),
                value = uiState.experience?.let { stringResource(workerExperienceLabel(it)) } ?: notProvided,
            )
            HorizontalDivider(thickness = spacing.inputBorderWidth, color = dividerColor)
            ProfileDetailRow(
                label = stringResource(R.string.worker_field_aadhaar_label),
                value = aadhaarDisplay,
            )
        }
    }
}
