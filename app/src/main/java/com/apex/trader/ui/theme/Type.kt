package com.apex.trader.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = com.apex.trader.R.array.com_google_android_gms_fonts_certs
)

val InterFont = GoogleFont("Inter")

val InterFontFamily = FontFamily(
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.Bold),
    Font(googleFont = InterFont, fontProvider = provider, weight = FontWeight.Black),
)

// Design system typography tokens
val DisplayStyle = TextStyle(
    fontFamily = InterFontFamily,
    fontSize = 24.sp,
    fontWeight = FontWeight.SemiBold,
    lineHeight = 32.sp,
    letterSpacing = (-0.02).sp,
)

val HeaderSmStyle = TextStyle(
    fontFamily = InterFontFamily,
    fontSize = 16.sp,
    fontWeight = FontWeight.SemiBold,
    lineHeight = 24.sp,
    letterSpacing = (-0.01).sp,
)

val BodyMdStyle = TextStyle(
    fontFamily = InterFontFamily,
    fontSize = 14.sp,
    fontWeight = FontWeight.Normal,
    lineHeight = 20.sp,
    letterSpacing = 0.sp,
)

val BodySmStyle = TextStyle(
    fontFamily = InterFontFamily,
    fontSize = 12.sp,
    fontWeight = FontWeight.Normal,
    lineHeight = 16.sp,
    letterSpacing = 0.sp,
)

val DataMonoStyle = TextStyle(
    fontFamily = InterFontFamily,
    fontSize = 13.sp,
    fontWeight = FontWeight.Medium,
    lineHeight = 18.sp,
    letterSpacing = (-0.01).sp,
)

val LabelXsStyle = TextStyle(
    fontFamily = InterFontFamily,
    fontSize = 11.sp,
    fontWeight = FontWeight.SemiBold,
    lineHeight = 14.sp,
    letterSpacing = 0.04.sp,
)

val ApexTypography = Typography(
    displayLarge = DisplayStyle,
    displayMedium = DisplayStyle,
    displaySmall = DisplayStyle,
    headlineLarge = DisplayStyle.copy(fontSize = 28.sp),
    headlineMedium = HeaderSmStyle,
    headlineSmall = HeaderSmStyle,
    titleLarge = HeaderSmStyle.copy(fontSize = 18.sp),
    titleMedium = HeaderSmStyle,
    titleSmall = HeaderSmStyle.copy(fontSize = 14.sp),
    bodyLarge = BodyMdStyle.copy(fontSize = 16.sp),
    bodyMedium = BodyMdStyle,
    bodySmall = BodySmStyle,
    labelLarge = LabelXsStyle.copy(fontSize = 14.sp),
    labelMedium = LabelXsStyle.copy(fontSize = 12.sp),
    labelSmall = LabelXsStyle,
)
