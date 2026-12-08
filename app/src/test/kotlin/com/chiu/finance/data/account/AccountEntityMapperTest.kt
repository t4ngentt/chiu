package com.chiu.finance.data.account

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AccountEntityMapperTest {

  @Test
  fun account_round_trips_through_its_entity() {
    val account = account()

    assertEquals(account, account.toEntity().toDomain())
  }

  @Test
  fun currency_is_persisted_by_code() {
    assertEquals("USD", account(currency = Currencies.USD).toEntity().currencyCode)
  }

  @Test
  fun archived_state_survives_the_round_trip() {
    assertEquals(true, account(archived = true).toEntity().toDomain().archived)
  }

  @Test
  fun an_unknown_currency_code_is_rejected() {
    val entity =
      AccountEntity(
        id = "a",
        name = "Mystery",
        type = AccountType.BANK.name,
        currencyCode = "XYZ",
        openingBalanceMinorUnits = 0,
        creditLimitMinorUnits = null,
        archived = false,
      )

    assertThrows(IllegalArgumentException::class.java) { entity.toDomain() }
  }

  private fun account(
    currency: com.chiu.finance.core.money.Currency = Currencies.INR,
    archived: Boolean = false,
  ) =
    Account(
      id = "a",
      name = "Bank",
      type = AccountType.BANK,
      currency = currency,
      openingBalanceMinorUnits = 1_00_000,
      archived = archived,
    )
}
