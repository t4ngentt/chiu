package com.chiu.finance.domain.reminders

enum class ReminderChannel {
  DUES,
  BUDGETS,
  REVIEW,
  BACKUP,
}

data class Reminder(
  val id: String,
  val channel: ReminderChannel,
  val title: String,
  val body: String,
)
