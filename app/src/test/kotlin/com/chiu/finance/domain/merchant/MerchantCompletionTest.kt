package com.chiu.finance.domain.merchant

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MerchantCompletionTest {

  private val rickshaw = MerchantCandidate("Rickshaw", useCount = 4, lastUsedEpochDay = 20)
  private val ricksCafe = MerchantCandidate("Rick's Cafe", useCount = 2, lastUsedEpochDay = 30)

  @Test
  fun typing_fewer_than_four_characters_does_not_complete() {
    assertNull(MerchantCompletionResolver.resolve("ric", listOf(rickshaw)))
  }

  @Test
  fun four_characters_complete_the_remaining_suffix() {
    assertEquals(
      MerchantCompletion(completedName = "Rickshaw", suffix = "shaw"),
      MerchantCompletionResolver.resolve("rick", listOf(rickshaw)),
    )
  }

  @Test
  fun continuing_to_type_shrinks_the_suffix() {
    assertEquals(
      MerchantCompletion(completedName = "Rickshaw", suffix = "haw"),
      MerchantCompletionResolver.resolve("ricks", listOf(rickshaw)),
    )
  }

  @Test
  fun matching_is_case_insensitive_but_accepts_stored_casing() {
    val completion = MerchantCompletionResolver.resolve("RICK", listOf(rickshaw))

    assertEquals("Rickshaw", completion?.completedName)
    assertEquals("shaw", completion?.suffix)
  }

  @Test
  fun an_exact_candidate_is_ineligible_but_does_not_block_a_longer_candidate() {
    val exact = MerchantCandidate("Rick", useCount = 100, lastUsedEpochDay = 99)

    val completion =
      MerchantCompletionResolver.resolve("rick", listOf(exact, rickshaw))

    assertEquals("Rickshaw", completion?.completedName)
    assertEquals("shaw", completion?.suffix)
  }

  @Test
  fun candidates_rank_by_uses_then_recency_then_alphabetical() {
    val frequent = MerchantCandidate("Rick A", useCount = 5, lastUsedEpochDay = 1)
    val recent = MerchantCandidate("Rick B", useCount = 5, lastUsedEpochDay = 9)

    assertEquals(
      "Rick B",
      MerchantCompletionResolver.resolve("rick", listOf(frequent, recent))?.completedName,
    )

    val alphaA = MerchantCandidate("Rick A", useCount = 5, lastUsedEpochDay = 9)
    val alphaB = MerchantCandidate("Rick B", useCount = 5, lastUsedEpochDay = 9)
    assertEquals(
      "Rick A",
      MerchantCompletionResolver.resolve("rick", listOf(alphaB, alphaA))?.completedName,
    )
  }

  @Test
  fun contains_but_not_prefix_does_not_complete() {
    assertNull(
      MerchantCompletionResolver.resolve("shaw", listOf(rickshaw)),
    )
  }

  @Test
  fun whitespace_and_typos_hide_the_completion() {
    assertNull(MerchantCompletionResolver.resolve(" rick", listOf(rickshaw)))
    assertNull(MerchantCompletionResolver.resolve("rick ", listOf(rickshaw)))
    assertNull(MerchantCompletionResolver.resolve("rickz", listOf(rickshaw)))
  }
}
