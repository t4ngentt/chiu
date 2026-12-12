package com.chiu.finance.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.chiu.finance.MainActivity
import com.chiu.finance.R

/**
 * One-tap quick expense. The whole card is the action so the widget stays legible at 2×1
 * and still works as a single large touch target.
 */
class ChiuQuickAddWidget : GlanceAppWidget() {

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    provideContent {
      val context = LocalContext.current
      Column(
        modifier =
          GlanceModifier.fillMaxSize()
            .background(ColorProvider(Color(0xFF0F3D2E)))
            .cornerRadius(16.dp)
            .clickable(
              actionStartActivity<MainActivity>(
                actionParametersOf(QUICK_ADD_KEY to true)
              )
            )
            .padding(12.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
      ) {
        Text(
          text = context.getString(R.string.widget_name),
          style =
            TextStyle(
              color = ColorProvider(Color(0xFFF7F3E7)),
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(GlanceModifier.height(2.dp))
        Text(
          text = context.getString(R.string.widget_quick_expense),
          style =
            TextStyle(
              color = ColorProvider(Color(0xFFBFD9C8)),
              fontSize = 12.sp,
            ),
        )
        Spacer(GlanceModifier.height(8.dp))
        Text(
          text = context.getString(R.string.widget_add_expense),
          style =
            TextStyle(
              color = ColorProvider(Color(0xFF0B2A20)),
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
            ),
          modifier =
            GlanceModifier.background(ColorProvider(Color(0xFF9FE3C0)))
              .cornerRadius(10.dp)
              .padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }
    }
  }
}

class ChiuWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = ChiuQuickAddWidget()
}

private val QUICK_ADD_KEY = ActionParameters.Key<Boolean>(QuickAdd.EXTRA_QUICK_ADD)
