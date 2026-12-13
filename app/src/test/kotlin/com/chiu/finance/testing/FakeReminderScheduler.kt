package com.chiu.finance.testing

import com.chiu.finance.domain.reminders.ReminderScheduler

class FakeReminderScheduler : ReminderScheduler {

  var schedules = 0
  var cancels = 0

  override fun schedule() {
    schedules += 1
  }

  override fun cancel() {
    cancels += 1
  }
}
