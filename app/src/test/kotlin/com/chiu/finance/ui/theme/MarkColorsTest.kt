package com.chiu.finance.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.chiu.finance.domain.tag.TagPalette
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkColorsTest {

  private val lightBackground = Color(0xFFFAF9F6)
  private val darkBackground = Color(0xFF101512)

  @Test
  fun theme_darkness_comes_from_the_surface_not_the_system() {
    assertFalse(isDarkMarkBackground(Color(0xFFFAF9F6)))
    assertTrue(isDarkMarkBackground(Color(0xFF101512)))
  }

  @Test
  fun every_palette_glyph_clears_three_to_one_in_light_and_dark() {
    for (hex in TagPalette.colors) {
      assertContrast(hex, darkTheme = false)
      assertContrast(hex, darkTheme = true)
    }
  }

  private fun assertContrast(hex: String, darkTheme: Boolean) {
    val background = if (darkTheme) darkBackground else lightBackground
    val disc = markDiscColor(hex).compositeOver(background)
    val glyph = markGlyphColor(hex, darkTheme)
    val ratio = contrast(glyph, disc)
    assertTrue("$hex in dark=$darkTheme had contrast $ratio", ratio >= 3.0)
  }

  private fun contrast(a: Color, b: Color): Double {
    val lighter = maxOf(a.luminance(), b.luminance())
    val darker = minOf(a.luminance(), b.luminance())
    return (lighter + 0.05) / (darker + 0.05)
  }
}
