package com.chiu.finance.ui.transactions

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import com.chiu.finance.domain.merchant.MerchantCompletion
import com.chiu.finance.domain.merchant.MerchantCompletionResolver
import com.chiu.finance.domain.merchant.MerchantCandidate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MerchantCompletionFieldTest {

  @Test
  fun visual_transformation_appends_a_muted_suffix_without_changing_original_offsets() {
    val result =
      MerchantCompletionVisualTransformation(
          completion = MerchantCompletion("Rickshaw", "shaw"),
          mutedColor = Color.Gray,
        )
        .filter(AnnotatedString("rick"))

    assertEquals("rickshaw", result.text.text)
    assertEquals(4, result.offsetMapping.originalToTransformed(4))
    assertEquals(4, result.offsetMapping.transformedToOriginal(8))
  }

  @Test
  fun visual_transformation_is_identity_without_a_completion() {
    val text = AnnotatedString("rick")
    val result =
      MerchantCompletionVisualTransformation(completion = null, mutedColor = Color.Gray)
        .filter(text)

    assertEquals("rick", result.text.text)
    assertEquals(4, result.offsetMapping.originalToTransformed(4))
  }

  @Test
  fun resolver_accepts_full_stored_name_for_tap_completion() {
    val completion =
      MerchantCompletionResolver.resolve(
        "rick",
        listOf(MerchantCandidate("Rickshaw", useCount = 2, lastUsedEpochDay = 1)),
      )
    assertEquals("Rickshaw", completion?.completedName)
    assertNull(MerchantCompletionResolver.resolve("rickshaw", listOf(MerchantCandidate("Rickshaw", 1, 1))))
  }
}
