package com.abhinav.kvickly.feature.onboarding.presentation

internal fun onboardingPageIndex(page: Int, pageCount: Int): Int {
    if (pageCount <= OnboardingConstants.ZERO_INDEX) return OnboardingConstants.ZERO_INDEX
    return Math.floorMod(page, pageCount)
}
