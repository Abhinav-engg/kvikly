package com.abhinav.kvickly.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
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
import com.abhinav.kvickly.core.designsystem.components.KvicklyTextLink
import com.abhinav.kvickly.core.designsystem.components.OfflineBanner
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.auth.domain.models.AccountBlockReason
import com.abhinav.kvickly.feature.auth.presentation.AccountStatusEvent
import com.abhinav.kvickly.feature.auth.presentation.AccountStatusViewModel
import com.abhinav.kvickly.feature.auth.presentation.PostLoginDestination

@Composable
fun AccountStatusScreen(
    blockReason: AccountBlockReason,
    onLoggedOut: () -> Unit,
    onStatusResolved: (PostLoginDestination) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountStatusViewModel = hiltViewModel(),
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnLoggedOut by rememberUpdatedState(onLoggedOut)
    val currentOnStatusResolved by rememberUpdatedState(onStatusResolved)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val supportSubject = stringResource(R.string.support_email_subject)

    LaunchedEffect(blockReason) {
        viewModel.initialize(blockReason)
    }

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    AccountStatusEvent.NavigateToAuth -> currentOnLoggedOut()
                    AccountStatusEvent.OpenSupportEmail -> {
                        if (!openSupportEmail(context, supportSubject)) {
                            viewModel.onSupportUnavailable()
                        }
                    }
                    is AccountStatusEvent.NavigateAfterStatusRefresh ->
                        currentOnStatusResolved(event.destination)
                }
            }
        }
    }

    val isSuspended = uiState.reason == AccountBlockReason.SUSPENDED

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
        AuthHeader(
            iconRes = if (isSuspended) R.drawable.ic_account_suspended else R.drawable.ic_account_pending,
            title = stringResource(
                if (isSuspended) R.string.account_suspended_title else R.string.account_pending_title,
            ),
            subtitle = stringResource(
                if (isSuspended) R.string.auth_account_suspended else R.string.auth_worker_pending_verification,
            ),
        )
        Spacer(modifier = Modifier.height(spacing.authButtonTop))
        if (isSuspended) {
            KvicklyButton(
                text = stringResource(R.string.contact_support_action),
                onClick = viewModel::onContactSupportClick,
                enabled = !uiState.isBusy,
            )
        } else {
            KvicklyButton(
                text = stringResource(R.string.check_status_action),
                onClick = viewModel::onCheckStatusClick,
                enabled = !uiState.isBusy,
                isLoading = uiState.isCheckingStatus,
            )
        }
        Spacer(modifier = Modifier.height(spacing.md))
        OutlinedButton(
            onClick = viewModel::onLogoutClick,
            enabled = !uiState.isBusy,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(spacing.inputBorderWidth, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = spacing.buttonHeight),
        ) {
            if (uiState.isLoggingOut) {
                CircularProgressIndicator(
                    modifier = Modifier.size(spacing.buttonSpinnerSize),
                    color = colors.authTitle,
                    strokeWidth = spacing.spinnerStrokeWidth,
                )
            } else {
                Text(
                    text = stringResource(R.string.logout_action),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.authTitle,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = spacing.xxs),
                )
            }
        }
        if (!isSuspended) {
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
