package com.chiu.finance.ui.security

import android.os.Build

enum class BiometricMode {
  /** API 30+: strong biometrics or device credential, handled by one prompt. */
  STRONG_WITH_DEVICE_CREDENTIAL,

  /** API 26–29: legacy prompt configured to allow the device credential fallback. */
  LEGACY_WITH_DEVICE_CREDENTIAL,
}

fun biometricPolicy(sdk: Int = Build.VERSION.SDK_INT): BiometricMode =
  if (sdk >= Build.VERSION_CODES.R) {
    BiometricMode.STRONG_WITH_DEVICE_CREDENTIAL
  } else {
    BiometricMode.LEGACY_WITH_DEVICE_CREDENTIAL
  }
