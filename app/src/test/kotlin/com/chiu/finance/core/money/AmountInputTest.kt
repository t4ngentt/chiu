package com.chiu.finance.core.money

import org.junit.Assert.assertEquals
import org.junit.Test

class AmountInputTest {

  @Test
  fun strips_symbols_grouping_and_spaces() {
    assertEquals("1234567.89", AmountInput.sanitize("₹12,34,567.89", 2))
    assertEquals("1234567.89", AmountInput.sanitize("\$ 1,234,567.89", 2))
  }

  @Test
  fun keeps_one_decimal_point_and_limits_the_fraction() {
    assertEquals("12.34", AmountInput.sanitize("12.345", 2))
    assertEquals("12.34", AmountInput.sanitize("12.3.4", 2))
    assertEquals("12.", AmountInput.sanitize("12..", 2))
  }

  @Test
  fun allows_a_leading_decimal_point() {
    assertEquals(".5", AmountInput.sanitize(".5", 2))
    assertEquals(".50", AmountInput.sanitize(".50", 2))
  }

  @Test
  fun drops_redundant_leading_zeroes() {
    assertEquals("123", AmountInput.sanitize("000123", 2))
    assertEquals("0.50", AmountInput.sanitize("000.50", 2))
  }

  @Test
  fun zero_decimal_currencies_reject_the_decimal_point() {
    assertEquals("1234", AmountInput.sanitize("1,234.56", 0))
  }

  @Test
  fun caps_absurdly_long_integer_input() {
    val input = "9".repeat(AmountInput.MAX_INTEGER_DIGITS + 10)
    assertEquals(AmountInput.MAX_INTEGER_DIGITS, AmountInput.sanitize(input, 2).length)
  }
}
