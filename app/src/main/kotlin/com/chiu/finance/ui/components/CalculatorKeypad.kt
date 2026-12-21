package com.chiu.finance.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chiu.finance.R
import com.chiu.finance.core.money.AmountExpressionError
import com.chiu.finance.ui.icons.ChiuIcons

enum class CalculatorKey(val token: String) {
  ZERO("0"),
  ONE("1"),
  TWO("2"),
  THREE("3"),
  FOUR("4"),
  FIVE("5"),
  SIX("6"),
  SEVEN("7"),
  EIGHT("8"),
  NINE("9"),
  DECIMAL("."),
  ADD("+"),
  SUBTRACT("−"),
  MULTIPLY("×"),
  DIVIDE("÷"),
  OPEN_PAREN("("),
  CLOSE_PAREN(")"),
  CLEAR("C"),
  BACKSPACE(""),
  EQUALS("="),
}

fun applyCalculatorKey(expression: String, key: CalculatorKey): String =
  when (key) {
    CalculatorKey.CLEAR -> ""
    CalculatorKey.BACKSPACE -> expression.dropLast(1)
    CalculatorKey.EQUALS -> expression
    else -> expression + key.token
  }

@StringRes
fun amountExpressionErrorRes(error: AmountExpressionError): Int =
  when (error) {
    AmountExpressionError.Empty -> R.string.calc_error_empty
    AmountExpressionError.InvalidSyntax -> R.string.calc_error_syntax
    AmountExpressionError.UnbalancedParentheses -> R.string.calc_error_parentheses
    AmountExpressionError.DivideByZero -> R.string.calc_error_divide_zero
    AmountExpressionError.NonPositive -> R.string.calc_error_non_positive
    AmountExpressionError.TooLarge -> R.string.calc_error_too_large
  }

@Composable
fun CalculatorKeypad(onKey: (CalculatorKey) -> Unit, modifier: Modifier = Modifier) {
  val rows =
    listOf(
      listOf(CalculatorKey.OPEN_PAREN, CalculatorKey.CLOSE_PAREN, CalculatorKey.DIVIDE, CalculatorKey.BACKSPACE),
      listOf(CalculatorKey.SEVEN, CalculatorKey.EIGHT, CalculatorKey.NINE, CalculatorKey.MULTIPLY),
      listOf(CalculatorKey.FOUR, CalculatorKey.FIVE, CalculatorKey.SIX, CalculatorKey.SUBTRACT),
      listOf(CalculatorKey.ONE, CalculatorKey.TWO, CalculatorKey.THREE, CalculatorKey.ADD),
      listOf(CalculatorKey.CLEAR, CalculatorKey.ZERO, CalculatorKey.DECIMAL, CalculatorKey.EQUALS),
    )
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    rows.forEach { row ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        row.forEach { key ->
          val modifier =
            Modifier.weight(1f)
              .heightIn(min = 48.dp)
              .testTag("calc-${key.testTagName()}")
          val content: @Composable () -> Unit = {
            if (key == CalculatorKey.BACKSPACE) {
              Icon(
                imageVector = ChiuIcons.backspace,
                contentDescription = stringResource(R.string.calc_backspace),
              )
            } else {
              val description = keyDescription(key)
              Text(
                text = key.token,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { contentDescription = description },
              )
            }
          }
          if (key == CalculatorKey.EQUALS) {
            Button(
              onClick = { onKey(key) },
              modifier = modifier,
              contentPadding = PaddingValues(0.dp),
            ) { content() }
          } else {
            OutlinedButton(
              onClick = { onKey(key) },
              modifier = modifier,
              contentPadding = PaddingValues(0.dp),
            ) { content() }
          }
        }
      }
    }
  }
}

private fun CalculatorKey.testTagName(): String =
  when (this) {
    CalculatorKey.ZERO -> "0"
    CalculatorKey.ONE -> "1"
    CalculatorKey.TWO -> "2"
    CalculatorKey.THREE -> "3"
    CalculatorKey.FOUR -> "4"
    CalculatorKey.FIVE -> "5"
    CalculatorKey.SIX -> "6"
    CalculatorKey.SEVEN -> "7"
    CalculatorKey.EIGHT -> "8"
    CalculatorKey.NINE -> "9"
    CalculatorKey.DECIMAL -> "decimal"
    CalculatorKey.ADD -> "plus"
    CalculatorKey.SUBTRACT -> "minus"
    CalculatorKey.MULTIPLY -> "multiply"
    CalculatorKey.DIVIDE -> "divide"
    CalculatorKey.OPEN_PAREN -> "open-paren"
    CalculatorKey.CLOSE_PAREN -> "close-paren"
    CalculatorKey.CLEAR -> "clear"
    CalculatorKey.BACKSPACE -> "backspace"
    CalculatorKey.EQUALS -> "equals"
  }

@Composable
private fun keyDescription(key: CalculatorKey): String =
  when (key) {
    CalculatorKey.ADD -> stringResource(R.string.calc_plus)
    CalculatorKey.SUBTRACT -> stringResource(R.string.calc_minus)
    CalculatorKey.MULTIPLY -> stringResource(R.string.calc_multiply)
    CalculatorKey.DIVIDE -> stringResource(R.string.calc_divide)
    CalculatorKey.OPEN_PAREN -> stringResource(R.string.calc_open_paren)
    CalculatorKey.CLOSE_PAREN -> stringResource(R.string.calc_close_paren)
    CalculatorKey.DECIMAL -> stringResource(R.string.calc_decimal)
    CalculatorKey.CLEAR -> stringResource(R.string.calc_clear)
    CalculatorKey.BACKSPACE -> stringResource(R.string.calc_backspace)
    CalculatorKey.EQUALS -> stringResource(R.string.calc_equals)
    else -> key.token
  }
