package com.chiu.finance.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.chiu.finance.R

/**
 * IBM Plex Sans (SIL Open Font License, see docs/fonts/IBM-Plex-OFL.txt). One family,
 * tabular numerals everywhere so money columns align.
 */
private val IbmPlexSans =
  FontFamily(
    Font(R.font.ibm_plex_sans_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_semibold, FontWeight.SemiBold),
  )

private fun style(
  size: Int,
  weight: FontWeight = FontWeight.Normal,
  lineHeight: Int = (size * 1.45).toInt(),
  letterSpacing: Double = 0.0,
) =
  TextStyle(
    fontFamily = IbmPlexSans,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
    fontFeatureSettings = "tnum",
  )

/** Section headings outrank row titles; both outrank metadata. */
val Typography.sectionTitle: TextStyle
  get() = titleLarge

/** Money is the typographic anchor in a ledger row, not the label beside it. */
val Typography.moneyRow: TextStyle
  get() = titleMedium.copy(fontWeight = FontWeight.SemiBold)

val Typography.moneySmall: TextStyle
  get() = titleSmall.copy(fontWeight = FontWeight.SemiBold)

val Typography.moneyInline: TextStyle
  get() = bodySmall.copy(fontWeight = FontWeight.SemiBold)

/** One-line ledger metadata; prose stays at or above the 14sp body floor. */
val Typography.meta: TextStyle
  get() = bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp)

val Typography =
  Typography(
    displayLarge = style(40, FontWeight.SemiBold, 44),
    displayMedium = style(36, FontWeight.SemiBold, 42),
    displaySmall = style(30, FontWeight.SemiBold, 36),
    headlineLarge = style(28, FontWeight.SemiBold, 34),
    headlineMedium = style(26, FontWeight.SemiBold, 32),
    headlineSmall = style(22, FontWeight.SemiBold, 28),
    titleLarge = style(20, FontWeight.SemiBold, 26),
    titleMedium = style(16, FontWeight.Medium, 22),
    titleSmall = style(15, FontWeight.Medium, 21),
    bodyLarge = style(16, lineHeight = 24),
    bodyMedium = style(15, lineHeight = 22),
    bodySmall = style(14, lineHeight = 20),
    labelLarge = style(14, FontWeight.Medium, 20, 0.1),
    labelMedium = style(12, FontWeight.Medium, 16, 0.4),
    labelSmall = style(12, FontWeight.Medium, 16, 0.4),
  )
