package com.abhinav.kvickly.feature.worker.onboarding

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import coil.compose.AsyncImage
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.AuthNoticeBanner
import com.abhinav.kvickly.core.designsystem.components.KvicklyOutlinedButton
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingUiState

@Composable
internal fun WorkerPhotoStep(
    uiState: WorkerOnboardingUiState,
    onPhotoSelected: (String?) -> Unit,
    onUploadPhotoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors
    val photoModel = uiState.selectedPhotoUri ?: uiState.uploadedPhotoUrl
    val isUploaded = !uiState.uploadedPhotoUrl.isNullOrBlank()
    val errorMessage = uiState.fieldErrors[WorkerField.PROFILE_PICTURE]?.asString()
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onPhotoSelected(uri.toString())
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(spacing.workerPhotoPreviewSize)
                .clip(CircleShape)
                .background(colors.roleCardSelectedBackground)
                .border(
                    width = if (isUploaded) {
                        spacing.inputFocusedBorderWidth
                    } else {
                        spacing.inputBorderWidth
                    },
                    color = if (isUploaded) {
                        colors.inputFocusedBorder
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (photoModel != null) {
                AsyncImage(
                    model = photoModel,
                    contentDescription = stringResource(R.string.worker_photo_preview_description),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.ic_auth_profile),
                    contentDescription = null,
                    tint = colors.authIcon,
                    modifier = Modifier.size(spacing.profileAvatarSize),
                )
            }
        }
        Text(
            text = stringResource(R.string.worker_photo_requirements_hint),
            style = MaterialTheme.typography.bodySmall,
            color = colors.authSubtitle,
            textAlign = TextAlign.Center,
        )
        if (isUploaded) {
            Text(
                text = stringResource(R.string.worker_photo_uploaded_badge),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onNoticeBanner,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .background(colors.noticeBannerBackground)
                    .padding(
                        horizontal = spacing.bannerHorizontalPadding,
                        vertical = spacing.xs,
                    ),
            )
        } else if (photoModel != null) {
            AuthNoticeBanner(message = stringResource(R.string.worker_photo_pending_upload_hint))
        }
        if (errorMessage != null) {
            AuthNoticeBanner(message = errorMessage, isError = true)
        }
        KvicklyOutlinedButton(
            text = stringResource(
                if (photoModel == null) {
                    R.string.worker_photo_choose_action
                } else {
                    R.string.worker_photo_change_action
                },
            ),
            onClick = {
                photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            enabled = !uiState.isBusy,
        )
        if (photoModel != null && !isUploaded) {
            KvicklyOutlinedButton(
                text = stringResource(R.string.worker_onboarding_upload_photo_action),
                onClick = onUploadPhotoClick,
                enabled = !uiState.isBusy,
                isLoading = uiState.isUploadingPhoto,
            )
        }
    }
}
