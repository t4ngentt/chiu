package com.chiu.finance.domain.account

import com.chiu.finance.core.money.Currencies
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class LedgerCalculatorTest {

  @Test
  fun running_balance_is_oldest_to_newest_for_an_asset() {
    val account = account(opening = 1_00_000)
    val transactions =
      listOf(
        transaction("new", 50_000, TransactionType.INCOME, LocalDate.of(2026, 12, 8)),
        transaction("old", 25_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 6)),
      )

    val entries = LedgerCalculator.entries(account, transactions)

    assertEquals(listOf("old", "new"), entries.map { it.transaction.id })
    assertEquals(listOf(75_000L, 1_25_000L), entries.map { it.balanceMinorUnits })
  }

  @Test
  fun running_balance_uses_the_adjustment_as_the_starting_point() {
    val account = account(opening = 1_00_000, adjustment = -20_000)
    val transactions = listOf(transaction("tx", 10_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 8)))

    val entries = LedgerCalculator.entries(account, transactions)

    assertEquals(70_000L, entries.single().balanceMinorUnits)
  }

  @Test
  fun liability_running_balance_tracks_the_signed_net_owed() {
    val card =
      Account(
        id = "card",
        name = "Card",
        type = AccountType.CREDIT_CARD,
        currency = Currencies.INR,
        openingBalanceMinorUnits = 1_00_000,
      )
    val transactions =
      listOf(
        transaction("spend", 30_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 7))
          .copy(accountId = card.id),
        transaction("pay", 40_000, TransactionType.INCOME, LocalDate.of(2026, 12, 8))
          .copy(accountId = card.id),
      )

    val entries = LedgerCalculator.entries(card, transactions)

    assertEquals(listOf(-1_30_000L, -90_000L), entries.map { it.balanceMinorUnits })
  }

  @Test
  fun transactions_from_other_accounts_are_ignored() {
    val account = account(opening = 1_00_000)
    val other = transaction("other", 25_000, TransactionType.EXPENSE, LocalDate.of(2026, 12, 8))
      .copy(accountId = "someone-else")

    assertEquals(emptyList<LedgerEntry>(), LedgerCalculator.entries(account, listOf(other)))
  }

  @Test
  fun an_empty_ledger_has_no_entries() {
    assertEquals(emptyList<LedgerEntry>(), LedgerCalculator.entries(account(opening = 5_000), emptyList()))
  }

  private fun account(opening: Long, adjustment: Long = 0) =
    Account(
      id = "bank",
      name = "Bank",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = opening,
      adjustmentMinorUnits = adjustment,
    )

  private fun transaction(
    id: String,
    amount: Long,
    type: TransactionType,
    date: LocalDate,
  ) =
    Transaction(
      id = id,
      accountId = "bank",
      categoryId = "other",
      amountMinorUnits = amount,
      type = type,
      date = date,
    )
}
