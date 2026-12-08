package com.chiu.finance.core.money

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatterTest {

  @Test
  fun formats_zero() {
    assertEquals("₹0", MoneyFormatter.format(0))
  }

  @Test
  fun formats_under_a_thousand() {
    assertEquals("₹999", MoneyFormatter.format(99_900))
  }

  @Test
  fun groups_thousands() {
    assertEquals("₹1,000", MoneyFormatter.format(1_00_000))
  }

  @Test
  fun groups_lakh() {
    assertEquals("₹1,00,000", MoneyFormatter.format(1_00_00_000))
  }

  @Test
  fun groups_crore() {
    assertEquals("₹1,00,00,000", MoneyFormatter.format(1_00_00_00_000))
  }

  @Test
  fun formats_negative_amounts() {
    assertEquals("-₹1,23,456", MoneyFormatter.format(-1_23_45_600))
  }

  @Test
  fun shows_paise_when_requested() {
    assertEquals("₹1,234.56", MoneyFormatter.format(1_23_456, showPaise = true))
  }

  @Test
  fun rounds_half_up_when_paise_are_hidden() {
    assertEquals("₹124", MoneyFormatter.format(12_350))
  }
}
