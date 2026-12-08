package com.chiu.finance.domain.account

import java.time.LocalDate
import org.junit.Assert.assertThrows
import org.junit.Test

class TransactionTest {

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
