package com.chiu.finance.core.money

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

enum class AmountExpressionError {
  Empty,
  InvalidSyntax,
  UnbalancedParentheses,
  DivideByZero,
  NonPositive,
  TooLarge,
}

sealed interface AmountExpressionResult {
  data class Success(val minorUnits: Long) : AmountExpressionResult

  data class Failure(val error: AmountExpressionError) : AmountExpressionResult
}

/**
 * Evaluates a small BODMAS arithmetic expression with parentheses and the four basic
 * operations. Uses exact/high-precision decimal math and rounds once to the currency's minor
 * units.
 */
object AmountExpression {

  private val CONTEXT = MathContext(34)
  private const val MAX_INPUT_LENGTH = 200

  fun evaluate(input: String, currency: Currency): AmountExpressionResult {
    val cleaned = input.filterNot { it.isWhitespace() }
    if (cleaned.isEmpty()) return AmountExpressionResult.Failure(AmountExpressionError.Empty)
    if (cleaned.length > MAX_INPUT_LENGTH) {
      return AmountExpressionResult.Failure(AmountExpressionError.InvalidSyntax)
    }
    val parser = Parser(cleaned)
    return try {
      val value = parser.parse()
      if (value.signum() <= 0) {
        return AmountExpressionResult.Failure(AmountExpressionError.NonPositive)
      }
      val rounded =
        value.movePointRight(currency.minorUnits).setScale(0, RoundingMode.HALF_UP)
      val minor =
        try {
          rounded.longValueExact()
        } catch (_: ArithmeticException) {
          return AmountExpressionResult.Failure(AmountExpressionError.TooLarge)
        }
      if (minor <= 0) {
        AmountExpressionResult.Failure(AmountExpressionError.NonPositive)
      } else {
        AmountExpressionResult.Success(minor)
      }
    } catch (failure: ExpressionFailure) {
      AmountExpressionResult.Failure(failure.error)
    } catch (_: ArithmeticException) {
      AmountExpressionResult.Failure(AmountExpressionError.TooLarge)
    }
  }

  private class ExpressionFailure(val error: AmountExpressionError) : RuntimeException()

  private class Parser(private val input: String) {
    private var index = 0

    fun parse(): BigDecimal {
      val value = expression()
      if (index < input.length) {
        if (input[index] == ')') {
          throw ExpressionFailure(AmountExpressionError.UnbalancedParentheses)
        }
        throw ExpressionFailure(AmountExpressionError.InvalidSyntax)
      }
      return value
    }

    private fun expression(): BigDecimal {
      var value = term()
      while (index < input.length) {
        when (input[index]) {
          '+' -> {
            index++
            value = value.add(term(), CONTEXT)
          }
          '-', '−' -> {
            index++
            value = value.subtract(term(), CONTEXT)
          }
          else -> return value
        }
      }
      return value
    }

    private fun term(): BigDecimal {
      var value = factor()
      while (index < input.length) {
        when (input[index]) {
          '×', '*' -> {
            index++
            value = value.multiply(factor(), CONTEXT)
          }
          '÷', '/' -> {
            index++
            val divisor = factor()
            if (divisor.signum() == 0) {
              throw ExpressionFailure(AmountExpressionError.DivideByZero)
            }
            value = value.divide(divisor, CONTEXT)
          }
          else -> return value
        }
      }
      return value
    }

    private fun factor(): BigDecimal {
      if (index >= input.length) {
        throw ExpressionFailure(AmountExpressionError.InvalidSyntax)
      }
      return when (input[index]) {
        '+' -> {
          index++
          factor()
        }
        '-', '−' -> {
          index++
          factor().negate()
        }
        '(' -> {
          index++
          val value = expression()
          if (index >= input.length || input[index] != ')') {
            throw ExpressionFailure(AmountExpressionError.UnbalancedParentheses)
          }
          index++
          value
        }
        else -> number()
      }
    }

    private fun number(): BigDecimal {
      val start = index
      while (index < input.length && input[index].isDigit()) index++
      if (index < input.length && input[index] == '.') {
        index++
        val fractionStart = index
        while (index < input.length && input[index].isDigit()) index++
        if (index == fractionStart) {
          throw ExpressionFailure(AmountExpressionError.InvalidSyntax)
        }
      }
      if (start == index || (index == start + 1 && input[start] == '.')) {
        throw ExpressionFailure(AmountExpressionError.InvalidSyntax)
      }
      val token = input.substring(start, index)
      return try {
        BigDecimal(token)
      } catch (_: NumberFormatException) {
        throw ExpressionFailure(AmountExpressionError.InvalidSyntax)
      }
    }
  }
}
