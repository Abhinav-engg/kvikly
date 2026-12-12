package com.abhinav.kvickly.feature.onboarding.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.auth.presentation.ActionDebouncer

@Composable
internal fun OnboardingGetStartedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.kvicklyColors
    val spacing = MaterialTheme.spacing
    val shape = RoundedCornerShape(OnboardingConstants.PILL_CORNER_PERCENT)
    val debouncer = remember { ActionDebouncer() }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = spacing.onboardingGetStartedMinHeight)
            .clip(shape)
            .background(colors.onboardingGetStartedBackground)
            .border(
                width = spacing.inputBorderWidth,
                brush = colors.onboardingGetStartedBorderGradient,
                shape = shape,
            )
            .clickable(role = Role.Button) {
                if (debouncer.canTrigger()) {
                    onClick()
                }
            }
            .padding(
                horizontal = spacing.onboardingGetStartedHorizontalPadding,
                vertical = spacing.onboardingGetStartedVerticalPadding,
            ),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.onboarding_get_started),
            style = MaterialTheme.typography.titleMedium,
            color = colors.onboardingBodyText,
        )
        Icon(
            painter = painterResource(id = R.drawable.ic_arrow_forward),
            contentDescription = null,
            tint = colors.onboardingBodyText,
            modifier = Modifier.size(spacing.onboardingGetStartedArrowSize),
        )
    }
}
