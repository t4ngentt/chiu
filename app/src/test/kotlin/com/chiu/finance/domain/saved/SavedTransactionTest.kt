package com.chiu.finance.domain.saved

import com.chiu.finance.domain.account.TransactionType
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SavedTransactionTest {

  @Test
  fun repeating_saved_creates_a_transaction_on_the_supplied_date() {
    val saved = saved()

    val transaction = saved.toTransaction("new-id", LocalDate.of(2026, 12, 9))

    assertEquals("new-id", transaction.id)
    assertEquals(saved.accountId, transaction.accountId)
    assertEquals(saved.categoryId, transaction.categoryId)
    assertEquals(saved.amountMinorUnits, transaction.amountMinorUnits)
    assertEquals(saved.type, transaction.type)
    assertEquals(saved.merchant, transaction.merchant)
    assertEquals(LocalDate.of(2026, 12, 9), transaction.date)
    assertEquals(listOf("work"), transaction.tags)
  }

  @Test
  fun a_saved_transfer_is_rejected() {
    assertThrows(IllegalArgumentException::class.java) {
      saved().copy(type = TransactionType.TRANSFER_OUT)
    }
  }

  private fun saved() =
    SavedTransaction(
      id = "saved",
      label = "Morning coffee",
      accountId = "cash",
      categoryId = "food",
      amountMinorUnits = 4_000,
      type = TransactionType.EXPENSE,
      merchant = "Cafe",
      note = "Regular",
      tags = listOf("work"),
    )
}
