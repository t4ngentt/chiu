package com.chiu.finance.domain.preferences

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LockTimeoutTest {

  @Test
  fun immediate_locks_on_any_return() {
    assertTrue(
      LockTimeoutPolicy.shouldLock(LockTimeout.IMMEDIATE, backgroundedAt = 100, now = 100)
    )
  }

  @Test
  fun fifteen_seconds_does_not_lock_before_the_timeout() {
    assertFalse(
      LockTimeoutPolicy.shouldLock(
        LockTimeout.FIFTEEN_SECONDS,
        backgroundedAt = 100,
        now = 15_099,
      )
    )
  }

  @Test
  fun fifteen_seconds_locks_at_the_timeout() {
    assertTrue(
      LockTimeoutPolicy.shouldLock(
        LockTimeout.FIFTEEN_SECONDS,
        backgroundedAt = 100,
        now = 15_100,
      )
    )
  }

  @Test
  fun sensitive_actions_need_both_the_lock_and_the_extra_prompt() {
    assertTrue(SensitiveActionPolicy.shouldAuthenticate(lockEnabled = true, requireAuth = true))
    assertFalse(SensitiveActionPolicy.shouldAuthenticate(lockEnabled = true, requireAuth = false))
    assertFalse(SensitiveActionPolicy.shouldAuthenticate(lockEnabled = false, requireAuth = true))
  }
}
