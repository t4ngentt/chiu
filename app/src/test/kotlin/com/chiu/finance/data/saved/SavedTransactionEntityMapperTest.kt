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
        tagIds = listOf("tag-work"),
      )

    assertEquals(saved, saved.toEntity().toDomain(saved.tagIds))
  }

  @Test
  fun a_missing_category_round_trips_as_null() {
    val saved =
      SavedTransaction(
        id = "saved",
        label = "Coffee",
        accountId = "cash",
        categoryId = null,
        amountMinorUnits = 4_000,
        type = TransactionType.EXPENSE,
      )

    assertEquals(saved, saved.toEntity().toDomain(emptyList()))
  }
}
