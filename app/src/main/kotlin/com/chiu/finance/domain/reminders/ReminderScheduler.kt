package com.chiu.finance.domain.reminders

/** Platform-free scheduling contract used by Settings and app startup. */
interface ReminderScheduler {
  fun schedule()

  fun cancel()
}
