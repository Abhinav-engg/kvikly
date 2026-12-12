package com.abhinav.kvickly.feature.onboarding.presentation

internal fun onboardingNextPage(currentPage: Int, totalPages: Int): Int {
    if (totalPages <= OnboardingConstants.ZERO_INDEX) return OnboardingConstants.ZERO_INDEX
    return (currentPage + OnboardingConstants.SINGLE_STEP) % totalPages
}
