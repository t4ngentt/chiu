package com.chiu.finance.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/** Parses a `#RRGGBB` swatch without pulling in Android graphics. */
private fun swatch(hex: String): Color {
  val value = hex.removePrefix("#").toLongOrNull(16) ?: 0x5B616B
  return Color(0xFF000000L or value)
}

/** The raw swatch as a fill. */
fun swatchColor(hex: String): Color = swatch(hex)

/** The tinted disc behind a category or tag glyph. */
fun markDiscColor(hex: String): Color = swatch(hex).copy(alpha = 0.16f)

/** Whether the current app surface is dark. Uses the surface, never the system setting. */
fun isDarkMarkBackground(background: Color): Boolean = background.luminance() < 0.5f

/**
 * The glyph tone. Swatches are picked for hue, not contrast, so darken them on light
 * surfaces and lighten them on dark surfaces to clear 3:1 against [markDiscColor].
 */
fun markGlyphColor(hex: String, darkTheme: Boolean): Color {
  val base = swatch(hex)
  return if (darkTheme) lerp(base, Color.White, 0.25f) else lerp(base, Color.Black, 0.35f)
}
