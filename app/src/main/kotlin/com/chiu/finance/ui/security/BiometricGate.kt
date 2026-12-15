package com.chiu.finance.ui.security

import android.app.Activity
import android.app.KeyguardManager
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.chiu.finance.R

/**
 * Android prompt adapter. API 30+ uses strong biometrics or device credential in one prompt;
 * older versions use the legacy prompt with the device-credential fallback, and a Keyguard
 * intent is the last resort when no biometric hardware is present.
 */
class BiometricGate(private val activity: FragmentActivity) {

  private var onSuccess: (() -> Unit)? = null
  private var onFailure: (() -> Unit)? = null
  private var onCancel: (() -> Unit)? = null
  private var prompt: BiometricPrompt? = null

  fun authenticate(
    onSuccess: () -> Unit,
    onFailure: () -> Unit,
    onCancel: () -> Unit = {},
  ) {
    this.onSuccess = onSuccess
    this.onFailure = onFailure
    this.onCancel = onCancel
    val builder =
      BiometricPrompt.PromptInfo.Builder()
        .setTitle(activity.getString(R.string.lock_title))
        .setSubtitle(activity.getString(R.string.lock_body))
    when (biometricPolicy()) {
      BiometricMode.STRONG_WITH_DEVICE_CREDENTIAL ->
        builder.setAllowedAuthenticators(
          BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
      BiometricMode.LEGACY_WITH_DEVICE_CREDENTIAL -> {
        @Suppress("DEPRECATION") builder.setDeviceCredentialAllowed(true)
      }
    }

    val activePrompt =
      BiometricPrompt(
        activity,
        ContextCompat.getMainExecutor(activity),
        object : BiometricPrompt.AuthenticationCallback() {
          override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            succeed()
          }

          override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            when (biometricErrorOutcome(errorCode)) {
              BiometricOutcome.FALLBACK_DEVICE_CREDENTIAL -> deviceCredential()
              BiometricOutcome.CANCEL -> cancelled()
              BiometricOutcome.FAILURE -> fail()
            }
          }
        },
      )
    prompt = activePrompt
    try {
      activePrompt.authenticate(builder.build())
    } catch (_: Exception) {
      prompt = null
      deviceCredential()
    }
  }

  /** Drops the prompt and callbacks when the activity is going away. */
  fun cancel() {
    prompt?.cancelAuthentication()
    prompt = null
    clear()
  }

  /** Returns true when the result belongs to the device-credential fallback. */
  fun handleActivityResult(requestCode: Int, resultCode: Int): Boolean {
    if (requestCode != DEVICE_CREDENTIAL_REQUEST) return false
    when (resultCode) {
      Activity.RESULT_OK -> succeed()
      Activity.RESULT_CANCELED -> cancelled()
      else -> fail()
    }
    return true
  }

  private fun deviceCredential() {
    val keyguard = activity.getSystemService(KeyguardManager::class.java)
    val intent =
      keyguard
        ?.takeIf { it.isDeviceSecure }
        ?.createConfirmDeviceCredentialIntent(
          activity.getString(R.string.lock_title),
          activity.getString(R.string.lock_body),
        )
    if (intent == null) {
      fail()
    } else {
      activity.startActivityForResult(intent, DEVICE_CREDENTIAL_REQUEST)
    }
  }

  private fun succeed() {
    val callback = onSuccess
    prompt = null
    clear()
    callback?.invoke()
  }

  private fun fail() {
    val callback = onFailure
    prompt = null
    clear()
    callback?.invoke()
  }

  private fun cancelled() {
    val callback = onCancel
    prompt = null
    clear()
    callback?.invoke()
  }

  private fun clear() {
    onSuccess = null
    onFailure = null
    onCancel = null
  }

  private fun biometricPolicy(): BiometricMode =
    com.chiu.finance.ui.security.biometricPolicy(Build.VERSION.SDK_INT)

  companion object {
    const val DEVICE_CREDENTIAL_REQUEST = 41_001
  }
}
