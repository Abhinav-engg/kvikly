package com.abhinav.kvickly.feature.onboarding.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import com.abhinav.kvickly.core.designsystem.components.AuthBackground
import com.abhinav.kvickly.core.designsystem.theme.spacing
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onGetStartedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pages = onboardingPages
    val spacing = MaterialTheme.spacing
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val virtualPageCount = remember(pages.size) {
        pages.size * OnboardingConstants.VIRTUAL_PAGE_MULTIPLIER
    }
    val initialPage = remember(pages.size, virtualPageCount) {
        onboardingInitialPage(pages.size, virtualPageCount)
    }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { virtualPageCount },
    )
    val currentIndex = onboardingPageIndex(pagerState.currentPage, pages.size)
    val currentPage = pages[currentIndex]

    val onPreviousClick: () -> Unit = {
        coroutineScope.launch {
            pagerState.animateScrollToPage(
                onboardingPreviousPage(pagerState.targetPage, virtualPageCount),
            )
        }
    }
    val onNextClick: () -> Unit = {
        coroutineScope.launch {
            pagerState.animateScrollToPage(
                onboardingNextPage(pagerState.targetPage, virtualPageCount),
            )
        }
    }

    AuthBackground(modifier = modifier) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center,
        ) {
            val isLandscape = maxWidth >= spacing.onboardingLandscapeWidthThreshold &&
                maxHeight < spacing.onboardingCompactHeightThreshold
            val useCompactScroll = maxHeight < spacing.onboardingCompactHeightThreshold ||
                density.fontScale > OnboardingConstants.LARGE_FONT_SCALE_THRESHOLD

            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = spacing.screenHorizontal, vertical = spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(spacing.lg),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OnboardingPager(
                        pagerState = pagerState,
                        pages = pages,
                        currentIndex = currentIndex,
                        modifier = Modifier
                            .weight(OnboardingConstants.LANDSCAPE_ILLUSTRATION_WEIGHT)
                            .fillMaxHeight(),
                    )
                    Column(
                        modifier = Modifier
                            .weight(OnboardingConstants.LANDSCAPE_CONTENT_WEIGHT)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(
                            spacing.md,
                            Alignment.CenterVertically,
                        ),
                    ) {
                        OnboardingTopBar(
                            iconRes = currentPage.iconRes,
                            onGetStartedClick = onGetStartedClick,
                        )
                        OnboardingFooter(
                            titleRes = currentPage.titleRes,
                            descriptionRes = currentPage.descriptionRes,
                        )
                        OnboardingPagerControls(
                            pageCount = pages.size,
                            currentIndex = currentIndex,
                            onPreviousClick = onPreviousClick,
                            onNextClick = onNextClick,
                        )
                    }
                }
            } else {
                val illustrationHeight = maxOf(
                    spacing.onboardingIllustrationMinHeight,
                    maxHeight * OnboardingConstants.COMPACT_ILLUSTRATION_HEIGHT_FRACTION,
                )
                val scrollModifier = if (useCompactScroll) {
                    Modifier.verticalScroll(rememberScrollState())
                } else {
                    Modifier
                }
                Column(
                    modifier = Modifier
                        .widthIn(max = spacing.onboardingContentMaxWidth)
                        .fillMaxSize()
                        .then(scrollModifier)
                        .padding(horizontal = spacing.screenHorizontal, vertical = spacing.md),
                ) {
                    OnboardingTopBar(
                        iconRes = currentPage.iconRes,
                        onGetStartedClick = onGetStartedClick,
                    )
                    OnboardingPager(
                        pagerState = pagerState,
                        pages = pages,
                        currentIndex = currentIndex,
                        modifier = if (useCompactScroll) {
                            Modifier
                                .fillMaxWidth()
                                .height(illustrationHeight)
                        } else {
                            Modifier
                                .fillMaxWidth()
                                .weight(OnboardingConstants.FULL_WEIGHT)
                        },
                    )
                    OnboardingPagerControls(
                        pageCount = pages.size,
                        currentIndex = currentIndex,
                        onPreviousClick = onPreviousClick,
                        onNextClick = onNextClick,
                    )
                    Spacer(modifier = Modifier.height(spacing.md))
                    OnboardingFooter(
                        titleRes = currentPage.titleRes,
                        descriptionRes = currentPage.descriptionRes,
                    )
                    Spacer(modifier = Modifier.height(spacing.onboardingCityBottomClearance))
                }
            }
        }
    }
}
