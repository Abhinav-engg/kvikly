package com.abhinav.kvickly.feature.worker.status

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.KvicklyDetailCard
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.profile.ProfileDetailRow
import com.abhinav.kvickly.feature.worker.domain.models.WorkerProfile

@Composable
internal fun WorkerVerificationStatusCard(
    profile: WorkerProfile,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors
    val notProvided = stringResource(R.string.worker_onboarding_not_provided)

    KvicklyDetailCard(modifier = modifier) {
        Text(
            text = stringResource(R.string.worker_status_profile_summary_title),
            style = MaterialTheme.typography.labelLarge,
            color = colors.authSubtitle,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            if (!profile.profilePictureUrl.isNullOrBlank()) {
                AsyncImage(
                    model = profile.profilePictureUrl,
                    contentDescription = stringResource(R.string.worker_status_photo_description),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(spacing.workerStatusPhotoSize)
                        .clip(CircleShape),
                )
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.ic_auth_profile),
                    contentDescription = null,
                    tint = colors.authIcon,
                    modifier = Modifier.size(spacing.workerStatusPhotoSize),
                )
            }
            Column(
                modifier = Modifier.weight(DesignSystemConstants.FULL_WEIGHT),
                verticalArrangement = Arrangement.spacedBy(spacing.xxs),
            ) {
                Text(
                    text = profile.name.ifBlank { notProvided },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.authTitle,
                )
                Text(
                    text = stringResource(
                        R.string.worker_status_location_format,
                        profile.city.ifBlank { notProvided },
                        profile.state.ifBlank { notProvided },
                        profile.pincode.ifBlank { notProvided },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.authSubtitle,
                )
            }
        }
        if (!profile.serviceArea.isNullOrBlank()) {
            HorizontalDivider(
                thickness = spacing.inputBorderWidth,
                color = MaterialTheme.colorScheme.outline,
            )
            ProfileDetailRow(
                label = stringResource(R.string.profile_service_area_label),
                value = profile.serviceArea,
            )
        }
    }
}
