package com.chiu.finance.core.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.report.TrendPoint
import com.chiu.finance.ui.charts.CategoryBarRow
import com.chiu.finance.ui.charts.Sparkline
import com.chiu.finance.ui.charts.TrendChart
import com.chiu.finance.ui.theme.ChiuTheme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PrivacyGeometryTest {

  @get:Rule val compose = createComposeRule()

  private val masked = SemanticsMatcher.expectValue(GeometryPrivacyMasked, true)

  @Test
  fun pure_masking_removes_fraction_and_heat_levels_when_hidden() {
    assertEquals(0f, PrivacyGeometry.maskFraction(0.82f, hidden = true), 0f)
    assertEquals(0.82f, PrivacyGeometry.maskFraction(0.82f, hidden = false), 0f)
    assertEquals(0, PrivacyGeometry.maskHeatLevel(3, hidden = true))
    assertEquals(3, PrivacyGeometry.maskHeatLevel(3, hidden = false))
  }

  @Test
  fun privacy_mode_masks_sparkline_trend_and_category_bar_geometry() {
    val points =
      listOf(
        TrendPoint(LocalDate.of(2026, 12, 1), 10_000),
        TrendPoint(LocalDate.of(2026, 12, 2), 40_000),
        TrendPoint(LocalDate.of(2026, 12, 3), 20_000),
      )
    compose.setContent {
      ChiuTheme {
        CompositionLocalProvider(LocalPrivacy provides true) {
          Column {
            Sparkline(
              points = points,
              summary = "Balance trend",
              modifier = Modifier.testTag("sparkline"),
            )
            TrendChart(
              points = points,
              summary = "Balance trend",
              modifier = Modifier.testTag("trend"),
            )
            CategoryBarRow(
              name = "Food",
              amountMinorUnits = 25_000,
              currency = Currencies.INR,
              fraction = 0.8f,
              modifier = Modifier.testTag("bar"),
            )
          }
        }
      }
    }

    compose.onNodeWithTag("sparkline").assert(masked)
    compose.onNodeWithTag("trend").assert(masked)
    compose.onNodeWithTag("bar").assert(masked)
  }
}
