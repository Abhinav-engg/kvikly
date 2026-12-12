package com.abhinav.kvickly.feature.onboarding.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abhinav.kvickly.R

@Composable
internal fun OnboardingPagerControls(
    pageCount: Int,
    currentIndex: Int,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OnboardingArrowButton(
            iconRes = R.drawable.ic_arrow_back,
            contentDescription = stringResource(R.string.onboarding_previous_content_description),
            onClick = onPreviousClick,
        )
        OnboardingPageIndicator(
            pageCount = pageCount,
            currentIndex = currentIndex,
        )
        OnboardingArrowButton(
            iconRes = R.drawable.ic_arrow_forward,
            contentDescription = stringResource(R.string.onboarding_next_content_description),
            onClick = onNextClick,
        )
    }
}
