package com.chiu.finance.widget

import android.content.Context
import android.content.Intent
import com.chiu.finance.MainActivity

/** The widget's one-tap route into the transaction sheet. */
object QuickAdd {

  const val EXTRA_QUICK_ADD = "com.chiu.finance.extra.QUICK_ADD"

  fun intent(context: Context): Intent =
    Intent(context, MainActivity::class.java).apply {
      action = Intent.ACTION_MAIN
      addCategory(Intent.CATEGORY_LAUNCHER)
      putExtra(EXTRA_QUICK_ADD, WidgetToken.get(context))
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

  /**
   * Reads the request and removes it so rotation or recreation does not open a second sheet.
   * A missing or stale token is ignored: only an intent created by this install's widget
   * can open the unauthenticated express lane.
   */
  fun consume(context: Context, intent: Intent?): Boolean {
    val received = intent?.extras?.get(EXTRA_QUICK_ADD) as? String ?: return false
    intent.removeExtra(EXTRA_QUICK_ADD)
    return received == WidgetToken.get(context)
  }
}
