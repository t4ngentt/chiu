package com.chiu.finance.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager

/** Re-renders live widgets after a preference that affects their appearance changes. */
object WidgetRefresh {
  suspend fun refresh(context: Context) {
    runCatching {
      val manager = GlanceAppWidgetManager(context)
      val ids = manager.getGlanceIds(ChiuQuickAddWidget::class.java)
      if (ids.isEmpty()) return
      val widget = ChiuQuickAddWidget()
      ids.forEach { id -> widget.update(context, id) }
    }
  }
}
