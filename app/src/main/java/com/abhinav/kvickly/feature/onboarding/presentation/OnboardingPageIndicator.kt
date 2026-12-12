package com.abhinav.kvickly.feature.onboarding.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
internal fun OnboardingPageIndicator(
    pageCount: Int,
    currentIndex: Int,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.kvicklyColors
    val spacing = MaterialTheme.spacing
    val stateDescriptionText = stringResource(
        R.string.onboarding_page_state_description,
        currentIndex + OnboardingConstants.SINGLE_STEP,
        pageCount,
    )

    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = stateDescriptionText
        },
        horizontalArrangement = Arrangement.spacedBy(spacing.onboardingDotSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val isSelected = index == currentIndex
            val dotWidth by animateDpAsState(
                targetValue = if (isSelected) {
                    spacing.onboardingDotActiveWidth
                } else {
                    spacing.onboardingDotInactiveWidth
                },
            )
            val dotColor by animateColorAsState(
                targetValue = if (isSelected) {
                    colors.onboardingDotActive
                } else {
                    colors.onboardingDotInactive
                },
            )
            Box(
                modifier = Modifier
                    .width(dotWidth)
                    .height(spacing.onboardingDotHeight)
                    .clip(CircleShape)
                    .background(dotColor),
            )
        }
    }
}
