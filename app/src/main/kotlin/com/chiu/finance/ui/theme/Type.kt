package com.chiu.finance.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * One sans family with tabular numerals. Bundling IBM Plex Sans is deferred (DESIGN_RESEARCH
 * allows the system font with tabular figures as the fallback), so amounts still align.
 */
private fun style(
  size: Int,
  weight: FontWeight = FontWeight.Normal,
  lineHeight: Int = (size * 1.45).toInt(),
  letterSpacing: Double = 0.0,
) =
  TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
    fontFeatureSettings = "tnum",
  )

val Typography =
  Typography(
    displayLarge = style(40, FontWeight.SemiBold, 46),
    displayMedium = style(34, FontWeight.SemiBold, 40),
    displaySmall = style(30, FontWeight.SemiBold, 36),
    headlineLarge = style(28, FontWeight.SemiBold, 34),
    headlineMedium = style(26, FontWeight.SemiBold, 32),
    headlineSmall = style(22, FontWeight.SemiBold, 28),
    titleLarge = style(20, FontWeight.SemiBold, 26),
    titleMedium = style(17, FontWeight.Medium, 24),
    titleSmall = style(15, FontWeight.Medium, 21),
    bodyLarge = style(16, lineHeight = 24),
    bodyMedium = style(15, lineHeight = 22),
    bodySmall = style(13, lineHeight = 19),
    labelLarge = style(14, FontWeight.Medium, 20, 0.1),
    labelMedium = style(12, FontWeight.Medium, 16, 0.4),
    labelSmall = style(11, FontWeight.Medium, 15, 0.4),
  )
