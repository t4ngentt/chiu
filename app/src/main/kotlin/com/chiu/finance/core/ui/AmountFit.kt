package com.chiu.finance.core.ui

import kotlin.math.max

/**
 * Money must never be clipped or silently ellipsized. Chiu's ledger rows prefer one line, but
 * they may shrink to [AMOUNT_FIT_MIN_SCALE] and then use an explicit two-line fallback.
 */
const val AMOUNT_FIT_MIN_SCALE = 0.72f

/** The maximum font size and line count [AmountText] may use for a measured amount. */
data class AmountFitChoice(val fontSizeSp: Float, val maxLines: Int)

/** Smallest permitted font size for an amount that starts at [baseFontSizeSp]. */
fun amountFitMinFontSize(baseFontSizeSp: Float): Float =
  max(1f, baseFontSizeSp * AMOUNT_FIT_MIN_SCALE)

/**
 * Pure fit estimate used by tests and previews. Compose's [androidx.compose.foundation.text.TextAutoSize]
 * performs the real measurement; this pins the policy (one line preferred, 72% floor, then a
 * two-line fallback when wrapping is allowed).
 */
fun fitAmountText(
  text: String,
  baseFontSizeSp: Float,
  availableWidthDp: Float,
  fontScale: Float = 1f,
  allowWrap: Boolean = true,
): AmountFitChoice {
  val base = max(1f, baseFontSizeSp)
  val scale = max(0.1f, fontScale)
  val width = max(0f, availableWidthDp)
  val estimatedWidthAtBase = estimatedTextWidthDp(text, base, scale)

  if (estimatedWidthAtBase <= width) return AmountFitChoice(base, 1)

  val idealSize = base * (width / estimatedWidthAtBase)
  val floor = base * AMOUNT_FIT_MIN_SCALE
  val oneLineSize = max(floor, idealSize)
  if (estimatedTextWidthDp(text, oneLineSize, scale) <= width) {
    return AmountFitChoice(oneLineSize, 1)
  }

  return AmountFitChoice(if (allowWrap) floor else oneLineSize, if (allowWrap) 2 else 1)
}

private fun estimatedTextWidthDp(text: String, fontSizeSp: Float, fontScale: Float): Float {
  var widthEm = 0f
  text.forEach { widthEm += glyphWidthEm(it) }
  return widthEm * fontSizeSp * fontScale
}

private fun glyphWidthEm(char: Char): Float =
  when {
    char.isDigit() -> 0.60f
    char == ',' || char == '.' || char == '\'' -> 0.28f
    char == '₹' || char == '$' || char == '€' || char == '£' || char == '¥' -> 0.64f
    char.isWhitespace() -> 0.30f
    char.isUpperCase() -> 0.66f
    else -> 0.55f
  }
