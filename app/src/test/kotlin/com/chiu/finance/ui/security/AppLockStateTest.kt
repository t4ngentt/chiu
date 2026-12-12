package com.chiu.finance.ui.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockStateTest {

  @Test
  fun backgrounding_locks_when_enabled() {
    val state = AppLockState(initialLocked = false)

    state.lock(enabled = true)

    assertTrue(state.locked.value)
  }

  @Test
  fun backgrounding_does_nothing_when_disabled() {
    val state = AppLockState(initialLocked = false)

    state.lock(enabled = false)

    assertFalse(state.locked.value)
  }

  @Test
  fun success_unlocks_and_failure_keeps_the_app_locked() {
    val state = AppLockState(initialLocked = true)

    state.onAuthenticationFailed()
    assertTrue(state.locked.value)

    state.onAuthenticationSucceeded()
    assertFalse(state.locked.value)
  }
}
