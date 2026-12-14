package com.chiu.finance.core.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.chiu.finance.core.money.Grouping
import com.chiu.finance.core.money.MoneyFormatter

/**
 * Displays grouping separators while the user types, without changing the stored value.
 * Only the integer part is grouped; the decimal point and fraction are left alone.
 */
class GroupedAmountVisualTransformation(
  private val grouping: Grouping,
) : VisualTransformation {

  override fun filter(text: AnnotatedString): TransformedText {
    val raw = text.text
    val decimalIndex = raw.indexOf('.')
    val integerEnd = if (decimalIndex >= 0) decimalIndex else raw.length
    val integerPart = raw.substring(0, integerEnd)
    val fractionPart = raw.substring(integerEnd)

    if (
      integerPart.any { !it.isDigit() } ||
        fractionPart.any { it != '.' && !it.isDigit() }
    ) {
      return TransformedText(text, OffsetMapping.Identity)
    }

    val formatted = MoneyFormatter.groupInteger(integerPart, grouping) + fractionPart
    if (formatted == raw) return TransformedText(text, OffsetMapping.Identity)

    val originalToTransformedMap = IntArray(raw.length + 1)
    var transformedIndex = 0
    for (index in raw.indices) {
      while (transformedIndex < formatted.length && formatted[transformedIndex] != raw[index]) {
        transformedIndex++
      }
      if (transformedIndex >= formatted.length) {
        return TransformedText(text, OffsetMapping.Identity)
      }
      originalToTransformedMap[index] = transformedIndex
      transformedIndex++
    }
    originalToTransformedMap[raw.length] = formatted.length

    val transformedToOriginalMap = IntArray(formatted.length + 1)
    var originalIndex = 0
    for (index in 0..formatted.length) {
      while (
        originalIndex < raw.length &&
          originalToTransformedMap[originalIndex] < index
      ) {
        originalIndex++
      }
      transformedToOriginalMap[index] = originalIndex
    }

    val mapping =
      object : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int {
          if (offset <= 0) return 0
          if (offset >= raw.length) return formatted.length
          var position = originalToTransformedMap[offset - 1] + 1
          while (position < formatted.length && formatted[position] == ',') position++
          return position
        }

        override fun transformedToOriginal(offset: Int): Int =
          transformedToOriginalMap[offset.coerceIn(0, formatted.length)]
      }

    return TransformedText(AnnotatedString(formatted), mapping)
  }
}
