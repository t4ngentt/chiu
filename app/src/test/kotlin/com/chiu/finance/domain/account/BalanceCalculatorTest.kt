package com.chiu.finance.domain.account

import com.chiu.finance.core.money.Currencies
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class BalanceCalculatorTest {

  @Test
  fun asset_balance_adds_income_and_subtracts_expense() {
    val account = account(id = "bank-1", type = AccountType.BANK, opening = 1_00_000)
    val transactions =
      listOf(
        transaction(accountId = account.id, amount = 50_000, type = TransactionType.INCOME),
        transaction(accountId = account.id, amount = 20_000, type = TransactionType.EXPENSE),
      )

    val balance = BalanceCalculator.balance(account, transactions)

    assertEquals(1_30_000, balance.netMinorUnits)
    assertEquals(0, balance.owedMinorUnits)
  }

  @Test
  fun credit_card_balance_is_the_amount_owed() {
    val card =
      account(
        id = "card-1",
        type = AccountType.CREDIT_CARD,
        opening = 0,
        creditLimit = 5_00_00_000,
      )
    val transactions =
      listOf(transaction(accountId = card.id, amount = 30_000, type = TransactionType.EXPENSE))

    val balance = BalanceCalculator.balance(card, transactions)

    assertEquals(-30_000, balance.netMinorUnits)
    assertEquals(30_000, balance.owedMinorUnits)
    assertEquals(4_99_70_000, balance.availableCredit(card.creditLimitMinorUnits!!))
  }

  @Test
  fun paying_a_credit_card_reduces_what_is_owed() {
    val card = account(id = "card-1", type = AccountType.CREDIT_CARD, opening = 1_00_000)
    val transactions =
      listOf(transaction(accountId = card.id, amount = 40_000, type = TransactionType.INCOME))

    val balance = BalanceCalculator.balance(card, transactions)

    assertEquals(-60_000, balance.netMinorUnits)
    assertEquals(60_000, balance.owedMinorUnits)
  }

  @Test
  fun loan_balance_reflects_outstanding_principal() {
    val loan = account(id = "loan-1", type = AccountType.LOAN, opening = 5_00_000)
    val transactions =
      listOf(transaction(accountId = loan.id, amount = 20_000, type = TransactionType.INCOME))

    val balance = BalanceCalculator.balance(loan, transactions)

    assertEquals(-4_80_000, balance.netMinorUnits)
    assertEquals(4_80_000, balance.owedMinorUnits)
  }

  @Test
  fun liability_opening_balance_is_treated_as_owed() {
    val card = account(id = "card-1", type = AccountType.CREDIT_CARD, opening = 2_00_000)

    val balance = BalanceCalculator.balance(card, emptyList())

    assertEquals(-2_00_000, balance.netMinorUnits)
    assertEquals(2_00_000, balance.owedMinorUnits)
  }

  @Test
  fun transactions_from_other_accounts_are_ignored() {
    val account = account(id = "bank-1", type = AccountType.BANK, opening = 1_00_000)
    val transactions =
      listOf(transaction(accountId = "other", amount = 99_000, type = TransactionType.EXPENSE))

    val balance = BalanceCalculator.balance(account, transactions)

    assertEquals(1_00_000, balance.netMinorUnits)
  }

  @Test
  fun empty_transactions_return_the_opening_balance() {
    val account = account(id = "cash-1", type = AccountType.CASH, opening = 7_500)

    val balance = BalanceCalculator.balance(account, emptyList())

    assertEquals(7_500, balance.netMinorUnits)
  }

  @Test
  fun adjustment_is_included_in_an_asset_balance() {
    val account = account(id = "bank-1", type = AccountType.BANK, opening = 1_00_000, adjustment = -20_000)

    val balance = BalanceCalculator.balance(account, emptyList())

    assertEquals(80_000, balance.netMinorUnits)
  }

  @Test
  fun positive_adjustment_reduces_what_a_liability_owes() {
    val card =
      account(id = "card-1", type = AccountType.CREDIT_CARD, opening = 1_00_000, adjustment = 20_000)

    val balance = BalanceCalculator.balance(card, emptyList())

    assertEquals(-80_000, balance.netMinorUnits)
    assertEquals(80_000, balance.owedMinorUnits)
  }

  @Test
  fun a_transfer_out_reduces_an_asset_and_a_transfer_in_increases_it() {
    val source = account(id = "bank-1", type = AccountType.BANK, opening = 1_00_000)
    val destination = account(id = "cash-1", type = AccountType.CASH, opening = 0)
    val legs =
      listOf(
        transaction(accountId = source.id, amount = 25_000, type = TransactionType.TRANSFER_OUT),
        transaction(accountId = destination.id, amount = 25_000, type = TransactionType.TRANSFER_IN),
      )

    assertEquals(75_000, BalanceCalculator.balance(source, legs).netMinorUnits)
    assertEquals(25_000, BalanceCalculator.balance(destination, legs).netMinorUnits)
  }

  @Test
  fun a_transfer_in_reduces_what_a_liability_owes() {
    val card = account(id = "card-1", type = AccountType.CREDIT_CARD, opening = 1_00_000)

    val balance =
      BalanceCalculator.balance(
        card,
        listOf(transaction(accountId = card.id, amount = 40_000, type = TransactionType.TRANSFER_IN)),
      )

    assertEquals(60_000, balance.owedMinorUnits)
  }

  private fun account(
    id: String,
    type: AccountType,
    opening: Long,
    creditLimit: Long? = null,
    adjustment: Long = 0,
  ): Account =
    Account(
      id = id,
      name = "Test account",
      type = type,
      currency = Currencies.INR,
      openingBalanceMinorUnits = opening,
      creditLimitMinorUnits = creditLimit,
      adjustmentMinorUnits = adjustment,
    )

  private fun transaction(
    accountId: String,
    amount: Long,
    type: TransactionType,
  ): Transaction =
    Transaction(
      id = "tx-$accountId-$amount-$type",
      accountId = accountId,
      categoryId = "other",
      amountMinorUnits = amount,
      type = type,
      date = LocalDate.of(2026, 12, 8),
      transferGroupId =
        if (type == TransactionType.TRANSFER_OUT || type == TransactionType.TRANSFER_IN) "group"
        else null,
    )
}
