package com.chiu.finance.ui.security

import androidx.biometric.BiometricPrompt
import org.junit.Assert.assertEquals
import org.junit.Test

class BiometricPolicyTest {

  @Test
  fun user_cancellation_is_not_a_failure() {
    assertEquals(
      BiometricOutcome.CANCEL,
      biometricErrorOutcome(BiometricPrompt.ERROR_USER_CANCELED),
    )
    assertEquals(
      BiometricOutcome.CANCEL,
      biometricErrorOutcome(BiometricPrompt.ERROR_NEGATIVE_BUTTON),
    )
  }

  @Test
  fun missing_hardware_falls_back_to_device_credential() {
    assertEquals(
      BiometricOutcome.FALLBACK_DEVICE_CREDENTIAL,
      biometricErrorOutcome(BiometricPrompt.ERROR_NO_BIOMETRICS),
    )
    assertEquals(
      BiometricOutcome.FALLBACK_DEVICE_CREDENTIAL,
      biometricErrorOutcome(BiometricPrompt.ERROR_HW_NOT_PRESENT),
    )
  }

  @Test
  fun other_errors_are_real_failures() {
    assertEquals(
      BiometricOutcome.FAILURE,
      biometricErrorOutcome(BiometricPrompt.ERROR_LOCKOUT),
    )
  }

  @Test
  fun api_30_and_up_use_strong_biometrics_with_device_credential() {
    assertEquals(
      BiometricMode.STRONG_WITH_DEVICE_CREDENTIAL,
      biometricPolicy(30),
    )
  }

  @Test
  fun older_apis_use_the_legacy_prompt_with_device_credential_fallback() {
    assertEquals(
      BiometricMode.LEGACY_WITH_DEVICE_CREDENTIAL,
      biometricPolicy(29),
    )
    assertEquals(
      BiometricMode.LEGACY_WITH_DEVICE_CREDENTIAL,
      biometricPolicy(26),
    )
  }
}
