package com.chiu.finance.ui.security

import org.junit.Assert.assertEquals
import org.junit.Test

class BiometricPolicyTest {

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
