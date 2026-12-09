package com.chiu.finance.domain.account

import com.chiu.finance.core.money.Currencies
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class SpendingCalculatorTest {

  @Test
  fun only_expenses_classified_as_spend_count() {
    val transactions =
      listOf(
        transaction("spend", 25_000, TransactionType.EXPENSE, SpendClass.SPEND),
        transaction("p2p", 40_000, TransactionType.EXPENSE, SpendClass.P2P),
        transaction("income", 1_00_000, TransactionType.INCOME),
      )

    assertEquals(25_000L, SpendingCalculator.total(transactions, Currencies.INR))
  }

  @Test
  fun p2p_transfers_are_excluded_from_spending_totals() {
    val transactions =
      listOf(
        transaction("spend", 10_000, TransactionType.EXPENSE, SpendClass.SPEND),
        transaction("p2p", 50_000, TransactionType.EXPENSE, SpendClass.P2P),
      )

    assertEquals(10_000L, SpendingCalculator.total(transactions, Currencies.INR))
    assertEquals(50_000L, SpendingCalculator.p2pTotal(transactions, Currencies.INR))
  }

  @Test
  fun self_transfer_legs_are_not_spending() {
    val transactions =
      listOf(
        transaction("out", 30_000, TransactionType.TRANSFER_OUT),
        transaction("in", 30_000, TransactionType.TRANSFER_IN),
      )

    assertEquals(0L, SpendingCalculator.total(transactions, Currencies.INR))
  }

  @Test
  fun income_does_not_count_as_spending() {
    val transactions = listOf(transaction("salary", 5_00_000, TransactionType.INCOME))

    assertEquals(0L, SpendingCalculator.total(transactions, Currencies.INR))
  }

  @Test
  fun totals_are_per_currency_with_no_fx() {
    val inr = account("inr", Currencies.INR)
    val usd = account("usd", Currencies.USD)
    val transactions =
      listOf(
        transaction("a", 10_000, TransactionType.EXPENSE, accountId = "inr"),
        transaction("b", 2_000, TransactionType.EXPENSE, accountId = "usd"),
        transaction("c", 5_000, TransactionType.EXPENSE, accountId = "inr"),
      )

    val totals = SpendingCalculator.byCurrency(transactions, listOf(inr, usd))

    assertEquals(
      listOf(
        SpendingTotal(Currencies.INR, 15_000),
        SpendingTotal(Currencies.USD, 2_000),
      ),
      totals,
    )
  }

  @Test
  fun a_transaction_defaults_to_the_spend_classification() {
    val transaction =
      Transaction(
        id = "tx",
        accountId = "bank",
        categoryId = "food",
        amountMinorUnits = 1_000,
        type = TransactionType.EXPENSE,
        date = LocalDate.of(2026, 12, 9),
      )

    assertEquals(SpendClass.SPEND, transaction.spendClass)
  }

  private fun transaction(
    id: String,
    amount: Long,
    type: TransactionType,
    spendClass: SpendClass = SpendClass.SPEND,
    accountId: String = "bank",
  ) =
    Transaction(
      id = id,
      accountId = accountId,
      categoryId = if (type.isTransferLeg) "transfer" else "other",
      amountMinorUnits = amount,
      type = type,
      date = LocalDate.of(2026, 12, 9),
      transferGroupId = if (type.isTransferLeg) "group" else null,
      spendClass = spendClass,
    )

  private fun account(id: String, currency: com.chiu.finance.core.money.Currency) =
    Account(
      id = id,
      name = id,
      type = AccountType.BANK,
      currency = currency,
      openingBalanceMinorUnits = 0,
    )
}
