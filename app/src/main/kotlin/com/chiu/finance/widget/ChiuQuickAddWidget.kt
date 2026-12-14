package com.chiu.finance.widget

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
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
import com.chiu.finance.data.preferences.settingsDataStore
import com.chiu.finance.data.preferences.toUserPreferences
import com.chiu.finance.domain.preferences.ThemeMode
import com.chiu.finance.domain.preferences.UserPreferences
import com.chiu.finance.domain.preferences.isDark
import com.chiu.finance.ui.theme.EmeraldDark
import com.chiu.finance.ui.theme.EmeraldLight
import com.chiu.finance.ui.theme.InkDark
import com.chiu.finance.ui.theme.InkLight
import com.chiu.finance.ui.theme.MutedInkDark
import com.chiu.finance.ui.theme.MutedInkLight
import com.chiu.finance.ui.theme.PaperLight
import com.chiu.finance.ui.theme.SurfaceDark
import kotlinx.coroutines.flow.first

/**
 * One-tap quick expense. The whole card is the action so the widget stays legible at 2×1
 * and still works as a single large touch target.
 */
class ChiuQuickAddWidget : GlanceAppWidget() {

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val preferences =
      runCatching {
          context.settingsDataStore.data.first().toUserPreferences()
        }
        .getOrDefault(UserPreferences())
    val systemDark =
      (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    val largeText = context.resources.configuration.fontScale >= 1.5f
    val quickAddToken = WidgetToken.get(context)
    val palette =
      widgetPalette(
        useThemeColors = preferences.widgetUseThemeColors,
        themeMode = preferences.themeMode,
        systemDark = systemDark,
      )

    provideContent {
      val context = LocalContext.current
      val compact =
        largeText || LocalSize.current.height < 70.dp || LocalSize.current.width < 150.dp
      Column(
        modifier =
          GlanceModifier.fillMaxSize()
            .background(ColorProvider(palette.background))
            .cornerRadius(16.dp)
            .clickable(
              actionStartActivity<MainActivity>(
                actionParametersOf(QUICK_ADD_KEY to quickAddToken)
              )
            )
            .padding(if (compact) 8.dp else 12.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
      ) {
        Text(
          text = context.getString(R.string.widget_name),
          style =
            TextStyle(
              color = ColorProvider(palette.title),
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
            ),
          maxLines = if (compact) 2 else 1,
        )
        if (!compact) {
          Spacer(GlanceModifier.height(2.dp))
          Text(
            text = context.getString(R.string.widget_quick_expense),
            style =
              TextStyle(
                color = ColorProvider(palette.subtitle),
                fontSize = 12.sp,
              ),
            maxLines = 1,
          )
        }
        Spacer(GlanceModifier.height(if (compact) 4.dp else 8.dp))
        Text(
          text = context.getString(R.string.widget_add_expense),
          style =
            TextStyle(
              color = ColorProvider(palette.buttonText),
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
            ),
          maxLines = if (compact) 2 else 1,
          modifier =
            GlanceModifier.background(ColorProvider(palette.buttonBackground))
              .cornerRadius(10.dp)
              .padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }
    }
  }
}

internal data class WidgetPalette(
  val background: Color,
  val title: Color,
  val subtitle: Color,
  val buttonBackground: Color,
  val buttonText: Color,
)

internal fun widgetPalette(
  useThemeColors: Boolean,
  themeMode: ThemeMode?,
  systemDark: Boolean,
): WidgetPalette {
  if (!useThemeColors) {
    return WidgetPalette(
      background = Color(0xFF0F3D2E),
      title = Color(0xFFF7F3E7),
      subtitle = Color(0xFFBFD9C8),
      buttonBackground = Color(0xFF9FE3C0),
      buttonText = Color(0xFF0B2A20),
    )
  }
  return if (themeMode.isDark(systemDark)) {
    WidgetPalette(
      background = SurfaceDark,
      title = InkDark,
      subtitle = MutedInkDark,
      buttonBackground = EmeraldDark,
      buttonText = Color(0xFF06251F),
    )
  } else {
    WidgetPalette(
      background = PaperLight,
      title = InkLight,
      subtitle = MutedInkLight,
      buttonBackground = EmeraldLight,
      buttonText = Color.White,
    )
  }
}

class ChiuWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = ChiuQuickAddWidget()
}

private val QUICK_ADD_KEY = ActionParameters.Key<String>(QuickAdd.EXTRA_QUICK_ADD)
