package com.chiu.finance.ui.compare

import com.chiu.finance.domain.account.SpendClass
import com.chiu.finance.domain.report.ComparisonRow
import com.chiu.finance.domain.report.ComparisonTarget
import com.chiu.finance.domain.report.ReportPeriod
import com.chiu.finance.ui.transactions.TransactionFilters

/** Builds the exact Transactions filters for a drillable comparison row. */
fun comparisonDrilldownFilters(
  row: ComparisonRow,
  period: ReportPeriod,
  currencyCode: String,
): TransactionFilters? {
  if (!row.isDrillable) return null
  val target = row.target ?: return null
  return TransactionFilters(
    categoryId = (target as? ComparisonTarget.Category)?.categoryId,
    tagId = (target as? ComparisonTarget.Tag)?.tagId,
    merchant = (target as? ComparisonTarget.Merchant)?.merchant,
    startDate = period.start,
    endDate = period.endInclusive,
    spendClass = SpendClass.SPEND,
    currencyCode = currencyCode,
  )
}
