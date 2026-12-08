package com.chiu.finance.core.ui

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.core.money.Grouping
import org.junit.Assert.assertEquals
import org.junit.Test

class GroupingOverrideTest {

  @Test
  fun automatic_uses_the_currency_default() {
    assertEquals(Grouping.INDIAN, effectiveGrouping(Currencies.INR, null))
    assertEquals(Grouping.WESTERN, effectiveGrouping(Currencies.USD, null))
  }

  @Test
  fun an_explicit_override_wins_over_the_currency_default() {
    assertEquals(Grouping.WESTERN, effectiveGrouping(Currencies.INR, Grouping.WESTERN))
    assertEquals(Grouping.INDIAN, effectiveGrouping(Currencies.USD, Grouping.INDIAN))
  }
}
