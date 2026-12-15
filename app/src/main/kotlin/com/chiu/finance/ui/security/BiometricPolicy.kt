package com.chiu.finance.ui.security

import android.os.Build
import androidx.biometric.BiometricPrompt

enum class BiometricMode {
  /** API 30+: strong biometrics or device credential, handled by one prompt. */
  STRONG_WITH_DEVICE_CREDENTIAL,

  /** API 26–29: legacy prompt configured to allow the device credential fallback. */
  LEGACY_WITH_DEVICE_CREDENTIAL,
}

enum class BiometricOutcome {
  FALLBACK_DEVICE_CREDENTIAL,
  CANCEL,
  FAILURE,
}

fun biometricPolicy(sdk: Int = Build.VERSION.SDK_INT): BiometricMode =
  if (sdk >= Build.VERSION_CODES.R) {
    BiometricMode.STRONG_WITH_DEVICE_CREDENTIAL
  } else {
    BiometricMode.LEGACY_WITH_DEVICE_CREDENTIAL
  }

fun biometricErrorOutcome(errorCode: Int): BiometricOutcome =
  when (errorCode) {
    BiometricPrompt.ERROR_NO_BIOMETRICS,
    BiometricPrompt.ERROR_HW_NOT_PRESENT -> BiometricOutcome.FALLBACK_DEVICE_CREDENTIAL
    BiometricPrompt.ERROR_USER_CANCELED,
    BiometricPrompt.ERROR_NEGATIVE_BUTTON -> BiometricOutcome.CANCEL
    else -> BiometricOutcome.FAILURE
  }
