package com.abhinav.kvickly.feature.onboarding.presentation

import com.abhinav.kvickly.R

internal val onboardingPages: List<OnboardingPage> = listOf(
    OnboardingPage(
        iconRes = R.raw.onboarding_icon_1,
        illustrationRes = R.raw.onboarding_1,
        illustrationDescriptionRes = R.string.onboarding_plumbing_illustration_description,
        titleRes = R.string.onboarding_got_you,
        descriptionRes = R.string.onboarding_plumbing_description,
    ),
    OnboardingPage(
        iconRes = R.raw.onboarding_icon_2,
        illustrationRes = R.raw.onboarding_2,
        illustrationDescriptionRes = R.string.onboarding_repair_illustration_description,
        titleRes = R.string.onboarding_got_you,
        descriptionRes = R.string.onboarding_repair_description,
    ),
    OnboardingPage(
        iconRes = R.raw.onboarding_icon_3,
        illustrationRes = R.raw.onboarding_3,
        illustrationDescriptionRes = R.string.onboarding_cleaning_illustration_description,
        titleRes = R.string.onboarding_got_you,
        descriptionRes = R.string.onboarding_cleaning_description,
    ),
    OnboardingPage(
        iconRes = R.raw.onboarding_icon_4,
        illustrationRes = R.raw.onboarding_4,
        illustrationDescriptionRes = R.string.onboarding_salon_illustration_description,
        titleRes = R.string.onboarding_got_you,
        descriptionRes = R.string.onboarding_salon_description,
    ),
    OnboardingPage(
        iconRes = R.raw.onboarding_icon_5,
        illustrationRes = R.raw.onboarding_5,
        illustrationDescriptionRes = R.string.onboarding_general_illustration_description,
        titleRes = R.string.onboarding_got_you,
        descriptionRes = R.string.onboarding_general_description,
    ),
)
