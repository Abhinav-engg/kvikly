package com.abhinav.kvickly.feature.worker.verification

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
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
import com.abhinav.kvickly.core.designsystem.components.AuthNoticeBanner
import com.abhinav.kvickly.core.designsystem.components.AuthScreenScaffold
import com.abhinav.kvickly.core.designsystem.components.KvicklyLogo
import com.abhinav.kvickly.core.designsystem.components.OfflineBanner
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.auth.openSupportEmail
import com.abhinav.kvickly.feature.worker.presentation.verification.WorkerVerificationEvent
import com.abhinav.kvickly.feature.worker.presentation.verification.WorkerVerificationStep
import com.abhinav.kvickly.feature.worker.presentation.verification.WorkerVerificationViewModel

@Composable
fun WorkerVerificationScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToAuth: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WorkerVerificationViewModel = hiltViewModel(),
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnOnboarding by rememberUpdatedState(onNavigateToOnboarding)
    val currentOnHome by rememberUpdatedState(onNavigateToHome)
    val currentOnAuth by rememberUpdatedState(onNavigateToAuth)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val supportSubject = stringResource(R.string.support_email_subject)

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is WorkerVerificationEvent.OpenBrowser -> {
                        if (openVerificationUrl(context, event.url)) {
                            viewModel.onBrowserLaunched()
                        } else {
                            viewModel.onBrowserUnavailable()
                        }
                    }
                    WorkerVerificationEvent.NavigateToHome -> currentOnHome()
                    WorkerVerificationEvent.NavigateToOnboarding -> currentOnOnboarding()
                    WorkerVerificationEvent.NavigateToAuth -> currentOnAuth()
                    WorkerVerificationEvent.OpenSupportEmail -> {
                        if (!openSupportEmail(context, supportSubject)) {
                            viewModel.onSupportUnavailable()
                        }
                    }
                }
            }
        }
    }

    AuthScreenScaffold(modifier = modifier) {
        KvicklyLogo()
        Spacer(modifier = Modifier.height(spacing.md))
        if (uiState.isOffline) {
            OfflineBanner()
            Spacer(modifier = Modifier.height(spacing.md))
        }
        uiState.feedbackMessage?.let { feedback ->
            AuthNoticeBanner(
                message = feedback.asString(),
                isError = uiState.isErrorFeedback,
            )
            Spacer(modifier = Modifier.height(spacing.md))
        }
        when (uiState.step) {
            WorkerVerificationStep.LOADING -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = spacing.xl),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = colors.authIcon)
            }
            WorkerVerificationStep.INTRO -> VerificationIntroStep(
                onVerifyClick = viewModel::onStartVerificationClick,
                onSkipClick = viewModel::onSkipClick,
                enabled = !uiState.isBusy,
            )
            WorkerVerificationStep.CONSENT -> VerificationConsentStep(
                consentAccepted = uiState.consentAccepted,
                enabled = !uiState.isBusy,
                onConsentChanged = viewModel::onConsentChanged,
                onBackClick = viewModel::onBackFromConsentClick,
                onContinueClick = viewModel::onContinueToDigiLockerClick,
            )
            WorkerVerificationStep.REDIRECTING -> VerificationRedirectingStep()
            WorkerVerificationStep.VERIFYING -> VerificationCheckingStep()
            WorkerVerificationStep.VERIFIED -> VerificationSuccessStep(
                maskedAadhaar = uiState.attempt?.maskedAadhaar,
                onContinueClick = viewModel::onContinueToDashboardClick,
            )
            WorkerVerificationStep.PENDING -> VerificationPendingStep(
                isRefreshing = uiState.isRefreshing,
                hasLaunchUrl = !uiState.activeLaunchUrl.isNullOrBlank(),
                onResumeBrowserClick = viewModel::onResumeBrowserClick,
                onCheckStatusClick = viewModel::onCheckStatusClick,
                onRetryClick = viewModel::onRetryClick,
            )
            WorkerVerificationStep.MANUAL_REVIEW -> VerificationFailedStep(
                title = stringResource(R.string.worker_verify_manual_review_title),
                subtitle = stringResource(R.string.worker_verify_manual_review_subtitle),
                reason = uiState.failureReason?.takeIf { it.isNotBlank() }
                    ?: stringResource(R.string.worker_verify_failed_default_reason),
                onRetryClick = viewModel::onRetryClick,
                onContactSupportClick = viewModel::onContactSupportClick,
            )
            WorkerVerificationStep.FAILED -> VerificationFailedStep(
                title = stringResource(R.string.worker_verify_failed_title),
                subtitle = stringResource(R.string.worker_verify_failed_subtitle),
                reason = uiState.failureReason?.takeIf { it.isNotBlank() }
                    ?: stringResource(R.string.worker_verify_failed_default_reason),
                onRetryClick = viewModel::onRetryClick,
                onContactSupportClick = viewModel::onContactSupportClick,
            )
        }
        Spacer(modifier = Modifier.height(spacing.onboardingCityBottomClearance))
    }
}
