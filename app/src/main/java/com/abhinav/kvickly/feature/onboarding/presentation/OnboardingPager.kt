package com.abhinav.kvickly.feature.onboarding.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
internal fun OnboardingPager(
    pagerState: PagerState,
    pages: List<OnboardingPage>,
    currentIndex: Int,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val pageStateDescription = stringResource(
        R.string.onboarding_page_state_description,
        currentIndex + OnboardingConstants.SINGLE_STEP,
        pages.size,
    )

    HorizontalPager(
        state = pagerState,
        modifier = modifier.semantics { stateDescription = pageStateDescription },
    ) { virtualPage ->
        val page = pages[onboardingPageIndex(virtualPage, pages.size)]
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            OnboardingSvgImage(
                rawRes = page.illustrationRes,
                contentDescription = stringResource(page.illustrationDescriptionRes),
                modifier = Modifier
                    .fillMaxSize()
                    .heightIn(max = spacing.onboardingIllustrationMaxHeight),
            )
        }
    }
}
