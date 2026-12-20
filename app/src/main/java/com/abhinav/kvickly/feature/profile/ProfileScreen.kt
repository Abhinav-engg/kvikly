package com.abhinav.kvickly.feature.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.AuthBackground
import com.abhinav.kvickly.core.designsystem.components.KvicklyButton
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.auth.presentation.ActionDebouncer
import com.abhinav.kvickly.feature.profile.presentation.ProfileContentState
import com.abhinav.kvickly.feature.profile.presentation.ProfileEvent
import com.abhinav.kvickly.feature.profile.presentation.ProfileViewModel

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    onLoginClick: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnLoginClick by rememberUpdatedState(onLoginClick)
    val currentOnLoggedOut by rememberUpdatedState(onLoggedOut)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backDebouncer = remember { ActionDebouncer() }

    BackHandler(enabled = uiState.isLoggingOut) {}

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    ProfileEvent.NavigateToLogin -> currentOnLoginClick()
                    ProfileEvent.NavigateAfterLogout -> currentOnLoggedOut()
                    ProfileEvent.NavigateToLanguageSelection -> Unit
                    ProfileEvent.NavigateToAuth -> currentOnLoginClick()
                    is ProfileEvent.ShowMessage -> Unit
                }
            }
        }
    }

    AuthBackground(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = spacing.authContentMaxWidth)
                    .fillMaxSize(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.sm, vertical = spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    IconButton(
                        enabled = !uiState.isLoggingOut,
                        onClick = {
                            if (backDebouncer.canTrigger()) {
                                onBackClick()
                            }
                        },
                        modifier = Modifier.defaultMinSize(
                            minWidth = spacing.iconButtonMinSize,
                            minHeight = spacing.iconButtonMinSize,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back_action),
                            tint = colors.authTitle,
                            modifier = Modifier.size(spacing.topBarIconSize),
                        )
                    }
                    Text(
                        text = stringResource(R.string.profile_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.authTitle,
                        modifier = Modifier.weight(1f),
                    )
                }

                when (val content = uiState.content) {
                    ProfileContentState.Loading -> {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = colors.authIcon)
                        }
                    }

                    ProfileContentState.Guest -> {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = spacing.screenHorizontal, vertical = spacing.md),
                            verticalArrangement = Arrangement.spacedBy(spacing.lg),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_auth_profile),
                                contentDescription = null,
                                tint = colors.authIcon,
                                modifier = Modifier.size(spacing.profileAvatarSize),
                            )
                            Text(
                                text = stringResource(R.string.profile_guest_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.authTitle,
                            )
                            Text(
                                text = stringResource(R.string.profile_guest_message),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.authSubtitle,
                            )
                            Spacer(modifier = Modifier.height(spacing.sm))
                            KvicklyButton(
                                text = stringResource(R.string.login_action),
                                onClick = viewModel::onLoginClick,
                            )
                        }
                    }

                    is ProfileContentState.LoggedIn -> {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = spacing.screenHorizontal, vertical = spacing.md),
                            verticalArrangement = Arrangement.spacedBy(spacing.lg),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_auth_profile),
                                contentDescription = null,
                                tint = colors.authIcon,
                                modifier = Modifier.size(spacing.profileAvatarSize),
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.large)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(
                                        width = spacing.inputBorderWidth,
                                        color = MaterialTheme.colorScheme.outline,
                                        shape = MaterialTheme.shapes.large,
                                    )
                                    .padding(spacing.md),
                                verticalArrangement = Arrangement.spacedBy(spacing.md),
                            ) {
                                ProfileDetailRow(
                                    label = stringResource(R.string.profile_role_label),
                                    value = content.role.asString(),
                                )
                                HorizontalDivider(
                                    thickness = spacing.inputBorderWidth,
                                    color = MaterialTheme.colorScheme.outline,
                                )
                                ProfileDetailRow(
                                    label = stringResource(R.string.profile_phone_label),
                                    value = content.phone.asString(),
                                )
                                HorizontalDivider(
                                    thickness = spacing.inputBorderWidth,
                                    color = MaterialTheme.colorScheme.outline,
                                )
                                ProfileDetailRow(
                                    label = stringResource(R.string.profile_status_label),
                                    value = content.status.asString(),
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.screenHorizontal, vertical = spacing.md),
                        ) {
                            OutlinedButton(
                                onClick = viewModel::onLogoutClick,
                                enabled = !uiState.isLoggingOut,
                                shape = MaterialTheme.shapes.large,
                                border = BorderStroke(
                                    width = spacing.inputBorderWidth,
                                    color = MaterialTheme.colorScheme.outline,
                                ),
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
                        }
                    }
                }
            }
        }
    }

    if (uiState.showLogoutDialog) {
        LogoutConfirmDialog(
            onConfirm = viewModel::onConfirmLogout,
            onDismiss = viewModel::onDismissLogoutDialog,
        )
    }
}
