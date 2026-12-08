package com.chiu.finance.core.money

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyParserTest {

  @Test
  fun parses_whole_rupees() {
    assertEquals(1_23_400L, MoneyParser.parse("1234", Currencies.INR))
  }

  @Test
  fun parses_indian_grouping() {
    assertEquals(1_00_00_000L, MoneyParser.parse("1,00,000", Currencies.INR))
  }

  @Test
  fun parses_decimals() {
    assertEquals(1_23_456L, MoneyParser.parse("1234.56", Currencies.INR))
  }

  @Test
  fun ignores_the_currency_symbol() {
    assertEquals(1_23_450L, MoneyParser.parse("₹1,234.50", Currencies.INR))
  }

  @Test
  fun parses_usd_cents() {
    assertEquals(1_23_456L, MoneyParser.parse("\$1,234.56", Currencies.USD))
  }

  @Test
  fun respects_zero_decimal_currencies() {
    val jpy = Currency("JPY", "¥", minorUnits = 0, defaultGrouping = Grouping.WESTERN)

    assertEquals(1_234L, MoneyParser.parse("¥1,234", jpy))
  }

  @Test
  fun rounds_extra_decimals_half_up() {
    assertEquals(101L, MoneyParser.parse("1.005", Currencies.INR))
  }

  @Test
  fun rejects_blank_input() {
    assertNull(MoneyParser.parse("", Currencies.INR))
    assertNull(MoneyParser.parse("   ", Currencies.INR))
  }

  @Test
  fun rejects_text() {
    assertNull(MoneyParser.parse("abc", Currencies.INR))
  }

  @Test
  fun rejects_negative_amounts() {
    assertNull(MoneyParser.parse("-10", Currencies.INR))
  }

  @Test
  fun rejects_multiple_decimal_points() {
    assertNull(MoneyParser.parse("1.2.3", Currencies.INR))
  }
}
