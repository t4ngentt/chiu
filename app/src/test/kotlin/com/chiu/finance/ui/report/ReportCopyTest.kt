package com.chiu.finance.ui.report

import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.report.CurrencyReport
import com.chiu.finance.ui.theme.ChiuTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReportCopyTest {

  @get:Rule val compose = createComposeRule()

  @Test
  fun currency_summary_is_built_from_string_resources_in_ui() {
    val report =
      CurrencyReport(
        currency = Currencies.INR,
        incomeMinorUnits = 50_000,
        expenseMinorUnits = 10_000,
        spendingMinorUnits = 10_000,
        p2pMinorUnits = 0,
        netMinorUnits = 40_000,
        previousSpendingMinorUnits = null,
        categories = emptyList(),
        trend = emptyList(),
        topMerchants = emptyList(),
      )
    compose.setContent {
      ChiuTheme { Text(currencyReportSummary("Dec 2026", report)) }
    }

    compose
      .onNodeWithText("In Dec 2026 you spent ₹100; net cash flow was ₹400.")
      .assertExists()
  }
}
