package com.abhinav.kvickly.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

internal val Teal50 = Color(0xFFEEF6F6)
internal val Teal100 = Color(0xFFCCE9E8)
internal val Teal200 = Color(0xFFA7DEDC)
internal val Teal300 = Color(0xFF7FD6D4)
internal val Teal400 = Color(0xFF55D1CD)
internal val Teal500 = Color(0xFF32C4C0)
internal val Teal600 = Color(0xFF2C9996)
internal val Teal700 = Color(0xFF266E6C)
internal val Teal800 = Color(0xFF1D4746)
internal val Teal900 = Color(0xFF102322)

internal val Mint50 = Color(0xFFEDF7F5)
internal val Mint100 = Color(0xFFDDF1ED)
internal val Mint200 = Color(0xFFCDEBE5)
internal val Mint300 = Color(0xFFBBE7DD)
internal val Mint400 = Color(0xFFA9E3D6)
internal val Mint500 = Color(0xFF8DE9D5)
internal val Mint600 = Color(0xFF4CDABB)
internal val Mint700 = Color(0xFF25AF91)
internal val Mint800 = Color(0xFF1F6556)
internal val Mint900 = Color(0xFF0F241F)

internal val Amber50 = Color(0xFFFFF4E5)
internal val Amber800 = Color(0xFF7A4B00)
internal val Red50 = Color(0xFFFDECEC)
internal val WarningAmber = Color(0xFFD97706)
internal val ScreenTint = Color(0xFFEBFAF8)
internal val Green600 = Color(0xFF11BF53)
internal val Red900 = Color(0xFF850000)
internal val Grey100 = Color(0xFFC2D3CF)
internal val Grey400 = Color(0xFFAEAEAE)
internal val Grey600 = Color(0xFF5B5A5A)
internal val Grey700 = Color(0xFF4F4F4F)
internal val Grey800 = Color(0xFF2F2F2F)
internal val AuthCircleColor = Color(0xFF29FFD3)
internal val AuthIconTeal = Color(0xFF33C5C0)
internal val OtpFocusedTeal = Color(0xFF3AC7C2)
internal val AuthSubtitleGray = Color(0xFF434343)
internal val PhoneCodeGray = Color(0xFF3C3C3C)
internal val TextLinkGray = Color(0xFF4E4E4E)
internal val OnboardingGotYouGreen = Color(0xFF00765D)
internal val OnboardingTextDark = Color(0xFF424242)
internal val OnboardingBorderStart = Color(0xFF21746F)
internal val OnboardingBorderEnd = Color(0xFF33C5C0)
internal val OnboardingArrowStart = Color(0xFF89E8D4)
internal val OnboardingArrowEnd = Color(0xFF33C4BF)
internal val RequiredAsteriskRed = Color(0xFFC82835)
internal val StepActiveTeal = Color(0xFF00B8AC)
internal val StepInactiveTeal = Color(0xFFB1E9E3)
internal val SectionIconTeal = Color(0xFF007D75)
internal val SelectedSegmentTint = Color(0xFFE3F8F5)
internal val SegmentDividerGray = Color(0xFFD4D9D8)
internal val VerificationCardTint = Color(0xFFF4FCFB)
internal val VerificationCardBorder = Color(0xFF9BE0E0)
internal val VerificationErrorBackground = Color(0xFFFFF0F1)
internal val VerificationErrorBorder = Color(0xFFF5BCC3)
internal val VerificationErrorText = Color(0xFFB92946)
internal val VerificationSuccessTeal = Color(0xFF00C49F)
internal val VerificationVerifiedGreen = Color(0xFF00816F)
internal val VerificationSupportBorder = Color(0xFF8B9997)
internal val VerificationDotInactive = Color(0xFF8DE0D9)

val LightColorScheme: ColorScheme = lightColorScheme(
    primary = Teal500,
    onPrimary = Color.White,
    primaryContainer = Mint50,
    onPrimaryContainer = Grey800,
    secondary = Teal300,
    onSecondary = Grey800,
    background = Color.White,
    onBackground = Grey800,
    surface = Color.White,
    onSurface = Grey800,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceVariant = Mint50,
    onSurfaceVariant = Grey700,
    outline = Grey400,
    error = Red900,
    onError = Color.White,
)

val DarkColorScheme: ColorScheme = LightColorScheme

