package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// Real static Noto Sans Devanagari weights (400/500/600/700).
val NotoSansDevanagariFamily = FontFamily(
    Font(R.font.noto_sans_devanagari_regular, FontWeight.Normal),
    Font(R.font.noto_sans_devanagari_medium, FontWeight.Medium),
    Font(R.font.noto_sans_devanagari_semibold, FontWeight.SemiBold),
    Font(R.font.noto_sans_devanagari_bold, FontWeight.Bold)
)

// Generous line heights + includeFontPadding keep Devanagari matras/ukars from clipping.
private fun yogStyle(
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    letterSpacing: Double = 0.0
) = TextStyle(
    fontFamily = NotoSansDevanagariFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = true)
)

val YogTypography = Typography(
    displayLarge = yogStyle(FontWeight.Bold, 44, 58, -0.5),
    displayMedium = yogStyle(FontWeight.Bold, 36, 48),
    headlineLarge = yogStyle(FontWeight.Bold, 30, 42),
    headlineMedium = yogStyle(FontWeight.Bold, 26, 36),
    headlineSmall = yogStyle(FontWeight.Bold, 24, 34),
    titleLarge = yogStyle(FontWeight.Bold, 22, 32),
    titleMedium = yogStyle(FontWeight.SemiBold, 18, 28),
    titleSmall = yogStyle(FontWeight.Medium, 16, 24),
    bodyLarge = yogStyle(FontWeight.Normal, 16, 26, 0.1),
    bodyMedium = yogStyle(FontWeight.Normal, 14, 22, 0.1),
    bodySmall = yogStyle(FontWeight.Normal, 12, 18, 0.1),
    labelLarge = yogStyle(FontWeight.SemiBold, 14, 20, 0.1),
    labelMedium = yogStyle(FontWeight.Medium, 12, 18, 0.1),
    labelSmall = yogStyle(FontWeight.Medium, 11, 16, 0.1)
)
