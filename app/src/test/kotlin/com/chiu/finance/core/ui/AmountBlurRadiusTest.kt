package com.chiu.finance.core.ui

import com.chiu.finance.core.money.Currencies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AmountBlurRadiusTest {

  @Test
  fun small_text_keeps_the_minimum_eight_dp_blur() {
    assertTrue(amountBlurRadius(fontSizeSp = 14f, fontScale = 1f) >= 8f)
  }

  @Test
  fun the_radius_grows_with_font_scale() {
    val normal = amountBlurRadius(fontSizeSp = 36f, fontScale = 1f)
    val large = amountBlurRadius(fontSizeSp = 36f, fontScale = 2f)

    assertTrue(large > normal)
    assertTrue(large >= 24f)
  }

  @Test
  fun the_radius_is_capped_for_oversized_text() {
    assertTrue(amountBlurRadius(fontSizeSp = 120f, fontScale = 2f) <= 32f)
  }

  @Test
  fun canvas_money_gets_a_symbol_and_mask() {
    assertEquals("₹••••", maskedAmountLabel(Currencies.INR))
    assertEquals("\$••••", maskedAmountLabel(Currencies.USD))
  }
}
