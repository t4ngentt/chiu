package com.chiu.finance.core.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.chiu.finance.core.money.Currency
import com.chiu.finance.core.money.Grouping

/** App-wide grouping override. Null means "automatic" (use the currency's default). */
val LocalGrouping = staticCompositionLocalOf<Grouping?> { null }

fun effectiveGrouping(currency: Currency, override: Grouping?): Grouping =
  override ?: currency.defaultGrouping
