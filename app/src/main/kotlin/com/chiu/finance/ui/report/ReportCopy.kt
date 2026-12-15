package com.chiu.finance.ui.report

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.chiu.finance.R
import com.chiu.finance.core.money.MoneyFormatter
import com.chiu.finance.core.ui.LocalGrouping
import com.chiu.finance.core.ui.effectiveGrouping
import com.chiu.finance.domain.report.CategoryDrilldown
import com.chiu.finance.domain.report.CurrencyReport
import com.chiu.finance.domain.report.FlowReport

@Composable
fun currencyReportSummary(periodLabel: String, report: CurrencyReport): String {
  val grouping = effectiveGrouping(report.currency, LocalGrouping.current)
  val spent =
    MoneyFormatter.format(report.spendingMinorUnits, report.currency, grouping = grouping)
  val net =
    MoneyFormatter.format(report.netMinorUnits, report.currency, grouping = grouping)
  return stringResource(R.string.report_summary, periodLabel, spent, net)
}

@Composable
fun categoryDrilldownSummary(drilldown: CategoryDrilldown): String {
  val grouping = effectiveGrouping(drilldown.currency, LocalGrouping.current)
  val total =
    MoneyFormatter.format(drilldown.totalMinorUnits, drilldown.currency, grouping = grouping)
  return stringResource(
    R.string.report_drilldown_summary,
    drilldown.categoryName,
    total,
    drilldown.periodLabel,
  )
}

@Composable
fun flowReportSummary(periodLabel: String, report: FlowReport): String {
  if (report.totalMinorUnits == 0L) {
    return stringResource(R.string.flow_summary_empty, periodLabel)
  }
  val grouping = effectiveGrouping(report.currency, LocalGrouping.current)
  val totalIn =
    MoneyFormatter.format(report.totalInMinorUnits, report.currency, grouping = grouping)
  val totalOut =
    MoneyFormatter.format(report.totalOutMinorUnits, report.currency, grouping = grouping)
  val base = stringResource(R.string.flow_summary, periodLabel, totalIn, totalOut)
  val biggest =
    report.expenseNodes
      .filter { it.id != "saved" && it.id != "deficit" }
      .maxByOrNull { it.amountMinorUnits }
      ?: return base
  val biggestAmount =
    MoneyFormatter.format(biggest.amountMinorUnits, report.currency, grouping = grouping)
  return base + stringResource(R.string.flow_summary_biggest, biggest.label, biggestAmount)
}
