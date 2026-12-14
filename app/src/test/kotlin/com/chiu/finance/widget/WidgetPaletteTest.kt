package com.chiu.finance.widget

import androidx.compose.ui.graphics.Color
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.ui.theme.PaperLight
import com.chiu.finance.ui.theme.SurfaceDark
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetPaletteTest {

  @Test
  fun the_signature_green_is_the_default() {
    val palette = widgetPalette(useThemeColors = false, themeMode = ThemeMode.SYSTEM, systemDark = true)

    assertEquals(Color(0xFF0F3D2E), palette.background)
  }

  @Test
  fun the_widget_follows_the_app_light_theme_when_enabled() {
    val palette = widgetPalette(useThemeColors = true, themeMode = ThemeMode.LIGHT, systemDark = true)

    assertEquals(PaperLight, palette.background)
  }

  @Test
  fun the_widget_follows_the_app_dark_theme_when_enabled() {
    val dark = widgetPalette(useThemeColors = true, themeMode = ThemeMode.DARK, systemDark = false)
    val systemDark =
      widgetPalette(useThemeColors = true, themeMode = ThemeMode.SYSTEM, systemDark = true)

    assertEquals(SurfaceDark, dark.background)
    assertEquals(SurfaceDark, systemDark.background)
  }
}