data class KvicklyColors(
    val success: Color,
    val otpBoxBorder: Color,
    val otpBoxFocusedBorder: Color,
    val inputFocusedBorder: Color,
    val otpDigit: Color,
    val authIcon: Color,
    val authTitle: Color,
    val authSubtitle: Color,
    val phoneCodeText: Color,
    val textLink: Color,
    val resendDisabled: Color,
    val buttonDisabled: Color,
    val onButtonDisabled: Color,
    val onButton: Color,
    val screenGradient: Brush,
    val buttonGradient: Brush,
    val authCircleColor: Color,
    val offlineBannerBackground: Color,
    val onOfflineBanner: Color,
    val noticeBannerBackground: Color,
    val onNoticeBanner: Color,
    val errorBannerBackground: Color,
    val warning: Color,
    val roleCardSelectedBackground: Color,
    val roleCardUnselectedBackground: Color,
    val onboardingHeadlineAccent: Color,
    val onboardingBodyText: Color,
    val onboardingArrowIcon: Color,
    val onboardingGetStartedBackground: Color,
    val onboardingGetStartedBorderGradient: Brush,
    val onboardingArrowGradient: Brush,
    val onboardingDotActive: Color,
    val onboardingDotInactive: Color,
    val requiredAsterisk: Color,
    val stepActive: Color,
    val stepInactive: Color,
    val sectionIcon: Color,
    val selectedSegment: Color,
    val segmentDivider: Color,
    val verificationCardBackground: Color,
    val verificationCardBorder: Color,
    val verificationErrorBackground: Color,
    val verificationErrorBorder: Color,
    val verificationErrorText: Color,
    val verificationSuccessAccent: Color,
    val verificationVerifiedLabel: Color,
    val verificationSupportBorder: Color,
    val verificationDotInactive: Color,
)

val LightKvicklyColors = KvicklyColors(
    success = Green600,
    otpBoxBorder = Color.Black,
    otpBoxFocusedBorder = OtpFocusedTeal,
    inputFocusedBorder = OtpFocusedTeal,
    otpDigit = Color.Black,
    authIcon = AuthIconTeal,
    authTitle = Color.Black,
    authSubtitle = AuthSubtitleGray,
    phoneCodeText = PhoneCodeGray,
    textLink = TextLinkGray,
    resendDisabled = Grey600,
    buttonDisabled = Grey100,
    onButtonDisabled = Grey700,
    onButton = Color.Black,
    screenGradient = Brush.verticalGradient(listOf(ScreenTint, Color.White)),
    buttonGradient = Brush.verticalGradient(listOf(Mint500, Teal500)),
    authCircleColor = AuthCircleColor,
    offlineBannerBackground = Amber50,
    onOfflineBanner = Amber800,
    noticeBannerBackground = Mint50,
    onNoticeBanner = Mint800,
    errorBannerBackground = Red50,
    warning = WarningAmber,
    roleCardSelectedBackground = Mint50,
    roleCardUnselectedBackground = Color.White,
    onboardingHeadlineAccent = OnboardingGotYouGreen,
    onboardingBodyText = OnboardingTextDark,
    onboardingArrowIcon = Color.White,
    onboardingGetStartedBackground = Color.White,
    onboardingGetStartedBorderGradient = Brush.horizontalGradient(
        listOf(OnboardingBorderStart, OnboardingBorderEnd),
    ),
    onboardingArrowGradient = Brush.verticalGradient(
        listOf(OnboardingArrowStart, OnboardingArrowEnd),
    ),
    onboardingDotActive = Teal500,
    onboardingDotInactive = Mint200,
    requiredAsterisk = RequiredAsteriskRed,
    stepActive = StepActiveTeal,
    stepInactive = StepInactiveTeal,
    sectionIcon = SectionIconTeal,
    selectedSegment = SelectedSegmentTint,
    segmentDivider = SegmentDividerGray,
    verificationCardBackground = VerificationCardTint,
    verificationCardBorder = VerificationCardBorder,
    verificationErrorBackground = VerificationErrorBackground,
    verificationErrorBorder = VerificationErrorBorder,
    verificationErrorText = VerificationErrorText,
    verificationSuccessAccent = VerificationSuccessTeal,
    verificationVerifiedLabel = VerificationVerifiedGreen,
    verificationSupportBorder = VerificationSupportBorder,
    verificationDotInactive = VerificationDotInactive,
)

val DarkKvicklyColours: KvicklyColors = LightKvicklyColors
