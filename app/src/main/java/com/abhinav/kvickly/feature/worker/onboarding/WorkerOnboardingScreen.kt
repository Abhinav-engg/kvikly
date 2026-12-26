package com.abhinav.kvickly.feature.worker.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.AuthHeader
import com.abhinav.kvickly.core.designsystem.components.AuthNoticeBanner
import com.abhinav.kvickly.core.designsystem.components.AuthScreenScaffold
import com.abhinav.kvickly.core.designsystem.components.KvicklyButton
import com.abhinav.kvickly.core.designsystem.components.KvicklyOutlinedButton
import com.abhinav.kvickly.core.designsystem.components.KvicklySectionHeader
import com.abhinav.kvickly.core.designsystem.components.KvicklyTextLink
import com.abhinav.kvickly.core.designsystem.components.OfflineBanner
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingEvent
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingStep
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingViewModel

@Composable
fun WorkerOnboardingScreen(
    onNavigateToVerificationStatus: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToAuth: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WorkerOnboardingViewModel = hiltViewModel(),
) {
    val spacing = MaterialTheme.spacing
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnVerificationStatus by rememberUpdatedState(onNavigateToVerificationStatus)
    val currentOnHome by rememberUpdatedState(onNavigateToHome)
    val currentOnAuth by rememberUpdatedState(onNavigateToAuth)
    val currentOnShowMessage by rememberUpdatedState(onShowMessage)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.canGoBack) {
        viewModel.onPreviousStepClick()
    }

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    WorkerOnboardingEvent.NavigateToVerificationStatus -> currentOnVerificationStatus()
                    WorkerOnboardingEvent.NavigateToHome -> currentOnHome()
                    WorkerOnboardingEvent.NavigateToAuth -> currentOnAuth()
                    is WorkerOnboardingEvent.ShowMessage ->
                        currentOnShowMessage(event.message.resolve(context))
                }
            }
        }
    }

    val isFirstStep = uiState.currentStep == WorkerOnboardingStep.BASIC
    val isLastStep = uiState.currentStep == WorkerOnboardingStep.REVIEW_AND_SUBMIT
    val sectionDescription = workerOnboardingStepDescription(uiState.currentStep)?.let { stringResource(it) }

    AuthScreenScaffold(modifier = modifier) {
        if (uiState.isOffline) {
            OfflineBanner()
            Spacer(modifier = Modifier.height(spacing.md))
        }
        AuthHeader(
            title = stringResource(R.string.worker_onboarding_title),
            subtitle = stringResource(R.string.worker_onboarding_personal_subtitle),
        )
        Spacer(modifier = Modifier.height(spacing.md))
        WorkerStepProgressBar(currentStep = uiState.currentStep)
        Spacer(modifier = Modifier.height(spacing.lg))
        KvicklySectionHeader(
            iconRes = workerOnboardingStepIcon(uiState.currentStep),
            title = stringResource(workerOnboardingStepTitle(uiState.currentStep)),
            description = sectionDescription,
        )
        Spacer(modifier = Modifier.height(spacing.md))
        uiState.bannerError?.let { error ->
            AuthNoticeBanner(message = error.asString(), isError = true)
            Spacer(modifier = Modifier.height(spacing.md))
        }
        AnimatedContent(
            targetState = uiState.currentStep,
            transitionSpec = {
                fadeIn(tween(DesignSystemConstants.STEP_ANIMATION_DURATION_MS)) togetherWith
                    fadeOut(tween(DesignSystemConstants.STEP_ANIMATION_DURATION_MS))
            },
            label = uiState.currentStep.name,
        ) { step ->
            when (step) {
                WorkerOnboardingStep.BASIC -> WorkerBasicStep(
                    uiState = uiState,
                    onNameChanged = viewModel::onNameChanged,
                    onGenderSelected = viewModel::onGenderSelected,
                    onDateOfBirthChanged = viewModel::onDateOfBirthChanged,
                    onFieldFocusLost = viewModel::onFieldFocusLost,
                )
                WorkerOnboardingStep.CONTACT -> WorkerContactStep(
                    uiState = uiState,
                    onAlternateMobileChanged = viewModel::onAlternateMobileChanged,
                    onEmailChanged = viewModel::onEmailChanged,
                    onFieldFocusLost = viewModel::onFieldFocusLost,
                )
                WorkerOnboardingStep.LOCATION -> WorkerLocationStep(
                    uiState = uiState,
                    onHouseNumberChanged = viewModel::onHouseNumberChanged,
                    onLocalityChanged = viewModel::onLocalityChanged,
                    onCityChanged = viewModel::onCityChanged,
                    onStateChanged = viewModel::onStateChanged,
                    onPincodeChanged = viewModel::onPincodeChanged,
                    onFieldFocusLost = viewModel::onFieldFocusLost,
                )
                WorkerOnboardingStep.WORK -> WorkerWorkStep(
                    uiState = uiState,
                    onJobRoleSelected = viewModel::onJobRoleSelected,
                    onExperienceSelected = viewModel::onExperienceSelected,
                    onAadhaarChanged = viewModel::onAadhaarChanged,
                    onFieldFocusLost = viewModel::onFieldFocusLost,
                )
                WorkerOnboardingStep.PHOTO -> WorkerPhotoStep(
                    uiState = uiState,
                    onPhotoSelected = viewModel::onPhotoSelected,
                    onUploadPhotoClick = viewModel::onUploadPhotoClick,
                )
                WorkerOnboardingStep.REVIEW_AND_SUBMIT -> WorkerReviewStep(uiState = uiState)
            }
        }
        Spacer(modifier = Modifier.height(spacing.lg))
        if (isFirstStep) {
            KvicklyButton(
                text = stringResource(R.string.worker_onboarding_next_action),
                onClick = viewModel::onNextStepClick,
                enabled = uiState.canContinue,
            )
            Spacer(modifier = Modifier.height(spacing.md))
            KvicklyTextLink(
                text = stringResource(R.string.skip_action),
                onClick = currentOnVerificationStatus,
                enabled = !uiState.isBusy,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(vertical = spacing.xs),
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KvicklyOutlinedButton(
                    text = stringResource(R.string.worker_onboarding_back_action),
                    onClick = viewModel::onPreviousStepClick,
                    enabled = uiState.canGoBack,
                    shape = CircleShape,
                    leadingIconRes = R.drawable.ic_worker_chevron_left,
                    contentPadding = PaddingValues(horizontal = spacing.sm, vertical = spacing.xs),
                    modifier = Modifier.weight(DesignSystemConstants.FULL_WEIGHT),
                )
                KvicklyButton(
                    text = stringResource(
                        if (isLastStep) {
                            R.string.worker_onboarding_submit_action
                        } else {
                            R.string.worker_onboarding_next_action
                        },
                    ),
                    onClick = if (isLastStep) viewModel::onSubmitClick else viewModel::onNextStepClick,
                    enabled = if (isLastStep) uiState.canSubmit else uiState.canContinue,
                    isLoading = uiState.isSubmitting,
                    modifier = Modifier.weight(DesignSystemConstants.CONTINUE_BUTTON_WEIGHT),
                )
            }
        }
        Spacer(modifier = Modifier.height(spacing.md))
    }
}
