package com.chiu.finance.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {

  @Test
  fun light_text_pairs_meet_aa() {
    assertContrast(ForestLight, OnForestLight, 7.0)
    assertContrast(EmeraldLight, Color.White, 4.5)
    assertContrast(MutedInkLight, PaperLight, 4.5)
    assertContrast(InkLight, PaperLight, 7.0)
    assertContrast(NegativeLight, PaperLight, 4.5)
    assertContrast(HeroNegativeLight, ForestLight, 4.5)
    assertContrast(HeroAccentLight, ForestLight, 4.5)
  }

  @Test
  fun light_control_outline_is_visible() {
    assertContrast(OutlineLight, PaperLight, 3.0)
  }

  @Test
  fun light_green_on_sage_meets_aa() {
    assertContrast(EmeraldLight, SageLight, 4.5)
    assertContrast(InkLight, SageLight, 4.5)
  }

  @Test
  fun dark_pairs_keep_their_character() {
    assertContrast(EmeraldDark, PaperDark, 4.5)
    assertContrast(MutedInkDark, PaperDark, 4.5)
    assertContrast(InkDark, PaperDark, 7.0)
    assertContrast(OutlineDark, PaperDark, 3.0)
  }

  @Test
  fun outlines_are_visible_on_control_surfaces() {
    assertContrast(OutlineLight, Color(0xFFEFEAE0), 3.0)
    assertContrast(OutlineDark, Color(0xFF222932), 3.0)
  }

  @Test
  fun dock_active_is_a_quiet_tonal_pill_not_the_primary_fill() {
    val light = chiuColors(darkTheme = false)
    assertTrue(light.dockActive != EmeraldLight)
    assertContrast(light.onDockActive, light.dockActive, 4.5)
    val dark = chiuColors(darkTheme = true)
    assertTrue(dark.dockActive != EmeraldDark)
    assertContrast(dark.onDockActive, dark.dockActive, 4.5)
  }

  @Test
  fun dark_hero_is_distinct_from_page_and_cards_and_readable() {
    val dark = chiuColors(darkTheme = true)
    assertTrue(dark.heroSurface == ForestDark)
    assertTrue(
      "Dark hero should be visibly separate from the page",
      ratio(dark.heroSurface, PaperDark) >= 1.15,
    )
    assertTrue(
      "Dark hero should be visibly separate from cards",
      ratio(dark.heroSurface, SurfaceDark) >= 1.05,
    )
    assertContrast(dark.onHero, dark.heroSurface, 7.0)
    assertContrast(dark.heroMuted, dark.heroSurface, 4.5)
  }

  @Test
  fun dark_tonal_ladder_and_neutral_info_discs_are_legible() {
    assertTrue(ratio(SurfaceDark, PaperDark) >= 1.14)
    assertTrue(ratio(SageDark, PaperDark) >= 1.30)
    assertTrue(ratio(ForestDark, PaperDark) >= 1.35)
    assertContrast(MutedInkDark, PaperDark, 4.5)
    assertContrast(OnInfoDiscLight, InfoDiscLight, 4.5)
    assertContrast(OnInfoDiscDark, InfoDiscDark, 4.5)
    assertTrue(OnInfoDiscLight != EmeraldLight)
  }

  @Test
  fun calendar_heat_steps_are_ordered_and_separated() {
    assertTrue(HeatLowLight.luminance() > HeatMidLight.luminance())
    assertTrue(HeatMidLight.luminance() > HeatHighLight.luminance())
    assertTrue(HeatHighDark.luminance() > HeatMidDark.luminance())
    assertTrue(HeatMidDark.luminance() > HeatLowDark.luminance())
    assertTrue(ratio(HeatLowLight, HeatMidLight) >= 1.30)
    assertTrue(ratio(HeatMidLight, HeatHighLight) >= 1.50)
  }

  private fun assertContrast(a: Color, b: Color, minimum: Double) {
    val ratio = ratio(a, b)
    assertTrue("$a on $b was $ratio, wanted >= $minimum", ratio >= minimum)
  }

  private fun ratio(a: Color, b: Color): Double {
    val la = a.luminance().toDouble() + 0.05
    val lb = b.luminance().toDouble() + 0.05
    return max(la, lb) / min(la, lb)
  }
}
