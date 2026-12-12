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
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }

val MaterialTheme.spacing: Spacing
    @Composable @ReadOnlyComposable get() = LocalSpacing.current