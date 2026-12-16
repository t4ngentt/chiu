package com.chiu.finance.ui.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockViewModelTest {

  @Test
  fun a_fresh_view_model_fails_closed() {
    assertTrue(AppLockViewModel().lockState.locked.value)
  }

  @Test
  fun unlocking_keeps_state_on_the_activity_scoped_view_model() {
    val viewModel = AppLockViewModel()

    viewModel.lockState.onAuthenticationSucceeded()

    assertFalse(viewModel.lockState.locked.value)
  }

  @Test
  fun process_death_creates_a_new_locked_view_model() {
    val beforeDeath = AppLockViewModel()
    beforeDeath.lockState.onAuthenticationSucceeded()
    assertFalse(beforeDeath.lockState.locked.value)

    val afterDeath = AppLockViewModel()

    assertTrue(afterDeath.lockState.locked.value)
  }
}
