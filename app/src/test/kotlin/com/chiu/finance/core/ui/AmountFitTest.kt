package com.chiu.finance.core.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AmountFitTest {

  @Test
  fun regular_amount_keeps_its_base_size_on_one_line() {
    val fit = fitAmountText("₹1,00,000", baseFontSizeSp = 16f, availableWidthDp = 120f)

    assertEquals(16f, fit.fontSizeSp, 0.01f)
    assertEquals(1, fit.maxLines)
  }

  @Test
  fun longest_inr_amount_scales_but_never_below_the_fit_floor() {
    val fit =
      fitAmountText(
        text = "₹99,99,99,999.99",
        baseFontSizeSp = 40f,
        availableWidthDp = 240f,
        fontScale = 2f,
      )

    assertTrue(fit.fontSizeSp >= 40f * AMOUNT_FIT_MIN_SCALE - 0.01f)
    assertTrue(fit.maxLines <= 2)
  }

  @Test
  fun an_overflowing_amount_falls_back_to_two_lines_instead_of_clipping() {
    val fit =
      fitAmountText(
        text = "₹99,99,99,999.99",
        baseFontSizeSp = 40f,
        availableWidthDp = 120f,
        fontScale = 2f,
        allowWrap = true,
      )

    assertEquals(2, fit.maxLines)
    assertEquals(40f * AMOUNT_FIT_MIN_SCALE, fit.fontSizeSp, 0.01f)
  }

  @Test
  fun fit_floor_is_seventy_two_percent() {
    assertEquals(0.72f, AMOUNT_FIT_MIN_SCALE, 0.0001f)
    assertEquals(11.52f, amountFitMinFontSize(16f), 0.001f)
  }
}
