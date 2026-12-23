package com.abhinav.kvickly.feature.worker.status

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
import com.abhinav.kvickly.core.designsystem.components.AuthHeader
import com.abhinav.kvickly.core.designsystem.components.AuthNoticeBanner
import com.abhinav.kvickly.core.designsystem.components.AuthScreenScaffold
import com.abhinav.kvickly.core.designsystem.components.KvicklyButton
import com.abhinav.kvickly.core.designsystem.components.KvicklyOutlinedButton
import com.abhinav.kvickly.core.designsystem.components.KvicklyTextLink
import com.abhinav.kvickly.core.designsystem.components.OfflineBanner
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.auth.openSupportEmail
import com.abhinav.kvickly.feature.worker.domain.models.WorkerVerificationStatus
import com.abhinav.kvickly.feature.worker.presentation.status.WorkerVerificationStatusEvent
import com.abhinav.kvickly.feature.worker.presentation.status.WorkerVerificationStatusViewModel

@Composable
fun WorkerVerificationStatusScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToAuth: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WorkerVerificationStatusViewModel = hiltViewModel(),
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
                    WorkerVerificationStatusEvent.NavigateToOnboarding -> currentOnOnboarding()
                    WorkerVerificationStatusEvent.NavigateToHome -> currentOnHome()
                    WorkerVerificationStatusEvent.NavigateToAuth -> currentOnAuth()
                    WorkerVerificationStatusEvent.OpenSupportEmail -> {
                        if (!openSupportEmail(context, supportSubject)) {
                            viewModel.onSupportUnavailable()
                        }
                    }
                }
            }
        }
    }

    AuthScreenScaffold(modifier = modifier) {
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
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = spacing.xl),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = colors.authIcon)
            }
            return@AuthScreenScaffold
        }
        AuthHeader(
            iconRes = workerVerificationStatusIcon(uiState.status),
            title = stringResource(workerVerificationStatusTitle(uiState.status)),
            subtitle = stringResource(workerVerificationStatusMessage(uiState.status)),
        )
        uiState.profile?.let { profile ->
            Spacer(modifier = Modifier.height(spacing.lg))
            WorkerVerificationStatusCard(profile = profile)
        }
        Spacer(modifier = Modifier.height(spacing.authButtonTop))
        when (uiState.status) {
            WorkerVerificationStatus.NOT_STARTED -> KvicklyButton(
                text = stringResource(R.string.worker_status_complete_profile_action),
                onClick = viewModel::onCompleteProfileClick,
                enabled = !uiState.isBusy,
            )
            WorkerVerificationStatus.VERIFIED -> KvicklyButton(
                text = stringResource(R.string.worker_status_continue_home_action),
                onClick = viewModel::onContinueToHomeClick,
                enabled = !uiState.isBusy,
            )
            WorkerVerificationStatus.PENDING -> KvicklyButton(
                text = stringResource(R.string.worker_status_refresh_action),
                onClick = viewModel::onRefreshClick,
                enabled = !uiState.isBusy,
                isLoading = uiState.isRefreshing,
            )
            WorkerVerificationStatus.REJECTED -> KvicklyButton(
                text = stringResource(R.string.contact_support_action),
                onClick = viewModel::onContactSupportClick,
                enabled = !uiState.isBusy,
            )
        }
        Spacer(modifier = Modifier.height(spacing.md))
        KvicklyOutlinedButton(
            text = stringResource(R.string.logout_action),
            onClick = viewModel::onLogoutClick,
            enabled = !uiState.isBusy,
            isLoading = uiState.isLoggingOut,
        )
        if (uiState.status != WorkerVerificationStatus.REJECTED) {
            Spacer(modifier = Modifier.height(spacing.xl))
            KvicklyTextLink(
                text = stringResource(R.string.contact_support_action),
                onClick = viewModel::onContactSupportClick,
                enabled = !uiState.isBusy,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(vertical = spacing.xs),
            )
        }
    }
}
