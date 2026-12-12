package com.abhinav.kvickly.feature.onboarding.presentation

internal fun onboardingInitialPage(pageCount: Int, totalPages: Int): Int {
    if (pageCount <= OnboardingConstants.ZERO_INDEX || totalPages <= OnboardingConstants.ZERO_INDEX) {
        return OnboardingConstants.ZERO_INDEX
    }
    val midpoint = totalPages / OnboardingConstants.HALF_DIVISOR
    return midpoint - (midpoint % pageCount)
}
