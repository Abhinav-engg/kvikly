package com.abhinav.kvickly.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class Spacing(
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val screenHorizontal: Dp = 20.dp,
    val authContentMaxWidth: Dp = 480.dp,
    val authFieldTop: Dp = 40.dp,
    val authButtonTop: Dp = 48.dp,
    val logoWidth: Dp = 186.dp,
    val logoHeight: Dp = 92.dp,
    val authIconSize: Dp = 32.dp,
    val buttonHeight: Dp = 44.dp,
    val buttonHorizontalPadding: Dp = 30.dp,
    val buttonVerticalPadding: Dp = 10.dp,
    val buttonSpinnerSize: Dp = 20.dp,
    val inlineSpinnerSize: Dp = 14.dp,
    val spinnerStrokeWidth: Dp = 2.dp,
    val inputFieldHeight: Dp = 48.dp,
    val inputBorderWidth: Dp = 1.dp,
    val inputFocusedBorderWidth: Dp = 2.dp,
    val countryCodeWidth: Dp = 90.dp,
    val chevronSize: Dp = 12.dp,
    val otpBoxSize: Dp = 48.dp,
    val otpBoxGap: Dp = 13.dp,
    val otpBoxBorderWidth: Dp = 1.dp,
    val otpBoxFocusedBorderWidth: Dp = 2.dp,
    val roleCardMinHeight: Dp = 76.dp,
    val roleIndicatorSize: Dp = 20.dp,
    val roleIndicatorInnerSize: Dp = 10.dp,
    val bannerHorizontalPadding: Dp = 14.dp,
    val bannerVerticalPadding: Dp = 10.dp,
    val topBarIconSize: Dp = 24.dp,
    val iconButtonMinSize: Dp = 48.dp,
    val profileAvatarSize: Dp = 64.dp,
    val onboardingIconSize: Dp = 64.dp,
    val onboardingGetStartedMinHeight: Dp = 42.dp,
    val onboardingGetStartedHorizontalPadding: Dp = 18.dp,
    val onboardingGetStartedVerticalPadding: Dp = 10.dp,
    val onboardingGetStartedArrowSize: Dp = 16.dp,
    val onboardingArrowButtonSize: Dp = 42.dp,
    val onboardingArrowTouchSize: Dp = 48.dp,
    val onboardingArrowIconSize: Dp = 20.dp,
    val onboardingDotHeight: Dp = 8.dp,
    val onboardingDotInactiveWidth: Dp = 8.dp,
    val onboardingDotActiveWidth: Dp = 20.dp,
    val onboardingDotSpacing: Dp = 6.dp,
    val onboardingIllustrationMinHeight: Dp = 180.dp,
    val onboardingIllustrationMaxHeight: Dp = 420.dp,
    val onboardingCityBottomClearance: Dp = 76.dp,
    val onboardingContentMaxWidth: Dp = 560.dp,
    val onboardingCompactHeightThreshold: Dp = 520.dp,
    val onboardingLandscapeWidthThreshold: Dp = 600.dp,
    val workerPhotoPreviewSize: Dp = 140.dp,
    val workerReviewPhotoSize: Dp = 56.dp,
    val workerStepBarHeight: Dp = 4.dp,
    val workerGenderChipMinHeight: Dp = 44.dp,
    val workerStatusPhotoSize: Dp = 48.dp,
    val workerFieldIconSize: Dp = 20.dp,
    val workerSectionIconSize: Dp = 26.dp,
    val workerRadioSize: Dp = 18.dp,
    val workerRadioStrokeWidth: Dp = 1.5.dp,
    val workerRadioSelectedStrokeWidth: Dp = 4.dp,
    val workerBackIconSize: Dp = 16.dp,
    val workerSegmentInnerCorner: Dp = 6.dp,
    val workerDropdownMaxWidth: Dp = 320.dp,
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }

val MaterialTheme.spacing: Spacing
    @Composable @ReadOnlyComposable get() = LocalSpacing.current