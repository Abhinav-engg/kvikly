package com.abhinav.kvickly.feature.worker.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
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
import com.abhinav.kvickly.core.designsystem.components.OfflineBanner
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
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
    val colors = MaterialTheme.kvicklyColors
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

    val isLastStep = uiState.currentStep == WorkerOnboardingStep.REVIEW_AND_SUBMIT

    AuthScreenScaffold(modifier = modifier) {
        if (uiState.isOffline) {
            OfflineBanner()
            Spacer(modifier = Modifier.height(spacing.md))
        }
        AuthHeader(
            iconRes = R.drawable.ic_auth_role,
            title = stringResource(R.string.worker_onboarding_title),
            subtitle = stringResource(workerOnboardingStepSubtitle(uiState.currentStep)),
        )
        Spacer(modifier = Modifier.height(spacing.md))
        WorkerStepProgressBar(currentStep = uiState.currentStep)
        Spacer(modifier = Modifier.height(spacing.lg))
        Text(
            text = stringResource(workerOnboardingStepTitle(uiState.currentStep)),
            style = MaterialTheme.typography.titleLarge,
            color = colors.authTitle,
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
                WorkerOnboardingStep.PERSONAL_DETAILS -> WorkerPersonalDetailsStep(
                    uiState = uiState,
                    onNameChanged = viewModel::onNameChanged,
                    onGenderSelected = viewModel::onGenderSelected,
                    onDateOfBirthChanged = viewModel::onDateOfBirthChanged,
                    onAlternateMobileChanged = viewModel::onAlternateMobileChanged,
                    onEmailChanged = viewModel::onEmailChanged,
                    onBioChanged = viewModel::onBioChanged,
                    onFieldFocusLost = viewModel::onFieldFocusLost,
                )
                WorkerOnboardingStep.ADDRESS_AND_SERVICE_AREA -> WorkerAddressStep(
                    uiState = uiState,
                    onAddressChanged = viewModel::onAddressChanged,
                    onPincodeChanged = viewModel::onPincodeChanged,
                    onCityChanged = viewModel::onCityChanged,
                    onStateChanged = viewModel::onStateChanged,
                    onServiceAreaChanged = viewModel::onServiceAreaChanged,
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
        KvicklyButton(
            text = stringResource(
                if (isLastStep) {
                    R.string.worker_onboarding_submit_action
                } else {
                    R.string.worker_onboarding_next_action
                },
            ),
            onClick = if (isLastStep) viewModel::onSubmitClick else viewModel::onNextStepClick,
            enabled = if (isLastStep) uiState.canSubmit else !uiState.isBusy,
            isLoading = uiState.isSubmitting,
        )
        if (uiState.currentStep != WorkerOnboardingStep.PERSONAL_DETAILS) {
            Spacer(modifier = Modifier.height(spacing.sm))
            KvicklyOutlinedButton(
                text = stringResource(R.string.worker_onboarding_back_action),
                onClick = viewModel::onPreviousStepClick,
                enabled = uiState.canGoBack,
            )
        }
        Spacer(modifier = Modifier.height(spacing.md))
    }
}
