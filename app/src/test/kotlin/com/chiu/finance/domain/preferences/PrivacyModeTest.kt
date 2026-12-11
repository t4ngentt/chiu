package com.chiu.finance.domain.preferences

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivacyModeTest {

  @Test
  fun privacy_fails_closed_until_the_preference_loads() {
    assertTrue(bootstrapPrivacyMode(stored = null))
  }

  @Test
  fun a_loaded_preference_wins() {
    assertTrue(bootstrapPrivacyMode(stored = true))
    assertFalse(bootstrapPrivacyMode(stored = false))
  }
}
