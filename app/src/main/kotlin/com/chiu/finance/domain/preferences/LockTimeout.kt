package com.chiu.finance.domain.preferences

/**
 * How long Chiu may sit in the background before the biometric gate is shown again.
 * [millis] is the elapsed time threshold; `IMMEDIATE` locks on the next resume.
 */
enum class LockTimeout(val millis: Long) {
  IMMEDIATE(0),
  FIFTEEN_SECONDS(15_000),
  THIRTY_SECONDS(30_000),
  ONE_MINUTE(60_000),
  FIVE_MINUTES(300_000),
}

object LockTimeoutPolicy {
  fun shouldLock(timeout: LockTimeout, backgroundedAt: Long, now: Long): Boolean =
    now - backgroundedAt >= timeout.millis
}
