package com.abhinav.kvickly.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.AuthBackground
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.auth.presentation.ActionDebouncer

@Composable
fun HomeScreen(
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors
    val debouncer = remember { ActionDebouncer() }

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
                        .padding(horizontal = spacing.screenHorizontal, vertical = spacing.sm),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.home_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.authTitle,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            if (debouncer.canTrigger()) {
                                onProfileClick()
                            }
                        },
                        modifier = Modifier.defaultMinSize(
                            minWidth = spacing.iconButtonMinSize,
                            minHeight = spacing.iconButtonMinSize,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_auth_profile),
                            contentDescription = stringResource(R.string.profile_button_content_description),
                            tint = colors.authIcon,
                            modifier = Modifier.size(spacing.topBarIconSize),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = spacing.screenHorizontal, vertical = spacing.lg),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.home_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.authTitle,
                    )
                }
            }
        }
    }
}
