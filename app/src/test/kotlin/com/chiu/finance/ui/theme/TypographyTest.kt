package com.chiu.finance.ui.theme

import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TypographyTest {

  @Test
  fun body_copy_stays_at_or_above_the_14sp_floor() {
    assertTrue(Typography.bodySmall.fontSize.value >= 14f)
    assertTrue(Typography.bodyMedium.fontSize.value >= 14f)
    assertTrue(Typography.bodyLarge.fontSize.value >= 14f)
    assertTrue(Typography.labelLarge.fontSize.value >= 14f)
  }

  @Test
  fun every_ledger_style_keeps_tabular_numerals_enabled() {
    listOf(
        Typography.displayMedium,
        Typography.headlineMedium,
        Typography.titleMedium,
        Typography.bodyMedium,
        Typography.labelMedium,
        Typography.moneyRow,
        Typography.moneyInline,
      )
      .forEach { style -> assertEquals("tnum", style.fontFeatureSettings) }
  }

  @Test
  fun money_styles_outrank_row_labels() {
    assertEquals(FontWeight.SemiBold, Typography.moneyRow.fontWeight)
    assertEquals(FontWeight.SemiBold, Typography.moneyInline.fontWeight)
    assertTrue(Typography.moneyRow.fontSize.value > Typography.moneyInline.fontSize.value)
  }
}
