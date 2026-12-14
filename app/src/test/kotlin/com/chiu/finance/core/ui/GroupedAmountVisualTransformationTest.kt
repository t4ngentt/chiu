package com.chiu.finance.core.ui

import androidx.compose.ui.text.AnnotatedString
import com.chiu.finance.core.money.Grouping
import org.junit.Assert.assertEquals
import org.junit.Test

class GroupedAmountVisualTransformationTest {

  private fun transform(raw: String, grouping: Grouping) =
    GroupedAmountVisualTransformation(grouping).filter(AnnotatedString(raw))

  @Test
  fun indian_grouping_matches_the_display_formatter() {
    val result = transform("1234567.89", Grouping.INDIAN)

    assertEquals("12,34,567.89", result.text.text)
    assertEquals(12, result.text.text.length)
  }

  @Test
  fun western_grouping_matches_the_display_formatter() {
    assertEquals("1,234,567.89", transform("1234567.89", Grouping.WESTERN).text.text)
  }

  @Test
  fun short_and_empty_values_stay_unchanged() {
    assertEquals("999", transform("999", Grouping.INDIAN).text.text)
    assertEquals("", transform("", Grouping.INDIAN).text.text)
    assertEquals(".5", transform(".5", Grouping.INDIAN).text.text)
  }

  @Test
  fun the_fraction_is_never_grouped() {
    assertEquals("1,23,456.789", transform("123456.789", Grouping.INDIAN).text.text)
  }

  @Test
  fun cursor_after_a_digit_snaps_after_the_inserted_comma() {
    val result = transform("1234", Grouping.INDIAN)

    assertEquals("1,234", result.text.text)
    assertEquals(2, result.offsetMapping.originalToTransformed(1))
    assertEquals(1, result.offsetMapping.transformedToOriginal(2))
  }

  @Test
  fun the_end_of_the_field_maps_to_the_end_of_the_transformed_text() {
    val result = transform("1234567", Grouping.INDIAN)

    assertEquals(9, result.offsetMapping.originalToTransformed(7))
    assertEquals(7, result.offsetMapping.transformedToOriginal(9))
  }
}
