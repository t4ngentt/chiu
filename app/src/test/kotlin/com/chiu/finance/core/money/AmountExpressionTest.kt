package com.chiu.finance.core.money

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class AmountExpressionTest {

  private val inr = Currencies.INR
  private val jpy = Currency("JPY", "¥", minorUnits = 0)

  private fun value(input: String, currency: Currency = inr): Long =
    (AmountExpression.evaluate(input, currency) as AmountExpressionResult.Success).minorUnits

  private fun error(input: String, currency: Currency = inr): AmountExpressionError =
    (AmountExpression.evaluate(input, currency) as AmountExpressionResult.Failure).error

  @Test
  fun multiplication_and_division_run_before_addition_and_subtraction() {
    assertEquals(1_400L, value("2 + 3 × 4"))
    assertEquals(1_400L, value("2 + 3 * 4"))
    assertEquals(1_400L, value("3 × 4 + 2"))
    assertEquals(500L, value("10 − 2 × 5 + 5"))
  }

  @Test
  fun parentheses_override_precedence() {
    assertEquals(2_000L, value("(2 + 3) × 4"))
    assertEquals(1_400L, value("2 + (3 × 4)"))
    assertEquals(1_000L, value("((2 + 3) × 4) ÷ 2"))
  }

  @Test
  fun equal_precedence_operators_are_left_associative() {
    assertEquals(500L, value("10 - 2 - 3"))
    assertEquals(200L, value("20 ÷ 5 ÷ 2"))
  }

  @Test
  fun decimals_round_once_to_currency_minor_units_half_up() {
    assertEquals(30L, value("0.1 + 0.2"))
    assertEquals(250L, value("10 ÷ 4"))
    assertEquals(101L, value("1.005"))
    assertEquals(100L, value("1.004"))
    assertEquals(250L, value("10 / 4"))
  }

  @Test
  fun zero_decimal_currencies_round_to_whole_units() {
    assertEquals(3L, value("10 ÷ 3", jpy))
    assertEquals(3L, value("1.5 × 2", jpy))
  }

  @Test
  fun trailing_decimal_point_is_accepted_like_the_amount_parser() {
    assertEquals(1_200L, value("12."))
    assertEquals(1_250L, value("12.5"))
    assertEquals(1_200L, value("(10. + 2.)"))
  }

  @Test
  fun unary_signs_are_supported_when_the_result_stays_positive() {
    assertEquals(500L, value("-5 + 10"))
    assertEquals(1_000L, value("+5 × 2"))
    assertEquals(500L, value("2 × (-5 + 10) ÷ 2"))
  }

  @Test
  fun invalid_inputs_return_typed_errors() {
    assertEquals(AmountExpressionError.Empty, error(""))
    assertEquals(AmountExpressionError.Empty, error("   "))
    assertEquals(AmountExpressionError.InvalidSyntax, error("2 +"))
    assertEquals(AmountExpressionError.InvalidSyntax, error("2 + × 3"))
    assertEquals(AmountExpressionError.InvalidSyntax, error("2(3)"))
    assertEquals(AmountExpressionError.InvalidSyntax, error("abc"))
    assertEquals(AmountExpressionError.InvalidSyntax, error("2..5"))
    assertEquals(AmountExpressionError.InvalidSyntax, error("1e3"))
    assertEquals(AmountExpressionError.UnbalancedParentheses, error("(2 + 3"))
    assertEquals(AmountExpressionError.UnbalancedParentheses, error("2 + 3)"))
    assertEquals(AmountExpressionError.DivideByZero, error("1 ÷ 0"))
    assertEquals(AmountExpressionError.NonPositive, error("5 - 5"))
    assertEquals(AmountExpressionError.NonPositive, error("0"))
    assertEquals(AmountExpressionError.NonPositive, error("2 × -3"))
    assertEquals(AmountExpressionError.TooLarge, error("999999999999999999999999"))
  }

  @Test
  fun results_are_not_computed_with_floating_point() {
    // 0.1 + 0.2 in binary floating point is 0.30000000000000004.
    val result = AmountExpression.evaluate("0.1 + 0.2", inr) as AmountExpressionResult.Success
    assertEquals(BigDecimal("0.30").movePointRight(2).toLong(), result.minorUnits)
  }
}
