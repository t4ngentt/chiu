package com.chiu.finance.ui.transactions

import com.chiu.finance.domain.account.SpendClass
import java.time.LocalDate

/** Advanced ledger filters. Null means "any"; the type filter stays separate. */
data class TransactionFilters(
  val accountId: String? = null,
  val categoryId: String? = null,
  val tagId: String? = null,
  val startDate: LocalDate? = null,
  val endDate: LocalDate? = null,
  val minAmountMinorUnits: Long? = null,
  val maxAmountMinorUnits: Long? = null,
  val merchant: String? = null,
  val spendClass: SpendClass? = null,
  val currencyCode: String? = null,
) {
  val activeCount: Int
    get() =
      listOfNotNull(
          accountId,
          categoryId,
          tagId,
          startDate,
          endDate,
          minAmountMinorUnits,
          maxAmountMinorUnits,
          merchant,
          spendClass,
          currencyCode,
        )
        .size

  val isEmpty: Boolean
    get() = activeCount == 0
}
