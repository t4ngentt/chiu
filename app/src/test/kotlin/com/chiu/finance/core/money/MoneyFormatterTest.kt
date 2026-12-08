package com.chiu.finance.core.money

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class MoneyFormatterTest {

  @Test
  fun formats_inr_zero() {
    assertEquals("₹0", MoneyFormatter.format(0, Currencies.INR))
  }

  @Test
  fun groups_inr_thousands() {
    assertEquals("₹1,000", MoneyFormatter.format(1_00_000, Currencies.INR))
  }

  @Test
  fun groups_inr_lakh() {
    assertEquals("₹1,00,000", MoneyFormatter.format(1_00_00_000, Currencies.INR))
  }

  @Test
  fun groups_inr_crore() {
    assertEquals("₹1,00,00,000", MoneyFormatter.format(1_00_00_00_000, Currencies.INR))
  }

  @Test
  fun formats_inr_negative_amounts() {
    assertEquals("-₹1,23,456", MoneyFormatter.format(-1_23_45_600, Currencies.INR))
  }

  @Test
  fun shows_inr_paise_when_requested() {
    assertEquals(
      "₹1,234.56",
      MoneyFormatter.format(1_23_456, Currencies.INR, showMinorUnits = true),
    )
  }

  @Test
  fun rounds_inr_half_up_when_paise_are_hidden() {
    assertEquals("₹124", MoneyFormatter.format(12_350, Currencies.INR))
  }

  @Test
  fun formats_input_without_symbol_grouping_or_trailing_zeroes() {
    assertEquals("1234.56", MoneyFormatter.forInput(1_23_456, Currencies.INR))
    assertEquals("1000", MoneyFormatter.forInput(1_00_000, Currencies.INR))
    assertEquals("0", MoneyFormatter.forInput(0, Currencies.USD))
  }

  @Test
  fun formats_usd_zero() {
    assertEquals("\$0", MoneyFormatter.format(0, Currencies.USD))
  }

  @Test
  fun groups_usd_thousands() {
    assertEquals("\$1,000", MoneyFormatter.format(1_00_000, Currencies.USD))
  }

  @Test
  fun groups_usd_millions() {
    assertEquals("\$1,000,000", MoneyFormatter.format(1_00_00_00_00, Currencies.USD))
  }

  @Test
  fun formats_usd_negative_amounts() {
    assertEquals(
      "-\$1,234.56",
      MoneyFormatter.format(-1_23_456, Currencies.USD, showMinorUnits = true),
    )
  }

  @Test
  fun shows_usd_cents_when_requested() {
    assertEquals(
      "\$1,234.56",
      MoneyFormatter.format(1_23_456, Currencies.USD, showMinorUnits = true),
    )
  }

  @Test
  fun usd_can_use_indian_grouping_when_selected() {
    assertEquals(
      "\$10,00,000",
      MoneyFormatter.format(1_00_00_00_00, Currencies.USD, grouping = Grouping.INDIAN),
    )
  }

  @Test
  fun inr_can_use_western_grouping_when_selected() {
    assertEquals(
      "₹100,000",
      MoneyFormatter.format(1_00_00_000, Currencies.INR, grouping = Grouping.WESTERN),
    )
  }

  @Test
  fun supports_a_new_currency_without_changing_the_formatter() {
    val gbp = Currency("GBP", "£", minorUnits = 2, defaultGrouping = Grouping.WESTERN)

    assertEquals("£1,234.56", MoneyFormatter.format(1_23_456, gbp, showMinorUnits = true))
  }

  @Test
  fun supports_zero_decimal_currencies() {
    val jpy = Currency("JPY", "¥", minorUnits = 0, defaultGrouping = Grouping.WESTERN)

    assertEquals("¥1,234", MoneyFormatter.format(1_234, jpy))
    assertEquals("¥1,234", MoneyFormatter.format(1_234, jpy, showMinorUnits = true))
  }

  @Test
  fun currencies_can_be_looked_up_by_code_case_insensitively() {
    assertSame(Currencies.INR, Currencies.byCode("inr"))
    assertSame(Currencies.USD, Currencies.byCode("USD"))
    assertNull(Currencies.byCode("XYZ"))
  }

  @Test
  fun currency_codes_are_stable_strings() {
    assertEquals("INR", Currencies.INR.code)
    assertEquals("USD", Currencies.USD.code)
  }
}
