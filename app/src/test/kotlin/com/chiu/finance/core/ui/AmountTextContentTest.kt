package com.chiu.finance.core.ui

import com.chiu.finance.core.money.Currencies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AmountTextContentTest {

  @Test
  fun visible_amount_is_formatted_through_the_money_formatter() {
    val content =
      amountTextContent(
        amountMinorUnits = 1_00_00_000,
        currency = Currencies.INR,
        showMinorUnits = false,
        hidden = false,
        supportsBlur = true,
      )

    assertEquals("₹1,00,000", content.text)
    assertFalse(content.blurred)
  }

  @Test
  fun visible_usd_amount_uses_western_grouping() {
    val content =
      amountTextContent(
        amountMinorUnits = 1_23_456,
        currency = Currencies.USD,
        showMinorUnits = true,
        hidden = false,
        supportsBlur = true,
      )

    assertEquals("\$1,234.56", content.text)
    assertFalse(content.blurred)
  }

  @Test
  fun hidden_amount_keeps_its_text_and_blurs_when_supported() {
    val content =
      amountTextContent(
        amountMinorUnits = 1_00_00_000,
        currency = Currencies.INR,
        showMinorUnits = false,
        hidden = true,
        supportsBlur = true,
      )

    assertEquals("₹1,00,000", content.text)
    assertTrue(content.blurred)
  }

  @Test
  fun hidden_amount_is_masked_when_blur_is_unsupported() {
    val content =
      amountTextContent(
        amountMinorUnits = 1_23_45_600,
        currency = Currencies.USD,
        showMinorUnits = true,
        hidden = true,
        supportsBlur = false,
      )

    assertFalse(content.blurred)
    assertFalse(content.text.any { it.isDigit() })
    assertTrue(content.text.startsWith("\$"))
  }
}
