package com.chiu.finance.ui.theme

import androidx.compose.ui.graphics.Color

// Quiet Ledger tokens. Contrast ratios and rationale live in docs/DESIGN_RESEARCH.md.
val PaperLight = Color(0xFFF7F5F0)
val SurfaceLight = Color(0xFFFFFFFF)
val InkLight = Color(0xFF14161A)
val MutedInkLight = Color(0xFF5B616B)
val BorderLight = Color(0xFFE4E0D8)
val EmeraldLight = Color(0xFF0E6B5C)
val EmeraldContainerLight = Color(0xFFD7EBE5)
val NegativeLight = Color(0xFFB3402F)
val WarningLight = Color(0xFF8A5A00)

val PaperDark = Color(0xFF0E1116)
val SurfaceDark = Color(0xFF161A21)
val InkDark = Color(0xFFECEAE4)
val MutedInkDark = Color(0xFFA0A6AF)
val BorderDark = Color(0xFF262B33)
val EmeraldDark = Color(0xFF5FD3BC)
val EmeraldContainerDark = Color(0xFF143D35)
val NegativeDark = Color(0xFFF08A7A)
val WarningDark = Color(0xFFE0B45C)

/** Colour-blind-safe categorical palette, used only for 2–3 part compositions. */
val CategoricalLight =
  listOf(
    Color(0xFF0072B2),
    Color(0xFFA85F00),
    Color(0xFF007A5A),
    Color(0xFFA85C8A),
    Color(0xFF2E7FA3),
    Color(0xFFB34700),
  )

val CategoricalDark =
  listOf(
    Color(0xFF56B4E9),
    Color(0xFFE69F00),
    Color(0xFF56D6B0),
    Color(0xFFE39BC9),
    Color(0xFF8CD3F0),
    Color(0xFFF08A5D),
  )
