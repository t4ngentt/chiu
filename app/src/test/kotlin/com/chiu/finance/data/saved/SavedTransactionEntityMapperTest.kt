package com.chiu.finance.data.saved

import com.chiu.finance.domain.account.TransactionType
import com.chiu.finance.domain.saved.SavedTransaction
import org.junit.Assert.assertEquals
import org.junit.Test

class SavedTransactionEntityMapperTest {

  @Test
  fun a_saved_transaction_round_trips_through_its_entity() {
    val saved =
      SavedTransaction(
        id = "saved",
        label = "Coffee",
        accountId = "cash",
        categoryId = "food",
        amountMinorUnits = 4_000,
        type = TransactionType.EXPENSE,
        merchant = "Cafe",
        note = "Regular",
        sortOrder = 2,
        tags = listOf("work"),
      )

    assertEquals(saved, saved.toEntity().toDomain())
  }
}
