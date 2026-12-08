package com.chiu.finance.domain.account

import com.chiu.finance.core.money.Currencies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AccountTest {

  @Test
  fun rejects_a_blank_name() {
    assertThrows(IllegalArgumentException::class.java) {
      Account(
        id = "a",
        name = "  ",
        type = AccountType.BANK,
        currency = Currencies.INR,
        openingBalanceMinorUnits = 0,
      )
    }
  }

  @Test
  fun rejects_a_negative_opening_balance() {
    assertThrows(IllegalArgumentException::class.java) {
      Account(
        id = "a",
        name = "Bank",
        type = AccountType.BANK,
        currency = Currencies.INR,
        openingBalanceMinorUnits = -1,
      )
    }
  }

  @Test
  fun keeps_its_currency() {
    val account =
      Account(
        id = "a",
        name = "US checking",
        type = AccountType.BANK,
        currency = Currencies.USD,
        openingBalanceMinorUnits = 0,
      )

    assertEquals(Currencies.USD, account.currency)
  }
}
