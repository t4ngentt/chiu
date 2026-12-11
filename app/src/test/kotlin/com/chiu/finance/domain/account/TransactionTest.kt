package com.chiu.finance.domain.account

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class TransactionTest {

  @Test
  fun category_is_optional() {
    val uncategorized =
      Transaction(
        id = "t",
        accountId = "a",
        categoryId = null,
        amountMinorUnits = 1,
        type = TransactionType.EXPENSE,
        date = LocalDate.of(2026, 12, 8),
      )

    assertNull(uncategorized.categoryId)
  }

  @Test
  fun a_present_category_must_not_be_blank() {
    assertThrows(IllegalArgumentException::class.java) {
      Transaction(
        id = "t",
        accountId = "a",
        categoryId = " ",
        amountMinorUnits = 1,
        type = TransactionType.EXPENSE,
        date = LocalDate.of(2026, 12, 8),
      )
    }
  }

  @Test
  fun rejects_a_zero_amount() {
    assertThrows(IllegalArgumentException::class.java) {
      Transaction(
        id = "t",
        accountId = "a",
        categoryId = "other",
        amountMinorUnits = 0,
        type = TransactionType.EXPENSE,
        date = LocalDate.of(2026, 12, 8),
      )
    }
  }

  @Test
  fun rejects_a_transfer_leg_without_a_group_id() {
    assertThrows(IllegalArgumentException::class.java) {
      Transaction(
        id = "t",
        accountId = "a",
        categoryId = "transfer",
        amountMinorUnits = 1_000,
        type = TransactionType.TRANSFER_OUT,
        date = LocalDate.of(2026, 12, 8),
      )
    }
  }

  @Test
  fun keeps_a_transfer_group_id_on_a_transfer_leg() {
    val leg =
      Transaction(
        id = "t",
        accountId = "a",
        categoryId = "transfer",
        amountMinorUnits = 1_000,
        type = TransactionType.TRANSFER_IN,
        date = LocalDate.of(2026, 12, 8),
        transferGroupId = "group-1",
      )

    assertEquals("group-1", leg.transferGroupId)
  }

  @Test
  fun rejects_blank_or_duplicate_tag_ids() {
    assertThrows(IllegalArgumentException::class.java) {
      Transaction(
        id = "t",
        accountId = "a",
        categoryId = "other",
        amountMinorUnits = 1,
        type = TransactionType.EXPENSE,
        date = LocalDate.of(2026, 12, 8),
        tagIds = listOf(" "),
      )
    }
    assertThrows(IllegalArgumentException::class.java) {
      Transaction(
        id = "t",
        accountId = "a",
        categoryId = "other",
        amountMinorUnits = 1,
        type = TransactionType.EXPENSE,
        date = LocalDate.of(2026, 12, 8),
        tagIds = listOf("tag-work", "tag-work"),
      )
    }
  }

  @Test
  fun rejects_a_negative_amount() {
    assertThrows(IllegalArgumentException::class.java) {
      Transaction(
        id = "t",
        accountId = "a",
        categoryId = "other",
        amountMinorUnits = -1,
        type = TransactionType.EXPENSE,
        date = LocalDate.of(2026, 12, 8),
      )
    }
  }
}
