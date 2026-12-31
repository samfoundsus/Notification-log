package com.example.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font as GoogleFontEntry
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.example.R

private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val googleSansFlex = GoogleFont("Google Sans Flex")
private val robotoFlex = GoogleFont("Roboto Flex")
private val systemSansFallback = DeviceFontFamilyName("sans-serif")

// One FontFamily: Google Sans Flex (400/500/600) -> Roboto Flex (400/500/600) -> SansSerif.
// Never blocks or crashes offline or without Play services; switches cleanly once downloaded.
val AppFontFamily = FontFamily(
    GoogleFontEntry(
        googleFont = googleSansFlex,
        fontProvider = googleFontProvider,
        weight = FontWeight.Normal
    ),
    GoogleFontEntry(
        googleFont = googleSansFlex,
        fontProvider = googleFontProvider,
        weight = FontWeight.Medium
    ),
    GoogleFontEntry(
        googleFont = googleSansFlex,
        fontProvider = googleFontProvider,
        weight = FontWeight.SemiBold
    ),
    GoogleFontEntry(
        googleFont = robotoFlex,
        fontProvider = googleFontProvider,
        weight = FontWeight.Normal
    ),
    GoogleFontEntry(
        googleFont = robotoFlex,
        fontProvider = googleFontProvider,
        weight = FontWeight.Medium
    ),
    GoogleFontEntry(
        googleFont = robotoFlex,
        fontProvider = googleFontProvider,
        weight = FontWeight.SemiBold
    ),
    Font(
        familyName = systemSansFallback,
        weight = FontWeight.Normal
    ),
    Font(
        familyName = systemSansFallback,
        weight = FontWeight.Medium
    ),
    Font(
        familyName = systemSansFallback,
        weight = FontWeight.SemiBold
    )
)

// Calm, compact type scale:
// - Large top app bar title: 30sp weight 500
// - Section headers: 13sp weight 500 (applied in primary)
// - Titles: 16sp weight 500
// - Body / supporting: 14sp weight 400
// - Buttons, chips, tabs: 13sp weight 500
// - Captions: 12sp minimum weight 400
// - No weight above 600, no wide letter spacing, no all caps.
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val displayLargeStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 36.sp,
    lineHeight = 42.sp,
    letterSpacing = (-0.25).sp
)

private val displayMediumStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 32.sp,
    lineHeight = 38.sp,
    letterSpacing = (-0.2).sp
)

private val displaySmallStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 30.sp,
    lineHeight = 36.sp,
    letterSpacing = (-0.2).sp
)

private val headlineLargeStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 30.sp,
    lineHeight = 36.sp,
    letterSpacing = (-0.2).sp
)

private val headlineMediumStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 24.sp,
    lineHeight = 30.sp,
    letterSpacing = (-0.1).sp
)

private val headlineSmallStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 20.sp,
    lineHeight = 26.sp,
    letterSpacing = 0.sp
)

private val titleLargeStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 18.sp,
    lineHeight = 24.sp,
    letterSpacing = 0.sp
)

private val titleMediumStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 16.sp,
    lineHeight = 22.sp,
    letterSpacing = 0.sp
)

private val titleSmallStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.sp
)

private val bodyLargeStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.sp
)

private val bodyMediumStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.sp
)

private val bodySmallStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.sp
)

private val labelLargeStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 13.sp,
    lineHeight = 18.sp,
    letterSpacing = 0.sp
)

private val labelMediumStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.sp
)

private val labelSmallStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.sp
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val Typography = Typography(
    displayLarge = displayLargeStyle,
    displayMedium = displayMediumStyle,
    displaySmall = displaySmallStyle,
    headlineLarge = headlineLargeStyle,
    headlineMedium = headlineMediumStyle,
    headlineSmall = headlineSmallStyle,
    titleLarge = titleLargeStyle,
    titleMedium = titleMediumStyle,
    titleSmall = titleSmallStyle,
    bodyLarge = bodyLargeStyle,
    bodyMedium = bodyMediumStyle,
    bodySmall = bodySmallStyle,
    labelLarge = labelLargeStyle,
    labelMedium = labelMediumStyle,
    labelSmall = labelSmallStyle,
    displayLargeEmphasized = displayLargeStyle.copy(fontWeight = FontWeight.SemiBold),
    displayMediumEmphasized = displayMediumStyle.copy(fontWeight = FontWeight.SemiBold),
    displaySmallEmphasized = displaySmallStyle.copy(fontWeight = FontWeight.SemiBold),
    headlineLargeEmphasized = headlineLargeStyle.copy(fontWeight = FontWeight.Medium),
    headlineMediumEmphasized = headlineMediumStyle.copy(fontWeight = FontWeight.Medium),
    headlineSmallEmphasized = headlineSmallStyle.copy(fontWeight = FontWeight.Medium),
    titleLargeEmphasized = titleLargeStyle.copy(fontWeight = FontWeight.SemiBold),
    titleMediumEmphasized = titleMediumStyle.copy(fontWeight = FontWeight.SemiBold),
    titleSmallEmphasized = titleSmallStyle.copy(fontWeight = FontWeight.SemiBold),
    bodyLargeEmphasized = bodyLargeStyle.copy(fontWeight = FontWeight.Medium),
    bodyMediumEmphasized = bodyMediumStyle.copy(fontWeight = FontWeight.Medium),
    bodySmallEmphasized = bodySmallStyle.copy(fontWeight = FontWeight.Medium),
    labelLargeEmphasized = labelLargeStyle.copy(fontWeight = FontWeight.SemiBold),
    labelMediumEmphasized = labelMediumStyle.copy(fontWeight = FontWeight.Medium),
    labelSmallEmphasized = labelSmallStyle.copy(fontWeight = FontWeight.Medium)
)
