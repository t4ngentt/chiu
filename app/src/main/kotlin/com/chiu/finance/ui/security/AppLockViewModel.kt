package com.chiu.finance.ui.security

import androidx.lifecycle.ViewModel

/**
 * Activity-scoped holder for the lock state. It survives configuration changes (rotation,
 * dark-mode/font-scale changes, foldable resize) so the user is not re-prompted, while a new
 * process gets a fresh ViewModel that fails closed until authentication succeeds.
 */
class AppLockViewModel : ViewModel() {
  val lockState = AppLockState(initialLocked = true)
}
