package com.chiu.finance.ui.charts

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.ui.LocalPrivacy
import com.chiu.finance.domain.report.TrendPoint
import com.chiu.finance.ui.theme.ChiuTheme
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ChartAlternativesTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun trend_data_disclosure_lists_every_point_only_when_expanded() {
    val points =
      listOf(
        TrendPoint(LocalDate.of(2026, 12, 1), 10_000),
        TrendPoint(LocalDate.of(2026, 12, 2), 25_000),
      )
    compose.setContent {
      ChiuTheme {
        CompositionLocalProvider(LocalPrivacy provides false) {
          TrendDataDisclosure(points = points, currency = Currencies.INR)
        }
      }
    }

    compose.onNodeWithText("Data table").assertExists()
    compose.onNodeWithText("1 Dec").assertDoesNotExist()

    compose.onNodeWithText("Data table").performClick()
    compose.waitForIdle()

    compose.onNodeWithText("1 Dec").assertExists()
    compose.onNodeWithText("2 Dec").assertExists()
  }
}
