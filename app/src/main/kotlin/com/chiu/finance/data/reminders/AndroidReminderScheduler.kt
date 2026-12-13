package com.chiu.finance.data.reminders

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.chiu.finance.domain.reminders.ReminderScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.ZonedDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidReminderScheduler
@Inject
constructor(@ApplicationContext private val context: Context) : ReminderScheduler {

  override fun schedule() {
    ReminderNotifications.createChannels(context)
    val now = ZonedDateTime.now()
    var next = now.with(LocalTime.of(9, 0))
    if (!next.isAfter(now)) next = next.plusDays(1)
    val delay = Duration.between(now, next).toMillis().coerceAtLeast(0)

    val request =
      PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
        .build()
    WorkManager.getInstance(context)
      .enqueueUniquePeriodicWork(
        WORK_NAME,
        ExistingPeriodicWorkPolicy.UPDATE,
        request,
      )
  }

  override fun cancel() {
    WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
  }

  companion object {
    const val WORK_NAME = "chiu-reminders"
  }
}
