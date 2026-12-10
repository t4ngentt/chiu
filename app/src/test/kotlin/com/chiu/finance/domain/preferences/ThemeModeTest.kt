package com.chiu.finance.domain.preferences

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeModeTest {

  @Test
  fun light_never_uses_dark() {
    assertFalse(ThemeMode.LIGHT.isDark(systemDark = true))
  }

  @Test
  fun dark_always_uses_dark() {
    assertTrue(ThemeMode.DARK.isDark(systemDark = false))
  }

  @Test
  fun system_follows_the_device() {
    assertTrue(ThemeMode.SYSTEM.isDark(systemDark = true))
    assertFalse(ThemeMode.SYSTEM.isDark(systemDark = false))
  }

  @Test
  fun unset_follows_the_device_for_upgrades() {
    assertTrue(null.isDark(systemDark = true))
    assertFalse(null.isDark(systemDark = false))
  }
}
