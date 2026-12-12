package com.chiu.finance.ui.security

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The lock is intentionally tiny and pure: the activity owns the prompt, this owns the
 * answer to "may the app content render right now?".
 */
class AppLockState(initialLocked: Boolean) {

  private val _locked = MutableStateFlow(initialLocked)
  val locked: StateFlow<Boolean> = _locked.asStateFlow()

  fun lock(enabled: Boolean) {
    if (enabled) _locked.value = true
  }

  fun onAuthenticationSucceeded() {
    _locked.value = false
  }

  fun onAuthenticationFailed() {
    _locked.value = true
  }
}
