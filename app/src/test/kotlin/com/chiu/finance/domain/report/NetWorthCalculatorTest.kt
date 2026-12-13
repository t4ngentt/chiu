package com.chiu.finance.domain.report

import com.chiu.finance.core.money.Currencies
import com.chiu.finance.domain.account.Account
import com.chiu.finance.domain.account.AccountType
import com.chiu.finance.domain.account.Transaction
import com.chiu.finance.domain.account.TransactionType
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NetWorthCalculatorTest {

  private val asOf = LocalDate.of(2026, 12, 9)

  @Test
  fun net_worth_is_assets_minus_liabilities() {
    val report =
      NetWorthCalculator.build(
        accounts = listOf(bank(), card(), loan()),
        transactions = listOf(tx("bank", 10_000, TransactionType.EXPENSE, asOf), tx("card", 5_000, TransactionType.EXPENSE, asOf)),
        asOf = asOf,
      )

    val snapshot = report.snapshot(Currencies.INR)!!
    assertEquals(90_000, snapshot.assetsMinorUnits)
    assertEquals(75_000, snapshot.liabilitiesMinorUnits)
    assertEquals(15_000, snapshot.netMinorUnits)
  }

  @Test
  fun archived_accounts_are_excluded() {
    val report =
      NetWorthCalculator.build(
        accounts = listOf(bank(), bank("old").copy(archived = true)),
        transactions = emptyList(),
        asOf = asOf,
      )

    assertEquals(1, report.snapshots.size)
    assertEquals(1_00_000, report.snapshot(Currencies.INR)!!.netMinorUnits)
  }

  @Test
  fun each_currency_gets_its_own_snapshot() {
    val report =
      NetWorthCalculator.build(
        accounts =
          listOf(
            bank(),
            Account("usd", "US", AccountType.BANK, Currencies.USD, openingBalanceMinorUnits = 5_000),
          ),
        transactions = emptyList(),
        asOf = asOf,
      )

    assertEquals(listOf("INR", "USD"), report.snapshots.map { it.currency.code })
    assertEquals(5_000, report.snapshot(Currencies.USD)!!.netMinorUnits)
  }

  @Test
  fun history_has_twelve_points_ending_at_the_as_of_date() {
    val report =
      NetWorthCalculator.build(accounts = listOf(bank()), transactions = emptyList(), asOf = asOf)

    val history = report.history(Currencies.INR)
    assertEquals(12, history.size)
    assertEquals(asOf, history.last().date)
    assertEquals(1_00_000, history.last().amountMinorUnits)
  }

  @Test
  fun history_preserves_negative_net_worth() {
    val report =
      NetWorthCalculator.build(
        accounts = listOf(card()),
        transactions = listOf(tx("card", 5_000, TransactionType.EXPENSE, asOf)),
        asOf = asOf,
      )

    assertEquals(-25_000, report.snapshot(Currencies.INR)!!.netMinorUnits)
    assertEquals(-25_000, report.history(Currencies.INR).last().amountMinorUnits)
  }

  @Test
  fun no_accounts_is_an_empty_report() {
    val report = NetWorthCalculator.build(emptyList(), emptyList(), asOf)

    assertTrue(report.isEmpty)
    assertTrue(report.snapshots.isEmpty())
    assertTrue(report.history.isEmpty())
  }

  private fun bank(id: String = "bank") =
    Account(
      id = id,
      name = "Bank",
      type = AccountType.BANK,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 1_00_000,
    )

  private fun card() =
    Account(
      id = "card",
      name = "Card",
      type = AccountType.CREDIT_CARD,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 20_000,
    )

  private fun loan() =
    Account(
      id = "loan",
      name = "Loan",
      type = AccountType.LOAN,
      currency = Currencies.INR,
      openingBalanceMinorUnits = 50_000,
    )

  private fun tx(
    accountId: String,
    amount: Long,
    type: TransactionType,
    date: LocalDate,
  ) =
    Transaction(
      id = "tx-$accountId-$amount-$date",
      accountId = accountId,
      categoryId = "other",
      amountMinorUnits = amount,
      type = type,
      date = date,
    )
}
