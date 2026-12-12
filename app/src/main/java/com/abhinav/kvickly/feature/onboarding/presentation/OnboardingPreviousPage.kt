package com.abhinav.kvickly.feature.onboarding.presentation

internal fun onboardingPreviousPage(currentPage: Int, totalPages: Int): Int {
    if (totalPages <= OnboardingConstants.ZERO_INDEX) return OnboardingConstants.ZERO_INDEX
    return Math.floorMod(currentPage - OnboardingConstants.SINGLE_STEP, totalPages)
}
