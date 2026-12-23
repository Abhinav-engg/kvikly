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
            HorizontalDivider(
                thickness = spacing.inputBorderWidth,
                color = MaterialTheme.colorScheme.outline,
            )
            ProfileDetailRow(
                label = stringResource(R.string.worker_field_dob_label),
                value = uiState.dateOfBirth.ifBlank { notProvided },
            )
            HorizontalDivider(
                thickness = spacing.inputBorderWidth,
                color = MaterialTheme.colorScheme.outline,
            )
            ProfileDetailRow(
                label = stringResource(R.string.profile_alternate_mobile_label),
                value = uiState.alternateMobileNumber.ifBlank { notProvided },
            )
            HorizontalDivider(
                thickness = spacing.inputBorderWidth,
                color = MaterialTheme.colorScheme.outline,
            )
            ProfileDetailRow(
                label = stringResource(R.string.profile_email_label),
                value = uiState.emailId.ifBlank { notProvided },
            )
            HorizontalDivider(
                thickness = spacing.inputBorderWidth,
                color = MaterialTheme.colorScheme.outline,
            )
            ProfileDetailRow(
                label = stringResource(R.string.profile_bio_label),
                value = uiState.bio.ifBlank { notProvided },
            )
        }
        KvicklyDetailCard {
            ProfileDetailRow(
                label = stringResource(R.string.worker_field_address_label),
                value = uiState.address.ifBlank { notProvided },
            )
            HorizontalDivider(
                thickness = spacing.inputBorderWidth,
                color = MaterialTheme.colorScheme.outline,
            )
            ProfileDetailRow(
                label = stringResource(R.string.worker_status_location_label),
                value = stringResource(
                    R.string.worker_status_location_format,
                    uiState.city.ifBlank { notProvided },
                    uiState.state.ifBlank { notProvided },
                    uiState.pincode.ifBlank { notProvided },
                ),
            )
            HorizontalDivider(
                thickness = spacing.inputBorderWidth,
                color = MaterialTheme.colorScheme.outline,
            )
            ProfileDetailRow(
                label = stringResource(R.string.profile_service_area_label),
                value = uiState.serviceArea.ifBlank { notProvided },
            )
        }
    }
}
