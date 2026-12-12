package com.abhinav.kvickly.feature.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.AuthHeader
import com.abhinav.kvickly.core.designsystem.components.AuthScreenScaffold
import com.abhinav.kvickly.core.designsystem.components.KvicklyButton
import com.abhinav.kvickly.core.designsystem.components.KvicklyTextLink
import com.abhinav.kvickly.core.designsystem.components.RoleOptionCard
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import com.abhinav.kvickly.feature.auth.presentation.RoleSelectionEvent
import com.abhinav.kvickly.feature.auth.presentation.RoleSelectionViewModel

@Composable
fun RoleSelectionScreen(
    onContinueToPhone: (UserRole) -> Unit,
    onContinuePostLogin: () -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPostLogin: Boolean = false,
    fromGuestProfile: Boolean = false,
    viewModel: RoleSelectionViewModel = hiltViewModel(),
) {
    val spacing = MaterialTheme.spacing
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnContinueToPhone by rememberUpdatedState(onContinueToPhone)
    val currentOnContinuePostLogin by rememberUpdatedState(onContinuePostLogin)
    val currentOnSkipClick by rememberUpdatedState(onSkipClick)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(isPostLogin) {
        viewModel.setPostLogin(isPostLogin)
    }

    LaunchedEffect(fromGuestProfile) {
        viewModel.setFromGuestProfile(fromGuestProfile)
    }

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is RoleSelectionEvent.NavigateToPhone -> currentOnContinueToPhone(event.role)
                    RoleSelectionEvent.NavigateToPostLoginNext -> currentOnContinuePostLogin()
                    RoleSelectionEvent.NavigateToGuestHome -> currentOnSkipClick()
                }
            }
        }
    }

    AuthScreenScaffold(modifier = modifier) {
        AuthHeader(
            iconRes = R.drawable.ic_auth_role,
            title = stringResource(R.string.role_selection_title),
            subtitle = stringResource(
                if (isPostLogin) {
                    R.string.role_selection_post_login_subtitle
                } else {
                    R.string.role_selection_subtitle
                },
            ),
        )
        Spacer(modifier = Modifier.height(spacing.lg))
        RoleOptionCard(
            title = stringResource(R.string.role_customer),
            description = stringResource(R.string.role_customer_description),
            selected = uiState.selectedRole == UserRole.CUSTOMER,
            enabled = !uiState.isSubmitting && !uiState.isSkipping,
            onClick = { viewModel.onRoleSelected(UserRole.CUSTOMER) },
        )
        Spacer(modifier = Modifier.height(spacing.md))
        RoleOptionCard(
            title = stringResource(R.string.role_worker),
            description = stringResource(R.string.role_worker_description),
            selected = uiState.selectedRole == UserRole.WORKER,
            enabled = !uiState.isSubmitting && !uiState.isSkipping,
            onClick = { viewModel.onRoleSelected(UserRole.WORKER) },
        )
        Spacer(modifier = Modifier.height(spacing.authButtonTop))
        KvicklyButton(
            text = stringResource(R.string.continue_action),
            onClick = viewModel::onContinueClick,
            enabled = uiState.canContinue,
            isLoading = uiState.isSubmitting,
        )
        if (!isPostLogin && !fromGuestProfile) {
            Spacer(modifier = Modifier.height(spacing.xl))
            KvicklyTextLink(
                text = stringResource(R.string.skip_action),
                onClick = viewModel::onSkipClick,
                enabled = !uiState.isSubmitting && !uiState.isSkipping,
                modifier = Modifier.align(Alignment.End),
            )
        }
    }
}
