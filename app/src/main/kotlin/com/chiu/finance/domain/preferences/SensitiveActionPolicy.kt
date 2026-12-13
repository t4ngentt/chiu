package com.chiu.finance.domain.preferences

/**
 * Sensitive actions such as exporting the ledger or deleting everything should ask for the
 * same credential as the app lock, but only when both the lock and the extra prompt are on.
 */
object SensitiveActionPolicy {
  fun shouldAuthenticate(lockEnabled: Boolean, requireAuth: Boolean): Boolean =
    lockEnabled && requireAuth
}
