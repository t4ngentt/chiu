package com.chiu.finance.data.reminders

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.chiu.finance.MainActivity
import com.chiu.finance.R
import com.chiu.finance.domain.reminders.Reminder
import com.chiu.finance.domain.reminders.ReminderChannel

object ReminderNotifications {

  const val CHANNEL_DUES = "chiu_dues"
  const val CHANNEL_BUDGETS = "chiu_budgets"
  const val CHANNEL_REVIEW = "chiu_review"
  const val CHANNEL_BACKUP = "chiu_backup"

  fun createChannels(context: Context) {
    val manager = context.getSystemService(NotificationManager::class.java) ?: return
    manager.createNotificationChannel(
      NotificationChannel(CHANNEL_DUES, "Due dates", NotificationManager.IMPORTANCE_DEFAULT).apply {
        description = "Card and loan payment reminders"
      }
    )
    manager.createNotificationChannel(
      NotificationChannel(CHANNEL_BUDGETS, "Budgets", NotificationManager.IMPORTANCE_DEFAULT).apply {
        description = "Budget pace alerts"
      }
    )
    manager.createNotificationChannel(
      NotificationChannel(CHANNEL_REVIEW, "Monthly review", NotificationManager.IMPORTANCE_LOW)
        .apply { description = "A gentle monthly review reminder" }
    )
    manager.createNotificationChannel(
      NotificationChannel(CHANNEL_BACKUP, "Backup", NotificationManager.IMPORTANCE_LOW)
        .apply { description = "Reminders to export a local backup" }
    )
  }

  /** Returns true when the notification was actually posted. */
  @SuppressLint("MissingPermission") // canNotify checks POST_NOTIFICATIONS and the channel state.
  fun post(context: Context, reminder: Reminder): Boolean {
    if (!canNotify(context)) return false
    createChannels(context)

    val intent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val pending =
      PendingIntent.getActivity(
        context,
        0,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    val notification =
      NotificationCompat.Builder(context, channelId(reminder.channel))
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle(reminder.title)
        .setContentText(reminder.body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(reminder.body))
        .setContentIntent(pending)
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .build()

    NotificationManagerCompat.from(context).notify(reminder.id.hashCode(), notification)
    return true
  }

  fun canNotify(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
      return false
    }
    return NotificationManagerCompat.from(context).areNotificationsEnabled()
  }

  private fun channelId(channel: ReminderChannel): String =
    when (channel) {
      ReminderChannel.DUES -> CHANNEL_DUES
      ReminderChannel.BUDGETS -> CHANNEL_BUDGETS
      ReminderChannel.REVIEW -> CHANNEL_REVIEW
      ReminderChannel.BACKUP -> CHANNEL_BACKUP
    }
}
