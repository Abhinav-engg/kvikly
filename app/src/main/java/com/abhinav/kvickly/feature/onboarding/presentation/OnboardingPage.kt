package com.abhinav.kvickly.feature.onboarding.presentation

import androidx.annotation.RawRes
import androidx.annotation.StringRes

data class OnboardingPage(
    @param:RawRes val iconRes: Int,
    @param:RawRes val illustrationRes: Int,
    @param:StringRes val illustrationDescriptionRes: Int,
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
)
