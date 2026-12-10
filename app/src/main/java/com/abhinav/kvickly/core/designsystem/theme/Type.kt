package com.abhinav.kvickly.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.abhinav.kvickly.R



@OptIn(ExperimentalTextApi::class)
private fun googleSansFlex(weight: FontWeight) = Font(
    resId = R.font.google_sans_flex,
    weight = weight,
    style = FontStyle.Normal,
    variationSettings = FontVariation.Settings(weight, FontStyle.Normal),
)

val KvicklyFontFamily = FontFamily(
    googleSansFlex(FontWeight.Normal),
    googleSansFlex(FontWeight.Medium),
    googleSansFlex(FontWeight.SemiBold),
    googleSansFlex(FontWeight.Bold),
)

private fun style(
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    letterSpacing: Double = 0.0,
) = TextStyle(
    fontFamily = KvicklyFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
)

val KvicklyTypography = Typography(
    displayLarge = style(FontWeight.Bold, 24, 32),
    displayMedium = style(FontWeight.SemiBold, 24, 32),
    displaySmall = style(FontWeight.Medium, 24, 32),

    headlineLarge = style(FontWeight.SemiBold, 24, 32),
    headlineMedium = style(FontWeight.SemiBold, 22, 28),
    headlineSmall = style(FontWeight.SemiBold, 20, 26),

    titleLarge = style(FontWeight.SemiBold, 18, 24),
    titleMedium = style(FontWeight.Medium, 16, 22, 0.1),
    titleSmall = style(FontWeight.Medium, 14, 20, 0.1),

    bodyLarge = style(FontWeight.Normal, 16, 24, 0.2),
    bodyMedium = style(FontWeight.Normal, 14, 20, 0.2),
    bodySmall = style(FontWeight.Normal, 12, 16, 0.3),

    labelLarge = style(FontWeight.Medium, 14, 20, 0.1),
    labelMedium = style(FontWeight.Medium, 12, 16, 0.4),
    labelSmall = style(FontWeight.Medium, 10, 14, 0.4),
)

val OtpDigitStyle = style(FontWeight.Medium, 20, 24)
val PriceStyle = style(FontWeight.SemiBold, 24, 30)
val PriceSmallStyle = style(FontWeight.SemiBold, 16, 22)
val CaptionStyle = style(FontWeight.Normal, 10, 14, 0.2)