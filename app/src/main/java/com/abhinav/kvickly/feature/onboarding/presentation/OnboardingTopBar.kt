package com.abhinav.kvickly.feature.onboarding.presentation

import androidx.annotation.RawRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
internal fun OnboardingTopBar(
    @RawRes iconRes: Int,
    onGetStartedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Crossfade(targetState = iconRes) { currentIconRes ->
            OnboardingSvgImage(
                rawRes = currentIconRes,
                contentDescription = null,
                modifier = Modifier.size(spacing.onboardingIconSize),
            )
        }
        OnboardingGetStartedButton(onClick = onGetStartedClick)
    }
}
