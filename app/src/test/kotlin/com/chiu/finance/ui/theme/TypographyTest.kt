package com.chiu.finance.ui.theme

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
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
  @Test
  fun documented_roles_have_the_agreed_sizes_and_weights() {
    assertEquals(40f, Typography.displayLarge.fontSize.value)
    assertEquals(44f, Typography.displayLarge.lineHeight.value)
    assertEquals(FontWeight.SemiBold, Typography.displayLarge.fontWeight)

    assertEquals(20f, Typography.sectionTitle.fontSize.value)
    assertEquals(26f, Typography.sectionTitle.lineHeight.value)
    assertEquals(FontWeight.SemiBold, Typography.sectionTitle.fontWeight)

    assertEquals(16f, Typography.titleMedium.fontSize.value)
    assertEquals(22f, Typography.titleMedium.lineHeight.value)
    assertEquals(FontWeight.Medium, Typography.titleMedium.fontWeight)

    assertEquals(16f, Typography.moneyRow.fontSize.value)
    assertEquals(22f, Typography.moneyRow.lineHeight.value)
    assertEquals(FontWeight.SemiBold, Typography.moneyRow.fontWeight)

    assertEquals(15f, Typography.moneySmall.fontSize.value)
    assertEquals(21f, Typography.moneySmall.lineHeight.value)
    assertEquals(FontWeight.SemiBold, Typography.moneySmall.fontWeight)

    assertEquals(14f, Typography.moneyInline.fontSize.value)
    assertEquals(20f, Typography.moneyInline.lineHeight.value)
    assertEquals(FontWeight.SemiBold, Typography.moneyInline.fontWeight)

    assertEquals(13f, Typography.meta.fontSize.value)
    assertEquals(18f, Typography.meta.lineHeight.value)
    assertEquals(12f, Typography.labelMedium.fontSize.value)
    assertEquals(16f, Typography.labelMedium.lineHeight.value)
  }

}
