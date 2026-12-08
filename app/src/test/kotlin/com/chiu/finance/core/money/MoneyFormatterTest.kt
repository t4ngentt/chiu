package com.chiu.finance.core.money

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatterTest {

  @Test
  fun formats_inr_zero() {
    assertEquals("₹0", MoneyFormatter.format(0, Currency.INR))
  }

  @Test
  fun groups_inr_thousands() {
    assertEquals("₹1,000", MoneyFormatter.format(1_00_000, Currency.INR))
  }

  @Test
  fun groups_inr_lakh() {
    assertEquals("₹1,00,000", MoneyFormatter.format(1_00_00_000, Currency.INR))
  }

  @Test
  fun groups_inr_crore() {
    assertEquals("₹1,00,00,000", MoneyFormatter.format(1_00_00_00_000, Currency.INR))
  }

  @Test
  fun formats_inr_negative_amounts() {
    assertEquals("-₹1,23,456", MoneyFormatter.format(-1_23_45_600, Currency.INR))
  }

  @Test
  fun shows_inr_paise_when_requested() {
    assertEquals("₹1,234.56", MoneyFormatter.format(1_23_456, Currency.INR, showMinorUnits = true))
  }

  @Test
  fun rounds_inr_half_up_when_paise_are_hidden() {
    assertEquals("₹124", MoneyFormatter.format(12_350, Currency.INR))
  }

  @Test
  fun formats_usd_zero() {
    assertEquals("\$0", MoneyFormatter.format(0, Currency.USD))
  }

  @Test
  fun groups_usd_thousands() {
    assertEquals("\$1,000", MoneyFormatter.format(1_00_000, Currency.USD))
  }

  @Test
  fun groups_usd_millions() {
    assertEquals("\$1,000,000", MoneyFormatter.format(1_00_00_00_00, Currency.USD))
  }

  @Test
  fun formats_usd_negative_amounts() {
    assertEquals(
      "-\$1,234.56",
      MoneyFormatter.format(-1_23_456, Currency.USD, showMinorUnits = true),
    )
  }

  @Test
  fun shows_usd_cents_when_requested() {
    assertEquals("\$1,234.56", MoneyFormatter.format(1_23_456, Currency.USD, showMinorUnits = true))
  }

  @Test
  fun usd_can_use_indian_grouping_when_selected() {
    assertEquals(
      "\$10,00,000",
      MoneyFormatter.format(1_00_00_00_00, Currency.USD, grouping = Grouping.INDIAN),
    )
  }

  @Test
  fun inr_can_use_western_grouping_when_selected() {
    assertEquals(
      "₹100,000",
      MoneyFormatter.format(1_00_00_000, Currency.INR, grouping = Grouping.WESTERN),
    )
  }
}
